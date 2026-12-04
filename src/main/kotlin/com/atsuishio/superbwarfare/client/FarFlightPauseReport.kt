package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.Mod
import java.util.Arrays
import java.util.Locale
import net.minecraft.client.Minecraft
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.apache.logging.log4j.Logger

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object FarFlightPauseReport {
   private const val EVERY_NS: Long = 10000000000L
   private final var moved: Int
   private final var back: Int
   private final var inside: Int
   private final var worstBack: Double
   private final var worstLabel: String = ""
   private final var inPlace: Int
   private final var lastNs: Long = java.lang.Long.MIN_VALUE

   @JvmStatic
   public fun paused(entity: Entity, from: Vec3, to: Vec3, velocity: Vec3) {
      val distance: Double = from.distanceTo(to)
      if (distance < 1.0E-6) {
         val var22: Int = inPlace++
      } else {
         val backwards: Boolean = to.subtract(from).dot(velocity) < 0.0
         val minecraft: Minecraft = Minecraft.getInstance()
         val camera: Vec3 = minecraft.gameRenderer.getMainCamera().getPosition()
         val cameraDistance: Double = camera.distanceTo(from)
         val renderBlocks: Double = minecraft.options.getEffectiveRenderDistance() * 16.0
         val insideRender: Boolean = Math.sqrt((from.x - camera.x) * (from.x - camera.x) + (from.z - camera.z) * (from.z - camera.z)) <= renderBlocks
         val var10000: java.lang.String = EntityType.getKey(entity.getType()).toString()
         var now: Int = moved++
         if (insideRender) {
            now = inside++
         }

         if (backwards) {
            now = back++
            if (distance >= worstBack) {
               worstBack = distance
               val var10001: java.lang.String = entity.getStringUUID()
               val var20: Locale = Locale.ROOT
               val var21: Array<Any> = new Object[]{cameraDistance}
               val var10002: java.lang.String = java.lang.String.format(var20, "%.1f", Arrays.copyOf(var21, var21.length))
               worstLabel = "$var10000 $var10001 $var10002 blocks from the camera"
            }
         }

         val var33: Logger = Mod.LOGGER
         val var34: Int = entity.getId()
         val var10003: java.lang.String = entity.getStringUUID()
         var var29: Locale = Locale.ROOT
         var var31: Array<Any> = new Object[]{distance}
         val var10005: java.lang.String = java.lang.String.format(var29, "%.3f", Arrays.copyOf(var31, var31.length))
         val var10006: java.lang.Boolean = backwards
         var29 = Locale.ROOT
         var31 = new Object[]{cameraDistance}
         val var10007: java.lang.String = java.lang.String.format(var29, "%.1f", Arrays.copyOf(var31, var31.length))
         var33.debug(
            "[SBW PROJECTILE] Far-flight pause move: id={} uuid={} type={} moved={} backwards={} camera_distance={} inside_render_distance={} render_blocks={} game_time={} ns={}",
            var34,
            var10003,
            var10000,
            var10005,
            var10006,
            var10007,
            insideRender,
            renderBlocks,
            entity.level().getGameTime(),
            System.nanoTime()
         )
         val var28: Long = System.nanoTime()
         if (lastNs == java.lang.Long.MIN_VALUE || var28 - lastNs >= 10000000000L) {
            INSTANCE.log(var28, "")
         }
      }
   }

   private fun log(now: Long, suffix: String) {
      lastNs = now
      val var10000: Logger = Mod.LOGGER
      var var10001: java.lang.String = "[SBW PROJECTILE] Far-flight pause moved {} client round(s) to the server's held state ({} back along their flight, max {} blocks: {}; {} inside the render distance); {} paused where they were{}"
      val var10002: Int = moved
      val var10003: Int = back
      val var5: Locale = Locale.ROOT
      val var6: Array<Any> = new Object[]{Math.max(0.0, worstBack)}
      val var10004: java.lang.String = java.lang.String.format(var5, "%.2f", Arrays.copyOf(var6, var6.length))
      val var13: java.lang.CharSequence = worstLabel
      val var10005: Any
      if (worstLabel.length() == 0) {
         var10001 = "[SBW PROJECTILE] Far-flight pause moved {} client round(s) to the server's held state ({} back along their flight, max {} blocks: {}; {} inside the render distance); {} paused where they were{}"
         var10005 = "none"
      } else {
         var10005 = var13
      }

      var10000.warn(var10001, var10002, var10003, var10004, var10005, inside, inPlace, suffix)
      moved = 0
      back = 0
      inside = 0
      worstBack = 0.0
      worstLabel = ""
      inPlace = 0
   }

   @SubscribeEvent
   public fun loggedOut(event: LoggingOut) {
      if (moved > 0 || inPlace > 0) {
         this.log(System.nanoTime(), " (logged at disconnect)")
      }

      lastNs = java.lang.Long.MIN_VALUE
   }
}
