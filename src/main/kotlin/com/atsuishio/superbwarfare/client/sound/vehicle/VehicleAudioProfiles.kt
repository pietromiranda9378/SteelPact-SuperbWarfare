package com.atsuishio.superbwarfare.client.sound.vehicle

import com.atsuishio.superbwarfare.Mod
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.BufferedReader
import java.io.Closeable
import java.util.Arrays
import java.util.HashMap
import java.util.Map.Entry
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.Resource
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimplePreparableReloadListener
import net.minecraft.util.profiling.ProfilerFiller
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net/minecraftforge/fml/common/Mod.EventBusSubscriber.Bus
import org.apache.logging.log4j.Logger

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare", bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
public object VehicleAudioProfiles : SimplePreparableReloadListener<java.util.Map<ResourceLocation, ? extends JsonObject>> {
   private final val LOGGER: Logger
      private final get() {
         return Mod.LOGGER
      }


   private const val FOLDER: String = "sbw/vehicle_audio"
   private final var profiles: Map<ResourceLocation, com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Profile> = MapsKt.emptyMap()

   @JvmStatic
   public fun forType(type: ResourceLocation?): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Profile? {
      return if (type == null) null else profiles.get(type)
   }

   @JvmStatic
   public fun count(): Int {
      return profiles.size()
   }

   protected open fun prepare(manager: ResourceManager, profiler: ProfilerFiller): Map<ResourceLocation, JsonObject> {
      label38: {
         val out: HashMap = HashMap()
         val var10000: java.util.Map = manager.listResources("sbw/vehicle_audio", VehicleAudioProfiles::prepare$lambda$0)

         for (Entry var5 : var10000.entrySet()) {
            val file: ResourceLocation = var5.getKey() as ResourceLocation
            val resource: Resource = var5.getValue() as Resource
            val var24: java.lang.String = file.getPath()
            val var25: java.lang.String = var24.substring(18, file.getPath().length() - 5)
            val path: java.lang.String = var25

            try {
               val var20: Closeable = resource.openAsReader()
               var var21: java.lang.Throwable = null

               try {
                  try {
                     val json: JsonElement = JsonParser.parseReader(var20 as BufferedReader)
                     if (json.isJsonObject()) {
                        out.put(ResourceLocation(file.getNamespace(), path), json.getAsJsonObject())
                     }
                  } catch (var14: java.lang.Throwable) {
                     var21 = var14
                     throw var14
                  }
               } catch (var15: java.lang.Throwable) {
                  CloseableKt.closeFinally(var20, var21)
               }

               CloseableKt.closeFinally(var20, null)
            } catch (var16: Exception) {
               this.getLOGGER().warn("Vehicle audio profile {} is unreadable: {}", file, var16.toString())
            }
         }

         return out
      }
   }

   protected open fun apply(raw: Map<ResourceLocation, JsonObject>, manager: ResourceManager, profiler: ProfilerFiller) {
      val resolved: HashMap = HashMap()

      for (ResourceLocation id : raw.keySet()) {
         val var10000: java.lang.String = id.getPath()
         if (!StringsKt.startsWith$default(var10000, "shared/", false, 2, null)) {
            val var10: JsonObject = this.flatten(id, raw, 0)
            if (var10 != null) {
               val merged: JsonObject = var10

               try {
                  resolved.put(id, parse(id, merged))
               } catch (var9: Exception) {
                  this.getLOGGER().warn("Vehicle audio profile {} is invalid: {}", id, var9.toString())
               }
            }
         }
      }

      profiles = resolved
      VehicleAudioController.INSTANCE.clear()
      this.getLOGGER().info("Loaded {} authored vehicle audio profiles", resolved.size())
   }

   @JvmStatic
   public fun parse(id: ResourceLocation, merged: JsonObject): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Profile {
      return VehicleAudioProfiles.Profile(
         id,
         INSTANCE.engine(INSTANCE.obj(merged, "engine")),
         INSTANCE.tracks(INSTANCE.obj(merged, "tracks")),
         INSTANCE.turret(INSTANCE.obj(merged, "turret")),
         INSTANCE.layer(INSTANCE.obj(merged, "boost"), 256.0F, 0.75F, 0.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "distant"), 1024.0F, 0.0F, 96.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "rotor"), 320.0F, 0.0F, 0.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "interior"), 16.0F, 0.0F, 0.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "afterburner"), 1024.0F, 0.0F, 0.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "airflow"), 192.0F, 0.0F, 0.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "flyby"), 48.0F, 0.0F, 0.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "afterburnerBody"), 1024.0F, 0.0F, 0.0F)
      )
   }

   private fun JsonObject.obj(key: String): JsonObject? {
      var var10000: JsonElement = `$this$obj`.get(key)
      if (var10000 != null) {
         var10000 = if (var10000.isJsonObject()) var10000 else null
         if (var10000 != null) {
            return var10000.getAsJsonObject()
         }
      }

      return null
   }

   private fun flatten(id: ResourceLocation, raw: Map<ResourceLocation, JsonObject>, depth: Int): JsonObject? {
      var var10000: JsonObject = raw.get(id) as JsonObject
      if (var10000 == null) {
         return null
      } else {
         label57: {
            val var20: JsonElement = var10000.get("extends")
            if (var20 != null) {
               val var21: java.lang.String = var20.getAsString()
               if (var21 != null) {
                  var22 = ResourceLocation.tryParse(var21)
                  break label57
               }
            }

            var22 = null
         }

         if (var22 != null && depth <= 8) {
            var10000 = this.flatten(var22, raw, depth + 1)
            if (var10000 == null) {
               return var10000
            } else {
               val out: JsonObject = var10000.deepCopy()

               for (Entry var18 : var10000.entrySet()) {
                  val var19: java.lang.String = var18.getKey() as java.lang.String
                  val value: JsonElement = var18.getValue() as JsonElement
                  if (!(var19 == "extends")) {
                     val base: JsonElement = out.get(var19)
                     if (value.isJsonObject() && base != null && base.isJsonObject()) {
                        val section: JsonObject = base.getAsJsonObject().deepCopy()

                        for (Entry var15 : value.getAsJsonObject().entrySet()) {
                           section.add(var15.getKey() as java.lang.String, var15.getValue() as JsonElement)
                        }

                        out.add(var19, section as JsonElement)
                     } else {
                        out.add(var19, value)
                     }
                  }
               }

               return out
            }
         } else {
            return var10000
         }
      }
   }

   private fun JsonObject.sound(key: String): ResourceLocation? {
      var var10000: JsonElement = `$this$sound`.get(key)
      if (var10000 != null) {
         var10000 = if (var10000.isJsonPrimitive()) var10000 else null
         if (var10000 != null) {
            val var9: java.lang.String = var10000.getAsString()
            if (var9 != null) {
               return ResourceLocation.tryParse(var9)
            }
         }
      }

      return null
   }

   private fun JsonObject.float(key: String, fallback: Float): Float {
      var var10000: JsonElement = `$this$float`.get(key)
      if (var10000 != null) {
         var10000 = if (var10000.isJsonPrimitive()) var10000 else null
         if (var10000 != null) {
            return var10000.getAsFloat()
         }
      }

      return fallback
   }

   private fun JsonObject.pair(key: String, a: Float, b: Float): FloatArray {
      val var10000: JsonElement = `$this$pair`.get(key)
      if (var10000 == null) {
         return new float[]{a, b}
      } else {
         return if (var10000.isJsonArray() && var10000.getAsJsonArray().size() == 2)
            new float[]{var10000.getAsJsonArray().get(0).getAsFloat(), var10000.getAsJsonArray().get(1).getAsFloat()}
            else
            new float[]{a, b}
      }
   }

   private fun engine(o: JsonObject?): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Engine? {
      if (o == null) {
         return null
      } else {
         val idle: ResourceLocation = this.sound(o, "idle")
         val drive: ResourceLocation = this.sound(o, "drive")
         return if (idle == null && drive == null)
            null
            else
            VehicleAudioProfiles.Engine(
               this.sound(o, "start"),
               idle,
               drive,
               this.sound(o, "stop"),
               RangesKt.coerceIn(this.float(o, "startSeconds", 1.5F), 0.0F, 30.0F),
               RangesKt.coerceIn(this.float(o, "range", 96.0F), 8.0F, 1024.0F),
               RangesKt.coerceIn(this.float(o, "volume", 1.0F), 0.0F, 2.0F),
               RangesKt.coerceIn(this.float(o, "interiorVolume", 0.8F), 0.0F, 2.0F),
               this.pair(o, "idlePitch", 1.0F, 1.1F),
               this.pair(o, "drivePitch", 0.9F, 1.3F),
               this.pair(o, "driveVolume", 0.15F, 1.0F),
               this.pair(o, "idleVolume", 1.0F, 1.0F),
               RangesKt.coerceIn(this.float(o, "spoolUp", 0.0F), 0.0F, 30.0F),
               RangesKt.coerceIn(this.float(o, "spoolDown", 0.0F), 0.0F, 30.0F)
            )
      }
   }

   private fun layer(o: JsonObject?, range: Float, from: Float, near: Float): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? {
      label11:
      if (o == null) {
         return null
      } else {
         val var10000: ResourceLocation = this.sound(o, "loop")
         return if (var10000 == null)
            null
            else
            VehicleAudioProfiles.Layer(
               var10000,
               RangesKt.coerceIn(this.float(o, "range", range), 4.0F, 2048.0F),
               this.pair(o, "volume", 1.0F, 1.0F),
               this.pair(o, "pitch", 1.0F, 1.0F),
               RangesKt.coerceIn(this.float(o, "from", from), 0.0F, 1.0F),
               RangesKt.coerceIn(this.float(o, "near", near), 0.0F, 1024.0F),
               this.sound(o, "start"),
               RangesKt.coerceIn(this.float(o, "fullSpeed", 0.0F), 0.0F, 64.0F),
               RangesKt.coerceIn(this.float(o, "lead", 1.5F), 0.0F, 5.0F)
            )
      }
   }

   private fun tracks(o: JsonObject?): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Tracks? {
      label11:
      if (o == null) {
         return null
      } else {
         val var10000: ResourceLocation = this.sound(o, "loop")
         return if (var10000 == null)
            null
            else
            VehicleAudioProfiles.Tracks(
               var10000,
               RangesKt.coerceIn(this.float(o, "range", 48.0F), 4.0F, 512.0F),
               RangesKt.coerceIn(this.float(o, "volume", 0.8F), 0.0F, 2.0F),
               RangesKt.coerceIn(this.float(o, "fullSpeed", 0.5F), 0.05F, 5.0F)
            )
      }
   }

   private fun turret(o: JsonObject?): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Turret? {
      label11:
      if (o == null) {
         return null
      } else {
         val var10000: ResourceLocation = this.sound(o, "loop")
         return if (var10000 == null)
            null
            else
            VehicleAudioProfiles.Turret(
               var10000,
               this.sound(o, "start"),
               this.sound(o, "stop"),
               RangesKt.coerceIn(this.float(o, "range", 32.0F), 4.0F, 256.0F),
               RangesKt.coerceIn(this.float(o, "volume", 0.7F), 0.0F, 2.0F),
               RangesKt.coerceIn(this.float(o, "fullRate", 20.0F), 0.5F, 180.0F)
            )
      }
   }

   @SubscribeEvent
   public fun register(event: RegisterClientReloadListenersEvent) {
      event.registerReloadListener(this as PreparableReloadListener)
   }

   @JvmStatic
   fun `prepare$lambda$0`(it: ResourceLocation): Boolean {
      val var10000: java.lang.String = it.getPath()
      return StringsKt.endsWith$default(var10000, ".json", false, 2, null)
   }

   public data class Engine(start: ResourceLocation?,
      idle: ResourceLocation?,
      drive: ResourceLocation?,
      stop: ResourceLocation?,
      startSeconds: Float,
      range: Float,
      volume: Float,
      interiorVolume: Float,
      idlePitch: FloatArray,
      drivePitch: FloatArray,
      driveVolume: FloatArray,
      idleVolume: FloatArray = new float[]{1.0F, 1.0F},
      spoolUp: Float = 0.0F,
      spoolDown: Float = 0.0F
   ) {
      public final val start: ResourceLocation?
      public final val idle: ResourceLocation?
      public final val drive: ResourceLocation?
      public final val stop: ResourceLocation?
      public final val startSeconds: Float
      public final val range: Float
      public final val volume: Float
      public final val interiorVolume: Float
      public final val idlePitch: FloatArray
      public final val drivePitch: FloatArray
      public final val driveVolume: FloatArray
      public final val idleVolume: FloatArray
      public final val spoolUp: Float
      public final val spoolDown: Float

      init {
         this.start = start
         this.idle = idle
         this.drive = drive
         this.stop = stop
         this.startSeconds = startSeconds
         this.range = range
         this.volume = volume
         this.interiorVolume = interiorVolume
         this.idlePitch = idlePitch
         this.drivePitch = drivePitch
         this.driveVolume = driveVolume
         this.idleVolume = idleVolume
         this.spoolUp = spoolUp
         this.spoolDown = spoolDown
      }

      public operator fun component1(): ResourceLocation? {
         return this.start
      }

      public operator fun component2(): ResourceLocation? {
         return this.idle
      }

      public operator fun component3(): ResourceLocation? {
         return this.drive
      }

      public operator fun component4(): ResourceLocation? {
         return this.stop
      }

      public operator fun component5(): Float {
         return this.startSeconds
      }

      public operator fun component6(): Float {
         return this.range
      }

      public operator fun component7(): Float {
         return this.volume
      }

      public operator fun component8(): Float {
         return this.interiorVolume
      }

      public operator fun component9(): FloatArray {
         return this.idlePitch
      }

      public operator fun component10(): FloatArray {
         return this.drivePitch
      }

      public operator fun component11(): FloatArray {
         return this.driveVolume
      }

      public operator fun component12(): FloatArray {
         return this.idleVolume
      }

      public operator fun component13(): Float {
         return this.spoolUp
      }

      public operator fun component14(): Float {
         return this.spoolDown
      }

      public fun copy(
         start: ResourceLocation? = this.start,
         idle: ResourceLocation? = this.idle,
         drive: ResourceLocation? = this.drive,
         stop: ResourceLocation? = this.stop,
         startSeconds: Float = this.startSeconds,
         range: Float = this.range,
         volume: Float = this.volume,
         interiorVolume: Float = this.interiorVolume,
         idlePitch: FloatArray = this.idlePitch,
         drivePitch: FloatArray = this.drivePitch,
         driveVolume: FloatArray = this.driveVolume,
         idleVolume: FloatArray = this.idleVolume,
         spoolUp: Float = this.spoolUp,
         spoolDown: Float = this.spoolDown
      ): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Engine {
         return VehicleAudioProfiles.Engine(
            start, idle, drive, stop, startSeconds, range, volume, interiorVolume, idlePitch, drivePitch, driveVolume, idleVolume, spoolUp, spoolDown
         )
      }

      public override fun toString(): String {
         return "Engine(start=${this.start}, idle=${this.idle}, drive=${this.drive}, stop=${this.stop}, startSeconds=${this.startSeconds}, range=${this.range}, volume=${this.volume}, interiorVolume=${this.interiorVolume}, idlePitch=${Arrays.toString(
            this.idlePitch
         )}, drivePitch=${Arrays.toString(this.drivePitch)}, driveVolume=${Arrays.toString(this.driveVolume)}, idleVolume=${Arrays.toString(this.idleVolume)}, spoolUp=${this.spoolUp}, spoolDown=${this.spoolDown})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      (
                                                               (
                                                                        (
                                                                                 (
                                                                                          (
                                                                                                   (
                                                                                                            (
                                                                                                                     (
                                                                                                                              if (this.start == null)
                                                                                                                                 0
                                                                                                                                 else
                                                                                                                                 this.start.hashCode()
                                                                                                                           )
                                                                                                                           * 31
                                                                                                                        + (
                                                                                                                           if (this.idle == null)
                                                                                                                              0
                                                                                                                              else
                                                                                                                              this.idle.hashCode()
                                                                                                                        )
                                                                                                                  )
                                                                                                                  * 31
                                                                                                               + (
                                                                                                                  if (this.drive == null)
                                                                                                                     0
                                                                                                                     else
                                                                                                                     this.drive.hashCode()
                                                                                                               )
                                                                                                         )
                                                                                                         * 31
                                                                                                      + (if (this.stop == null) 0 else this.stop.hashCode())
                                                                                                )
                                                                                                * 31
                                                                                             + java.lang.Float.hashCode(this.startSeconds)
                                                                                       )
                                                                                       * 31
                                                                                    + java.lang.Float.hashCode(this.range)
                                                                              )
                                                                              * 31
                                                                           + java.lang.Float.hashCode(this.volume)
                                                                     )
                                                                     * 31
                                                                  + java.lang.Float.hashCode(this.interiorVolume)
                                                            )
                                                            * 31
                                                         + Arrays.hashCode(this.idlePitch)
                                                   )
                                                   * 31
                                                + Arrays.hashCode(this.drivePitch)
                                          )
                                          * 31
                                       + Arrays.hashCode(this.driveVolume)
                                 )
                                 * 31
                              + Arrays.hashCode(this.idleVolume)
                        )
                        * 31
                     + java.lang.Float.hashCode(this.spoolUp)
               )
               * 31
            + java.lang.Float.hashCode(this.spoolDown)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleAudioProfiles.Engine) {
            return false
         } else {
            val var2: VehicleAudioProfiles.Engine = other as VehicleAudioProfiles.Engine
            if (!(this.start == (other as VehicleAudioProfiles.Engine).start)) {
               return false
            } else if (!(this.idle == var2.idle)) {
               return false
            } else if (!(this.drive == var2.drive)) {
               return false
            } else if (!(this.stop == var2.stop)) {
               return false
            } else if (java.lang.Float.compare(this.startSeconds, var2.startSeconds) != 0) {
               return false
            } else if (java.lang.Float.compare(this.range, var2.range) != 0) {
               return false
            } else if (java.lang.Float.compare(this.volume, var2.volume) != 0) {
               return false
            } else if (java.lang.Float.compare(this.interiorVolume, var2.interiorVolume) != 0) {
               return false
            } else if (!(this.idlePitch == var2.idlePitch)) {
               return false
            } else if (!(this.drivePitch == var2.drivePitch)) {
               return false
            } else if (!(this.driveVolume == var2.driveVolume)) {
               return false
            } else if (!(this.idleVolume == var2.idleVolume)) {
               return false
            } else if (java.lang.Float.compare(this.spoolUp, var2.spoolUp) != 0) {
               return false
            } else {
               return java.lang.Float.compare(this.spoolDown, var2.spoolDown) == 0
            }
         }
      }
   }

   public data class Layer(loop: ResourceLocation,
      range: Float,
      volume: FloatArray,
      pitch: FloatArray,
      from: Float,
      near: Float,
      start: ResourceLocation? = null,
      fullSpeed: Float = 0.0F,
      lead: Float = 0.0F
   ) {
      public final val loop: ResourceLocation
      public final val range: Float
      public final val volume: FloatArray
      public final val pitch: FloatArray
      public final val from: Float
      public final val near: Float
      public final val start: ResourceLocation?
      public final val fullSpeed: Float
      public final val lead: Float

      init {
         this.loop = loop
         this.range = range
         this.volume = volume
         this.pitch = pitch
         this.from = from
         this.near = near
         this.start = start
         this.fullSpeed = fullSpeed
         this.lead = lead
      }

      public operator fun component1(): ResourceLocation {
         return this.loop
      }

      public operator fun component2(): Float {
         return this.range
      }

      public operator fun component3(): FloatArray {
         return this.volume
      }

      public operator fun component4(): FloatArray {
         return this.pitch
      }

      public operator fun component5(): Float {
         return this.from
      }

      public operator fun component6(): Float {
         return this.near
      }

      public operator fun component7(): ResourceLocation? {
         return this.start
      }

      public operator fun component8(): Float {
         return this.fullSpeed
      }

      public operator fun component9(): Float {
         return this.lead
      }

      public fun copy(
         loop: ResourceLocation = this.loop,
         range: Float = this.range,
         volume: FloatArray = this.volume,
         pitch: FloatArray = this.pitch,
         from: Float = this.from,
         near: Float = this.near,
         start: ResourceLocation? = this.start,
         fullSpeed: Float = this.fullSpeed,
         lead: Float = this.lead
      ): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer {
         return VehicleAudioProfiles.Layer(loop, range, volume, pitch, from, near, start, fullSpeed, lead)
      }

      public override fun toString(): String {
         return "Layer(loop=${this.loop}, range=${this.range}, volume=${Arrays.toString(this.volume)}, pitch=${Arrays.toString(this.pitch)}, from=${this.from}, near=${this.near}, start=${this.start}, fullSpeed=${this.fullSpeed}, lead=${this.lead})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      ((this.loop.hashCode() * 31 + java.lang.Float.hashCode(this.range)) * 31 + Arrays.hashCode(this.volume))
                                                            * 31
                                                         + Arrays.hashCode(this.pitch)
                                                   )
                                                   * 31
                                                + java.lang.Float.hashCode(this.from)
                                          )
                                          * 31
                                       + java.lang.Float.hashCode(this.near)
                                 )
                                 * 31
                              + (if (this.start == null) 0 else this.start.hashCode())
                        )
                        * 31
                     + java.lang.Float.hashCode(this.fullSpeed)
               )
               * 31
            + java.lang.Float.hashCode(this.lead)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleAudioProfiles.Layer) {
            return false
         } else {
            val var2: VehicleAudioProfiles.Layer = other as VehicleAudioProfiles.Layer
            if (!(this.loop == (other as VehicleAudioProfiles.Layer).loop)) {
               return false
            } else if (java.lang.Float.compare(this.range, var2.range) != 0) {
               return false
            } else if (!(this.volume == var2.volume)) {
               return false
            } else if (!(this.pitch == var2.pitch)) {
               return false
            } else if (java.lang.Float.compare(this.from, var2.from) != 0) {
               return false
            } else if (java.lang.Float.compare(this.near, var2.near) != 0) {
               return false
            } else if (!(this.start == var2.start)) {
               return false
            } else if (java.lang.Float.compare(this.fullSpeed, var2.fullSpeed) != 0) {
               return false
            } else {
               return java.lang.Float.compare(this.lead, var2.lead) == 0
            }
         }
      }
   }

   public data class Profile(id: ResourceLocation,
      engine: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Engine?,
      tracks: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Tracks?,
      turret: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Turret?,
      boost: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = null,
      distant: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = null,
      rotor: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = null,
      interior: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = null,
      afterburner: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = null,
      airflow: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = null,
      flyby: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = null,
      afterburnerBody: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = null
   ) {
      public final val id: ResourceLocation
      public final val engine: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Engine?
      public final val tracks: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Tracks?
      public final val turret: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Turret?
      public final val boost: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer?
      public final val distant: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer?
      public final val rotor: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer?
      public final val interior: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer?
      public final val afterburner: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer?
      public final val airflow: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer?
      public final val flyby: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer?
      public final val afterburnerBody: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer?

      public final val reach: Float
         public final get() {
            return ComparisonsKt.maxOf(
               if (this.engine != null) this.engine.getRange() else 0.0F,
               new float[]{
                  if (this.tracks != null) this.tracks.getRange() else 0.0F,
                  if (this.turret != null) this.turret.getRange() else 0.0F,
                  if (this.boost != null) this.boost.getRange() else 0.0F,
                  if (this.distant != null) this.distant.getRange() else 0.0F,
                  if (this.rotor != null) this.rotor.getRange() else 0.0F,
                  if (this.afterburner != null) this.afterburner.getRange() else 0.0F,
                  if (this.airflow != null) this.airflow.getRange() else 0.0F
               }
            )
         }


      init {
         this.id = id
         this.engine = engine
         this.tracks = tracks
         this.turret = turret
         this.boost = boost
         this.distant = distant
         this.rotor = rotor
         this.interior = interior
         this.afterburner = afterburner
         this.airflow = airflow
         this.flyby = flyby
         this.afterburnerBody = afterburnerBody
      }

      public operator fun component1(): ResourceLocation {
         return this.id
      }

      public operator fun component2(): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Engine? {
         return this.engine
      }

      public operator fun component3(): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Tracks? {
         return this.tracks
      }

      public operator fun component4(): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Turret? {
         return this.turret
      }

      public operator fun component5(): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? {
         return this.boost
      }

      public operator fun component6(): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? {
         return this.distant
      }

      public operator fun component7(): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? {
         return this.rotor
      }

      public operator fun component8(): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? {
         return this.interior
      }

      public operator fun component9(): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? {
         return this.afterburner
      }

      public operator fun component10(): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? {
         return this.airflow
      }

      public operator fun component11(): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? {
         return this.flyby
      }

      public operator fun component12(): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? {
         return this.afterburnerBody
      }

      public fun copy(
         id: ResourceLocation = this.id,
         engine: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Engine? = this.engine,
         tracks: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Tracks? = this.tracks,
         turret: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Turret? = this.turret,
         boost: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = this.boost,
         distant: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = this.distant,
         rotor: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = this.rotor,
         interior: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = this.interior,
         afterburner: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = this.afterburner,
         airflow: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = this.airflow,
         flyby: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = this.flyby,
         afterburnerBody: com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Layer? = this.afterburnerBody
      ): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Profile {
         return VehicleAudioProfiles.Profile(id, engine, tracks, turret, boost, distant, rotor, interior, afterburner, airflow, flyby, afterburnerBody)
      }

      public override fun toString(): String {
         return "Profile(id=${this.id}, engine=${this.engine}, tracks=${this.tracks}, turret=${this.turret}, boost=${this.boost}, distant=${this.distant}, rotor=${this.rotor}, interior=${this.interior}, afterburner=${this.afterburner}, airflow=${this.airflow}, flyby=${this.flyby}, afterburnerBody=${this.afterburnerBody})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      (
                                                               (
                                                                        (
                                                                                 (
                                                                                          (
                                                                                                   this.id.hashCode() * 31
                                                                                                      + (if (this.engine == null) 0 else this.engine.hashCode())
                                                                                                )
                                                                                                * 31
                                                                                             + (if (this.tracks == null) 0 else this.tracks.hashCode())
                                                                                       )
                                                                                       * 31
                                                                                    + (if (this.turret == null) 0 else this.turret.hashCode())
                                                                              )
                                                                              * 31
                                                                           + (if (this.boost == null) 0 else this.boost.hashCode())
                                                                     )
                                                                     * 31
                                                                  + (if (this.distant == null) 0 else this.distant.hashCode())
                                                            )
                                                            * 31
                                                         + (if (this.rotor == null) 0 else this.rotor.hashCode())
                                                   )
                                                   * 31
                                                + (if (this.interior == null) 0 else this.interior.hashCode())
                                          )
                                          * 31
                                       + (if (this.afterburner == null) 0 else this.afterburner.hashCode())
                                 )
                                 * 31
                              + (if (this.airflow == null) 0 else this.airflow.hashCode())
                        )
                        * 31
                     + (if (this.flyby == null) 0 else this.flyby.hashCode())
               )
               * 31
            + (if (this.afterburnerBody == null) 0 else this.afterburnerBody.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleAudioProfiles.Profile) {
            return false
         } else {
            val var2: VehicleAudioProfiles.Profile = other as VehicleAudioProfiles.Profile
            if (!(this.id == (other as VehicleAudioProfiles.Profile).id)) {
               return false
            } else if (!(this.engine == var2.engine)) {
               return false
            } else if (!(this.tracks == var2.tracks)) {
               return false
            } else if (!(this.turret == var2.turret)) {
               return false
            } else if (!(this.boost == var2.boost)) {
               return false
            } else if (!(this.distant == var2.distant)) {
               return false
            } else if (!(this.rotor == var2.rotor)) {
               return false
            } else if (!(this.interior == var2.interior)) {
               return false
            } else if (!(this.afterburner == var2.afterburner)) {
               return false
            } else if (!(this.airflow == var2.airflow)) {
               return false
            } else if (!(this.flyby == var2.flyby)) {
               return false
            } else {
               return this.afterburnerBody == var2.afterburnerBody
            }
         }
      }
   }

   public data class Tracks(loop: ResourceLocation, range: Float, volume: Float, fullSpeed: Float) {
      public final val loop: ResourceLocation
      public final val range: Float
      public final val volume: Float
      public final val fullSpeed: Float

      init {
         this.loop = loop
         this.range = range
         this.volume = volume
         this.fullSpeed = fullSpeed
      }

      public operator fun component1(): ResourceLocation {
         return this.loop
      }

      public operator fun component2(): Float {
         return this.range
      }

      public operator fun component3(): Float {
         return this.volume
      }

      public operator fun component4(): Float {
         return this.fullSpeed
      }

      public fun copy(loop: ResourceLocation = this.loop, range: Float = this.range, volume: Float = this.volume, fullSpeed: Float = this.fullSpeed): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Tracks {
         return VehicleAudioProfiles.Tracks(loop, range, volume, fullSpeed)
      }

      public override fun toString(): String {
         return "Tracks(loop=${this.loop}, range=${this.range}, volume=${this.volume}, fullSpeed=${this.fullSpeed})"
      }

      public override fun hashCode(): Int {
         return ((this.loop.hashCode() * 31 + java.lang.Float.hashCode(this.range)) * 31 + java.lang.Float.hashCode(this.volume)) * 31
            + java.lang.Float.hashCode(this.fullSpeed)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleAudioProfiles.Tracks) {
            return false
         } else {
            val var2: VehicleAudioProfiles.Tracks = other as VehicleAudioProfiles.Tracks
            if (!(this.loop == (other as VehicleAudioProfiles.Tracks).loop)) {
               return false
            } else if (java.lang.Float.compare(this.range, var2.range) != 0) {
               return false
            } else if (java.lang.Float.compare(this.volume, var2.volume) != 0) {
               return false
            } else {
               return java.lang.Float.compare(this.fullSpeed, var2.fullSpeed) == 0
            }
         }
      }
   }

   public data class Turret(loop: ResourceLocation, start: ResourceLocation?, stop: ResourceLocation?, range: Float, volume: Float, fullRate: Float) {
      public final val loop: ResourceLocation
      public final val start: ResourceLocation?
      public final val stop: ResourceLocation?
      public final val range: Float
      public final val volume: Float
      public final val fullRate: Float

      init {
         this.loop = loop
         this.start = start
         this.stop = stop
         this.range = range
         this.volume = volume
         this.fullRate = fullRate
      }

      public operator fun component1(): ResourceLocation {
         return this.loop
      }

      public operator fun component2(): ResourceLocation? {
         return this.start
      }

      public operator fun component3(): ResourceLocation? {
         return this.stop
      }

      public operator fun component4(): Float {
         return this.range
      }

      public operator fun component5(): Float {
         return this.volume
      }

      public operator fun component6(): Float {
         return this.fullRate
      }

      public fun copy(
         loop: ResourceLocation = this.loop,
         start: ResourceLocation? = this.start,
         stop: ResourceLocation? = this.stop,
         range: Float = this.range,
         volume: Float = this.volume,
         fullRate: Float = this.fullRate
      ): com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles.Turret {
         return VehicleAudioProfiles.Turret(loop, start, stop, range, volume, fullRate)
      }

      public override fun toString(): String {
         return "Turret(loop=${this.loop}, start=${this.start}, stop=${this.stop}, range=${this.range}, volume=${this.volume}, fullRate=${this.fullRate})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (this.loop.hashCode() * 31 + (if (this.start == null) 0 else this.start.hashCode())) * 31
                                       + (if (this.stop == null) 0 else this.stop.hashCode())
                                 )
                                 * 31
                              + java.lang.Float.hashCode(this.range)
                        )
                        * 31
                     + java.lang.Float.hashCode(this.volume)
               )
               * 31
            + java.lang.Float.hashCode(this.fullRate)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleAudioProfiles.Turret) {
            return false
         } else {
            val var2: VehicleAudioProfiles.Turret = other as VehicleAudioProfiles.Turret
            if (!(this.loop == (other as VehicleAudioProfiles.Turret).loop)) {
               return false
            } else if (!(this.start == var2.start)) {
               return false
            } else if (!(this.stop == var2.stop)) {
               return false
            } else if (java.lang.Float.compare(this.range, var2.range) != 0) {
               return false
            } else if (java.lang.Float.compare(this.volume, var2.volume) != 0) {
               return false
            } else {
               return java.lang.Float.compare(this.fullRate, var2.fullRate) == 0
            }
         }
      }
   }
}
