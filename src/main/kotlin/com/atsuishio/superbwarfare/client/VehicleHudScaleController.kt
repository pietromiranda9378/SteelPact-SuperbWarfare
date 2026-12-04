package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.UUID
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object VehicleHudScaleController {
   private final var owned: Boolean
   private final var manualOverride: Boolean
   private final var forcedScale: Int = 2
   private final var sessionPlayer: UUID?
   private final var sessionVehicle: UUID?
   private final var sessionLevel: Any?
   private final var sessionEntryWasOne: Boolean

   public fun tick() {
      val player: LocalPlayer = Minecraft.getInstance().player
      if (player == null) {
         this.reset()
      } else {
         this.sync(player as Player)
      }
   }

   public fun sync(player: Player?) {
      val minecraft: Minecraft = Minecraft.getInstance()
      val eligible: Entity = if (player != null) player.getVehicle() else null
      val vehicle: VehicleEntity = eligible as? VehicleEntity
      if (player == null || player.isSpectator() || player.isDeadOrDying() || (eligible as? VehicleEntity) == null) {
         this.reset()
      } else {
         var level: Level
         var var11: Boolean
         run label82@{
            run label81@{
               level = player.level()
               if (sessionPlayer != null) {
                  if (!(sessionPlayer == player.getUUID())) {
                     return@label81
                  }

                  val var10000: UUID = sessionVehicle
                  if (!(var10000 == vehicle.getUUID()) || sessionLevel != level) {
                     return@label81
                  }
               }

               var11 = false
               return@label82
            }

            var11 = true
         }

         if (var11) {
            this.release(minecraft)
            manualOverride = false
            sessionPlayer = null
            sessionVehicle = null
            sessionLevel = null
            sessionEntryWasOne = false
         }

         if (sessionPlayer == null) {
            run label68@{
               sessionPlayer = player.getUUID()
               sessionVehicle = vehicle.getUUID()
               sessionLevel = level
               val var12: Int = minecraft.options.guiScale().get() as Int
               if (var12 != null) {
                  if (var12 == 1) {
                     var11 = true
                     return@label68
                  }
               }

               var11 = false
            }

            sessionEntryWasOne = var11
         }

         if (!owned) {
            if (sessionEntryWasOne && !manualOverride) {
               val var15: Int = minecraft.options.guiScale().get() as Int
               if (var15 != null) {
                  if (var15 == 1) {
                     forcedScale = 2
                     minecraft.options.guiScale().set(forcedScale)
                     owned = true
                     return
                  }
               }

               manualOverride = true
            }
         } else {
            val var14: Int = minecraft.options.guiScale().get() as Int
            val var9: Int = forcedScale
            if (var14 != null) {
               if (var14 == var9) {
                  return
               }
            }

            owned = false
            manualOverride = true
         }
      }
   }

   public fun reset() {
      val var10001: Minecraft = Minecraft.getInstance()
      this.release(var10001)
      owned = false
      manualOverride = false
      sessionPlayer = null
      sessionVehicle = null
      sessionLevel = null
      sessionEntryWasOne = false
   }

   private fun release(minecraft: Minecraft) {
      if (owned) {
         val var10000: Int = minecraft.options.guiScale().get() as Int
         val var2: Int = forcedScale
         if (var10000 != null) {
            if (var10000 == var2) {
               minecraft.options.guiScale().set(1)
            }
         }
      }

      owned = false
   }
}
