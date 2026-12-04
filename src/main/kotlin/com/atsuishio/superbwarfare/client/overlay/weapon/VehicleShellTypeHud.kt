package com.atsuishio.superbwarfare.client.overlay.weapon

import com.atsuishio.superbwarfare.api.projectile.ProjectileCombatDescriptor
import com.atsuishio.superbwarfare.api.projectile.ProjectileHullDamageClass
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile
import com.atsuishio.superbwarfare.client.overlay.GroundHudLayout
import com.atsuishio.superbwarfare.client.weapon.VehicleSelectedRoundMetadata
import com.atsuishio.superbwarfare.client.weapon.VehicleSelectedRoundSnapshot
import com.atsuishio.superbwarfare.client.weapon.VehicleWeaponHudSnapshot
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.NominalBallisticsDescriptor
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import java.util.NoSuchElementException
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player

public object VehicleShellTypeHud {
   public fun render(graphics: GuiGraphics, player: Player, vehicle: VehicleEntity, width: Int, height: Int, amberLineY: Int) {
      val seat: Int = vehicle.getSeatIndex(player as Entity)
      if (seat >= 0 && vehicle.banHand(player as LivingEntity)) {
         val var10000: GunData = vehicle.getGunData(seat, vehicle.getPrimaryWeaponIndex(seat))
         if (var10000 != null) {
            val var42: VehicleSelectedRoundSnapshot = VehicleSelectedRoundSnapshot.Companion.capture(var10000)
            if (var42 != null) {
               val var43: java.lang.String = this.typeKey$superbwarfare(var42.getType())
               val var44: java.lang.String = if (var43 != null) Component.translatable(var43).getString() else null
               val var45: VehicleSelectedRoundMetadata = VehicleSelectedRoundMetadata.INSTANCE
               val var10001: Component = var42.getDesignation()
               val var31: java.lang.String = CollectionsKt.joinToString$default(
                  CollectionsKt.listOfNotNull(
                     new java.lang.String[]{var44, var45.separateDesignation(if (var10001 != null) var10001.getString() else null, var44)}
                  ),
                  " | ",
                  null,
                  null,
                  0,
                  null,
                  null,
                  62,
                  null
               )
               val var46: java.lang.String = if (!StringsKt.isBlank(var31)) var31 else null
               if (var46 != null) {
                  var var29: Font
                  run label82@{
                     var29 = Minecraft.getInstance().font
                     val var47: VehicleWeaponHudSnapshot = VehicleWeaponHudSnapshot.Companion.capture(vehicle, player)
                     if (var47 != null) {
                        val var48: java.util.List = var47.getSystems()
                        if (var48 != null) {
                           var49 = var48.size()
                           return@label82
                        }
                     }

                     var49 = 0
                  }

                  val layout: GroundHudLayout = GroundHudLayout(width, height, var49)
                  val var50: Int = this.labelTop$superbwarfare(amberLineY, 0, layout.getFirstRowTop() - 23, height, var29.lineHeight)
                  if (var50 != null) {
                     val var33: Int = var50
                     val available: Int = layout.getShellWidth()
                     val first: java.lang.String = var29.plainSubstrByWidth(var46, available)
                     val var51: java.lang.String = var46.substring(first.length())
                     val rest: java.lang.String = StringsKt.trim(var51).toString()
                     val var52: java.util.List = if (StringsKt.isBlank(rest))
                        CollectionsKt.listOf(first)
                        else
                        CollectionsKt.listOf(
                           new java.lang.String[]{
                              first, if (var29.width(rest) <= available) rest else "${var29.plainSubstrByWidth(rest, available - var29.width("…"))}…"
                           }
                        )
                     val left: java.util.Iterator = var52.iterator()
                     if (!left.hasNext()) {
                        throw NoSuchElementException()
                     } else {
                        var var36: Int = var29.width(left.next() as java.lang.String)

                        while (left.hasNext()) {
                           val var39: Int = var29.width(left.next() as java.lang.String)
                           if (var36 < var39) {
                              var36 = var39
                           }
                        }

                        val var34: Int = var36
                        val right: Int = layout.getPanelRight()
                        val var35: Int = right - var36
                        graphics.fill(right - var36, amberLineY, right, amberLineY + 1, -21184)
                        graphics.fill(var35 - 2, var33 - 2, right + 2, var33 + var52.size() * var29.lineHeight + 1, -1876940234)
                        val var37: java.util.Iterator = var52.iterator()
                        var var40: Int = 0

                        while (var37.hasNext()) {
                           val var41: Int = var40++
                           val line: java.lang.String = var37.next() as java.lang.String
                           graphics.drawString(var29, line, var35 + (var34 - var29.width(line)) / 2, var33 + var41 * var29.lineHeight, -920329, true)
                        }
                     }
                  }
               }
            }
         }
      }
   }

   internal fun selectedTypeKey(data: GunData): String? {
      val profileName: Int = data.get(GunProp.AMMO_CONSUMER).size()
      val profileId: Int = data.selectedAmmoType.get()
      if (0 > profileId || profileId >= profileName) {
         return null
      } else {
         val var10000: NominalBallisticsDescriptor = data.get(GunProp.NOMINAL_BALLISTICS)
         if (var10000 != null) {
            val var8: java.lang.String = var10000.getProjectileProfile()
            if (var8 != null) {
               val var9: ResourceLocation = ResourceLocation.tryParse(var8)
               if (var9 == null) {
                  return null
               }

               val var10: ResolvedProjectileProfile = ProjectileProfiles.resolve(var9)
               if (var10 == null) {
                  return null
               }

               val var10001: ProjectileCombatDescriptor = var10.getCombat()
               return this.typeKey$superbwarfare(if (var10001 != null) var10001.getHullDamageClass() else null)
            }
         }

         return null
      }
   }

   internal fun typeKey(type: ProjectileHullDamageClass?): String? {
      var var10000: java.lang.String
      switch (type == null ? -1 : VehicleShellTypeHud.WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
         case -1:
         case 9:
            var10000 = null
            break
         case 0:
         default:
            throw NoWhenBranchMatchedException()
         case 1:
            var10000 = "hud.superbwarfare.shell_type.atgm"
            break
         case 2:
            var10000 = "hud.superbwarfare.shell_type.heat"
            break
         case 3:
            var10000 = "hud.superbwarfare.shell_type.heat_fs"
            break
         case 4:
            var10000 = "hud.superbwarfare.shell_type.he"
            break
         case 5:
            var10000 = "hud.superbwarfare.shell_type.aphe"
            break
         case 6:
            var10000 = "hud.superbwarfare.shell_type.apcr"
            break
         case 7:
            var10000 = "hud.superbwarfare.shell_type.apds"
            break
         case 8:
            var10000 = "hud.superbwarfare.shell_type.apfsds"
      }

      return var10000
   }

   internal fun labelTop(lineY: Int, zoneTop: Int, zoneBottom: Int, screenHeight: Int, fontHeight: Int): Int? {
      val var7: Int = lineY + 4
      val it: Int = var7.toInt()
      return if (fontHeight > 0 && it >= zoneTop && it + fontHeight <= Math.min(zoneBottom, screenHeight - 24)) var7 else null
   }
}
