package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.client.overlay.weapon.FixedWingHudMetrics
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleWeaponRuntimeKt
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Entity
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object AircraftLandingGearWarningClient {
   private final val policy: AircraftLandingGearWarningPolicy = AircraftLandingGearWarningPolicy()
   private final var level: Any?
   private final var vehicle: VehicleEntity?

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val mc: Minecraft = Minecraft.getInstance()
         val player: LocalPlayer = mc.player
         var var10000: VehicleEntity
         if (mc.player == null) {
            var10000 = null
         } else {
            val var6: Entity = mc.player.getVehicle()
            var10000 = var6 as? VehicleEntity
            if ((var6 as? VehicleEntity) != null) {
               run label96@{
                  val retracted: VehicleEntity = var10000
                  if (player.isAlive()
                     && !player.isSpectator()
                     && var10000.isAlive()
                     && !var10000.isRemoved()
                     && !var10000.isWreck()
                     && var10000.level() === mc.level
                     && var10000.getSeatIndex(player as Entity) == 0
                     && var10000.getNthEntity(0) === player
                     && var10000.hasFixedWingLandingGear()) {
                     val `$this$any$iv`: java.lang.Iterable = var10000.getWeaponIds(0)
                     var var19: Boolean
                     if (`$this$any$iv` is java.util.Collection && (`$this$any$iv` as java.util.Collection).isEmpty()) {
                        var19 = false
                     } else {
                        run label111@{
                           for (Object element$iv : $this$any$iv) {
                              val var18: GunData = retracted.getGunData(`element$iv` as java.lang.String)
                              if (var18 != null && var18.get(GunProp.REQUIRES_RETRACTED_LANDING_GEAR)) {
                                 var19 = true
                                 return@label111
                              }
                           }

                           var19 = false
                        }
                     }

                     if (var19) {
                        var20 = true
                        return@label96
                     }
                  }

                  var20 = false
               }

               var10000 = if (var20) var10000 else null
            } else {
               var10000 = null
            }
         }

         if (level != mc.level || vehicle != var10000) {
            policy.reset()
            level = mc.level
            vehicle = var10000
         }

         if (var10000 != null && mc.player != null && !mc.isPaused()) {
            val var21: java.lang.Double = FixedWingHudMetrics.INSTANCE.speedKmh(var10000.getVehicleFlightPresentationSnapshot(1.0F))
            if (policy.update(
               var10000,
               VehicleWeaponRuntimeKt.permitsLandingGearShot(true, var10000.getGearUp(), var10000.getSynchedGearRot()),
               var21 ?: var10000.getAbsoluteSpeed() * 72.0
            )) {
               player.displayClientMessage(Component.literal("Warning: gear down! You cannot fire until the gear is retracted!") as Component, true)
               mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value() as SoundEvent, 1.0F) as SoundInstance)
            }
         }
      }
   }
}
