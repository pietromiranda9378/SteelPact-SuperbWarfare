package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombPredictor
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreWeapons
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombPredictor.Release
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.client.multiplayer.PlayerInfo
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.RenderType
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RenderGuiEvent.Post
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix4f

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object AircraftBombHud {
   private const val MAX_LEAD_TICKS: Int = 20
   private final var vehicle: VehicleEntity?
   private final var weapon: String?
   private final var point: Vec3?
   private final var previousPoint: Vec3?
   private final var trackerBase: Vec3?
   private final var trackerAge: Int

   private fun selectedBomb(current: VehicleEntity): String? {
      val `$this$firstOrNull$iv`: Array<java.lang.String> = new java.lang.String[]{current.getGunName(0), null}
      var var10000: Array<java.lang.String> = `$this$firstOrNull$iv`
      var var10001: Byte = 1
      val var10002: Int = current.getSecondaryWeaponIndex(0)
      val var19: java.lang.String
      if (var10002 != null) {
         val var12: java.lang.String = current.getGunName(0, var10002.toInt())
         var10000 = `$this$firstOrNull$iv`
         var10001 = 1
         var19 = var12
      } else {
         var19 = null
      }

      var10000[var10001] = var19
      val var4: java.util.Iterator = SequencesKt.filterNotNull(SequencesKt.sequenceOf(`$this$firstOrNull$iv`)).iterator()

      while (true) {
         if (var4.hasNext()) {
            val var14: Any = var4.next()
            val var17: java.lang.String = AircraftStoreWeapons.INSTANCE.mountId(var14 as java.lang.String)
            if (var17 == null || !AircraftBombPredictor.isFreeFall(AircraftArmamentManager.INSTANCE.equippedStore$superbwarfare(current, var17))) {
               continue
            }

            var10000 = (java.lang.String[])var14
            break
         }

         var10000 = null
         break
      }

      return var10000 as java.lang.String
   }

   private fun reset() {
      point = null
      previousPoint = null
      trackerBase = null
      trackerAge = 0
   }

   private fun release(mc: Minecraft, current: VehicleEntity): Release {
      val base: Vec3 = current.getPositionCodec().decode(0L, 0L, 0L)
      if (!(base == trackerBase)) {
         trackerBase = base
         trackerAge = 0
      } else {
         val snapshot: Int = trackerAge++
      }

      val var11: VehicleFlightInstrumentSnapshot = current.getVehicleFlightInstrumentSnapshot(1.0F)
      val motion: Vec3 = if (current.resolveVehicleFlightStrategy() != null && var11.getSequence() != VehicleFlightInstrumentSnapshot.EMPTY.getSequence())
         var11.getMotion()
         else
         current.getDeltaMovement()
      var latencyMs: Double = motion.x
      if (!java.lang.Double.isInfinite(motion.x) && !java.lang.Double.isNaN(latencyMs)) {
         latencyMs = motion.y
         if (!java.lang.Double.isInfinite(motion.y) && !java.lang.Double.isNaN(latencyMs)) {
            latencyMs = motion.z
            if (!java.lang.Double.isInfinite(motion.z) && !java.lang.Double.isNaN(latencyMs) && !(base.distanceToSqr(current.position()) > 4096.0)) {
               var var17: Int
               run label46@{
                  if (mc.player != null) {
                     run label43@{
                        val it: LocalPlayer = mc.player
                        val var10000: ClientPacketListener = mc.getConnection()
                        if (var10000 != null) {
                           val var15: PlayerInfo = var10000.getPlayerInfo(it.getUUID())
                           if (var15 != null) {
                              var16 = var15.getLatency()
                              return@label43
                           }
                        }

                        var16 = null
                     }

                     if (var16 != null) {
                        var17 = var16
                        return@label46
                     }
                  }

                  var17 = 0
               }

               val var18: Vec3 = base.add(
                  motion.scale(RangesKt.coerceIn.toDouble()(trackerAge + Math.round.toInt()(RangesKt.coerceAtLeast(var17, 0).toDouble() / 50.0), 0, 20))
               )
               return AircraftBombPredictor.Release(var18, motion)
            }
         }
      }

      val var10002: Vec3 = current.position()
      return AircraftBombPredictor.Release(var10002, motion)
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val mc: Minecraft = Minecraft.getInstance()
         if (!mc.isPaused()) {
            val selected: Entity = if (mc.player != null) mc.player.getVehicle() else null
            val current: VehicleEntity = selected as? VehicleEntity
            val var9: java.lang.String = if ((selected as? VehicleEntity) != null) this.selectedBomb(selected as? VehicleEntity) else null
            if (current != vehicle || !(var9 == weapon)) {
               this.reset()
               vehicle = current
               weapon = var9
            }

            if (current != null && var9 != null && mc.player != null && current.getSeatIndex(mc.player as Entity) == 0) {
               val next: Vec3 = AircraftBombPredictor.predictImpact(current, var9, this.release(mc, current))
               previousPoint = if (next != null && point != null) point else next
               point = next
               return
            } else {
               this.reset()
            }
         }
      }
   }

   @SubscribeEvent
   public fun render(event: Post) {
      val mc: Minecraft = Minecraft.getInstance()
      val from: Entity = if (mc.player != null) mc.player.getVehicle() else null
      val var10000: VehicleEntity = from as? VehicleEntity
      if ((from as? VehicleEntity) != null) {
         if (var10000 === vehicle && this.selectedBomb(var10000) == weapon && !mc.options.hideGui && mc.screen == null) {
            if (point != null) {
               var var26: Vec3 = previousPoint
               if (previousPoint == null) {
                  var26 = point
               }

               val var27: Vec3 = var26.lerp(point, RangesKt.coerceIn(event.getPartialTick().toDouble(), 0.0, 1.0))
               val center: Vec3 = VectorToolKt.worldToScreen(var27)
               val width: Int = mc.getWindow().getGuiScaledWidth()
               val height: Int = mc.getWindow().getGuiScaledHeight()
               if (!(center.z <= 0.0)) {
                  var g: Double = center.x
                  if (!java.lang.Double.isInfinite(center.x) && !java.lang.Double.isNaN(g)) {
                     g = center.y
                     if (!java.lang.Double.isInfinite(center.y)
                        && !java.lang.Double.isNaN(g)
                        && 0.0 <= center.x
                        && center.x <= width
                        && 0.0 <= center.y
                        && center.y <= height) {
                        val var23: GuiGraphics = event.getGuiGraphics()
                        val buffer: VertexConsumer = var23.bufferSource().getBuffer(RenderType.gui())
                        val var25: Matrix4f = var23.pose().last().pose()

                        for (int i = 0; i < 64; i++) {
                           val a: Double = i * Math.PI / 32
                           val b: Double = (i + 1) * Math.PI / 32
                           render$vertex(buffer, var25, center.x + Math.cos(a) * 14.8, center.y + Math.sin(a) * 14.8)
                           render$vertex(buffer, var25, center.x + Math.cos(b) * 14.8, center.y + Math.sin(b) * 14.8)
                           render$vertex(buffer, var25, center.x + Math.cos(b) * 16.0, center.y + Math.sin(b) * 16.0)
                           render$vertex(buffer, var25, center.x + Math.cos(a) * 16.0, center.y + Math.sin(a) * 16.0)
                        }

                        render$quad(buffer, var25, center.x - 5.0, center.y - 0.6, center.x + 5.0, center.y + 0.6)
                        render$quad(buffer, var25, center.x - 0.6, center.y - 5.0, center.x + 0.6, center.y - 0.6)
                        render$quad(buffer, var25, center.x - 0.6, center.y + 0.6, center.x + 0.6, center.y + 5.0)
                        return
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   fun `render$vertex`(buffer: VertexConsumer, matrix: Matrix4f, x: Double, y: Double) {
      buffer.vertex(matrix, x.toFloat(), y.toFloat(), 0.0F).color(255, 255, 255, 230).endVertex()
   }

   @JvmStatic
   fun `render$quad`(buffer: VertexConsumer, matrix: Matrix4f, x0: Double, y0: Double, x1: Double, y1: Double) {
      render$vertex(buffer, matrix, x0, y0)
      render$vertex(buffer, matrix, x0, y1)
      render$vertex(buffer, matrix, x1, y1)
      render$vertex(buffer, matrix, x1, y0)
   }
}
