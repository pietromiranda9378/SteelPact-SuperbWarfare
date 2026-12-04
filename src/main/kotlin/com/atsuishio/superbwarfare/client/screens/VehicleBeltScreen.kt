package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleBeltSelection
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleBeltSelection.Belt
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.send.VehicleBeltSelectMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.ArrayList
import net.minecraft.client.KeyMapping
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Checkbox
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.LocalPlayer
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity

public class VehicleBeltScreen(vehicle: VehicleEntity, seat: Int) : Screen(Component.literal("Belts") as Component) {
   private final val vehicle: VehicleEntity
   private final val seat: Int
   private final val rows: ArrayList<com.atsuishio.superbwarfare.client.screens.VehicleBeltScreen.Row>
   private final var page: Int
   private final var save: Checkbox?

   init {
      this.vehicle = vehicle
      this.seat = seat
      this.rows = new ArrayList<>()
   }

   protected open fun init() {
      this.clearSetupInput()
      if (this.rows.isEmpty()) {
         for (java.lang.String weapon : VehicleBeltSelection.beltGuns(this.vehicle, this.seat)) {
            val var10000: GunData = this.vehicle.getGunData(left)
            if (var10000 != null) {
               val y: GunData = var10000
               val bottom: java.util.List = VehicleBeltSelection.belts(var10000)
               var `$i$f$indexOfFirst`: Int = 0
               val `index$iv`: java.util.Iterator = bottom.iterator()

               while (true) {
                  if (!`index$iv`.hasNext()) {
                     var29 = -1
                     break
                  }

                  if ((`index$iv`.next() as VehicleBeltSelection.Belt).getIndex() == y.selectedAmmoType.get()) {
                     var29 = `$i$f$indexOfFirst`
                     break
                  }

                  `$i$f$indexOfFirst`++
               }

               val checked: Int = RangesKt.coerceAtLeast(var29, 0)
               var `index$ivx`: Int = 0
               val var24: java.util.Iterator = bottom.iterator()

               while (true) {
                  if (!var24.hasNext()) {
                     var30 = -1
                     break
                  }

                  if ((var24.next() as VehicleBeltSelection.Belt).getIndex() == VehicleBeltSelection.secondary(y)) {
                     var30 = `index$ivx`
                     break
                  }

                  `index$ivx`++
               }

               run label83@{
                  val var31: java.lang.String = y.getDefault().getName()
                  if (var31 != null) {
                     var32 = if (!StringsKt.isBlank(var31)) var31 else null
                     if (var32 != null) {
                        return@label83
                     }
                  }

                  var32 = y.get(GunProp.NAME)
                  if (var32 == null) {
                     var32 = left
                  }
               }

               val var33: ArrayList = this.rows
               val var10004: java.lang.String = Component.translatable(var32).getString()
               var33.add(VehicleBeltScreen.Row(left, var10004, bottom, checked, var30, checked, var30, VehicleBeltSelection.configured(y)))
            }
         }
      }

      val var14: Int = this.rowsPerPage()
      this.page = RangesKt.coerceIn(this.page, 0, Math.max(0, (this.rows.size() - 1) / var14))
      val var15: Int = this.width / 2 - 160
      var var16: Int = 40

      for (VehicleBeltScreen.Row row : CollectionsKt.take(CollectionsKt.drop(this.rows, this.page * perPage), perPage)) {
         this.addRenderableWidget(
            Button.builder(Component.literal("<") as Component, VehicleBeltScreen::init$lambda$3).bounds(var15 + 70, var16 + 12, 20, 20).build() as GuiEventListener
         )
         this.addRenderableWidget(
            Button.builder(Component.literal(">") as Component, VehicleBeltScreen::init$lambda$4).bounds(var15 + 300, var16 + 12, 20, 20).build() as GuiEventListener
         )
         this.addRenderableWidget(
            Button.builder(Component.literal("<") as Component, VehicleBeltScreen::init$lambda$5).bounds(var15 + 70, var16 + 46, 20, 20).build() as GuiEventListener
         )
         this.addRenderableWidget(
            Button.builder(Component.literal(">") as Component, VehicleBeltScreen::init$lambda$6).bounds(var15 + 300, var16 + 46, 20, 20).build() as GuiEventListener
         )
         var16 += 84
      }

      val var18: Int = this.height - 30
      if (this.rows.size() > var14) {
         (this.addRenderableWidget(
               Button.builder(Component.literal("Previous guns") as Component, VehicleBeltScreen::init$lambda$7).bounds(var15, var18 - 26, 155, 20).build() as GuiEventListener
            ) as Button)
            .active = this.page > 0
         (this.addRenderableWidget(
               Button.builder(Component.literal("More guns") as Component, VehicleBeltScreen::init$lambda$8).bounds(var15 + 165, var18 - 26, 155, 20).build() as GuiEventListener
            ) as Button)
            .active = (this.page + 1) * var14 < this.rows.size()
      }

      val var20: Boolean = this.save != null && this.save.selected()
      this.save = this.addRenderableWidget(
         (Checkbox(var15, var18 - 2, 150, 20, Component.literal("Save for this vehicle") as Component, var20)) as GuiEventListener
      ) as Checkbox
      this.addRenderableWidget(
         Button.builder(Component.literal("Apply") as Component, VehicleBeltScreen::init$lambda$9).bounds(var15 + 165, var18, 75, 20).build() as GuiEventListener
      )
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_CANCEL, VehicleBeltScreen::init$lambda$10).bounds(var15 + 245, var18, 75, 20).build() as GuiEventListener
      )
   }

   private fun rowsPerPage(): Int {
      return Math.max(1, (this.height - 110) / 84)
   }

   private fun step(row: com.atsuishio.superbwarfare.client.screens.VehicleBeltScreen.Row, primary: Boolean, by: Int) {
      val n: Int = row.getBelts().size()
      if (primary) {
         row.setPrimary(Math.floorMod(row.getPrimary() + by, n))
      } else {
         row.setSecondary(Math.floorMod(row.getSecondary() + 1 + by, n + 1) - 1)
      }
   }

   private fun apply() {
      if (this.minecraft != null && this.minecraft.player != null) {
         val player: LocalPlayer = this.minecraft.player
         if (this.minecraft.player.getVehicle() === this.vehicle
            && this.vehicle.getSeatIndex(player as Entity) == this.seat
            && player.isAlive()
            && !this.vehicle.isRemoved()
            && !this.vehicle.isWreck()) {
            val keep: java.lang.Iterable = this.rows
            var var10000: Boolean
            if (this.rows is java.util.Collection && this.rows.isEmpty()) {
               var10000 = false
            } else {
               run label88@{
                  for (Object element$iv : $this$any$iv) {
                     if (!this.vehicle.getWeaponIds(this.seat).contains((secondary as VehicleBeltScreen.Row).getWeapon())) {
                        var10000 = true
                        return@label88
                     }
                  }

                  var10000 = false
               }
            }

            if (!var10000) {
               if (!VehicleBeltSelection.canEdit(this.vehicle)) {
                  return
               }

               val var8: Boolean = this.save != null && this.save.selected()
               val var12: java.util.Iterator = this.rows.iterator()
               val var9: java.util.Iterator = var12

               while (var9.hasNext()) {
                  val var13: Any = var9.next()
                  val var10: VehicleBeltScreen.Row = var13 as VehicleBeltScreen.Row
                  if (!(var13 as VehicleBeltScreen.Row).getConfigured()
                     || var8
                     || (var13 as VehicleBeltScreen.Row).getPrimary() != (var13 as VehicleBeltScreen.Row).getLoadedPrimary()
                     || (var13 as VehicleBeltScreen.Row).getSecondary() != (var13 as VehicleBeltScreen.Row).getLoadedSecondary()) {
                     val var14: VehicleBeltSelection.Belt = CollectionsKt.getOrNull(var10.getBelts(), var10.getSecondary()) as VehicleBeltSelection.Belt
                     MinecraftUtil.sendPacketToServer(
                        VehicleBeltSelectMessage(
                           var10.getWeapon(), var10.getBelts().get(var10.getPrimary()).getIndex(), if (var14 != null) var14.getIndex() else -1, var8
                        )
                     )
                  }
               }

               this.onClose()
               return
            }
         }

         this.onClose()
      }
   }

   private fun clearSetupInput() {
      val var2: Array<KeyMapping>
      for (KeyMapping mapping : var2) {
         while (mapping.consumeClick()) {
         }

         mapping.setDown(false)
      }
   }

   public open fun removed() {
      this.clearSetupInput()
      super.removed()
   }

   public open fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
      this.renderBackground(graphics)
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 12, 16777215)
      val stopped: Boolean = VehicleBeltSelection.canEdit(this.vehicle)
      graphics.drawCenteredString(
         this.font,
         Component.literal(
            if (stopped) "Primary is loaded now; the cycle-ammo key swaps to the secondary belt" else "The vehicle is moving: stop on the ground to apply"
         ) as Component,
         this.width / 2,
         24,
         if (stopped) 10526880 else 16736352
      )
      val left: Int = this.width / 2 - 160
      var y: Int = 40
      val perPage: Int = this.rowsPerPage()

      for (VehicleBeltScreen.Row row : CollectionsKt.take(CollectionsKt.drop(this.rows, this.page * perPage), perPage)) {
         var s: VehicleBeltSelection.Belt
         var var18: java.lang.String
         var var10000: GuiGraphics
         run label37@{
            graphics.drawString(this.font, row.getName(), left, y, 16777215)
            val p: VehicleBeltSelection.Belt = row.getBelts().get(row.getPrimary())
            graphics.drawString(this.font, "Primary", left, y + 18, 12632256)
            graphics.drawCenteredString(this.font, this.display(p.getName()), left + 195, y + 18, 16769152)
            s = CollectionsKt.getOrNull(row.getBelts(), row.getSecondary()) as VehicleBeltSelection.Belt
            graphics.drawString(this.font, this.trim(this.sequence(p)), left + 8, y + 34, 13684944)
            graphics.drawString(this.font, "Secondary", left, y + 52, 12632256)
            var10000 = graphics
            if (s != null) {
               var18 = s.getName()
               if (var18 != null) {
                  val var17: java.lang.String = this.display(var18)
                  var10000 = graphics
                  var18 = var17
                  if (var17 != null) {
                     return@label37
                  }
               }
            }

            var18 = "None"
         }

         var10000.drawCenteredString(this.font, var18, left + 195, y + 52, if (s == null) 8421504 else 16769152)
         if (s != null) {
            graphics.drawString(this.font, this.trim(this.sequence(s)), left + 8, y + 68, 13684944)
         }

         y += 84
      }

      super.render(graphics, mouseX, mouseY, partialTick)
   }

   private fun display(name: String): String {
      val var10000: MatchResult = SUFFIX.matchEntire(name)
      if (var10000 == null) {
         val var3: java.lang.String = Component.translatable(name).getString()
         return var3
      } else {
         return "${Component.translatable(var10000.getGroupValues().get(1) as java.lang.String).getString()}${var10000.getGroupValues().get(2)}"
      }
   }

   private fun sequence(belt: Belt): String {
      val `$this$map$iv`: java.lang.Iterable = belt.getRounds()
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

      for (Object item$iv$iv : $this$map$iv) {
         `destination$iv$iv`.add(
            VehicleBeltSelection.BeltRound.copy$default(
               `item$iv$iv` as VehicleBeltSelection.BeltRound, 0, this.display((`item$iv$iv` as VehicleBeltSelection.BeltRound).getLabel()), null, 5, null
            )
         )
      }

      return VehicleBeltSelection.sequenceText(`destination$iv$iv` as MutableList<VehicleBeltSelection.BeltRound>)
   }

   private fun trim(text: String): String {
      val room: Int = this.width - (this.width / 2 - 152) - 8
      return if (this.font.width(text) <= room) text else "${this.font.plainSubstrByWidth(text, room - this.font.width("..."))}..."
   }

   public open fun isPauseScreen(): Boolean {
      return false
   }

   @JvmStatic
   fun `init$lambda$3`(`this$0`: VehicleBeltScreen, `$row`: VehicleBeltScreen.Row, it: Button) {
      `this$0`.step(`$row`, true, -1)
   }

   @JvmStatic
   fun `init$lambda$4`(`this$0`: VehicleBeltScreen, `$row`: VehicleBeltScreen.Row, it: Button) {
      `this$0`.step(`$row`, true, 1)
   }

   @JvmStatic
   fun `init$lambda$5`(`this$0`: VehicleBeltScreen, `$row`: VehicleBeltScreen.Row, it: Button) {
      `this$0`.step(`$row`, false, -1)
   }

   @JvmStatic
   fun `init$lambda$6`(`this$0`: VehicleBeltScreen, `$row`: VehicleBeltScreen.Row, it: Button) {
      `this$0`.step(`$row`, false, 1)
   }

   @JvmStatic
   fun `init$lambda$7`(`this$0`: VehicleBeltScreen, it: Button) {
      `this$0`.page += -1
      `this$0`.rebuildWidgets()
   }

   @JvmStatic
   fun `init$lambda$8`(`this$0`: VehicleBeltScreen, it: Button) {
      val var2: Int = `this$0`.page++
      `this$0`.rebuildWidgets()
   }

   @JvmStatic
   fun `init$lambda$9`(`this$0`: VehicleBeltScreen, it: Button) {
      `this$0`.apply()
   }

   @JvmStatic
   fun `init$lambda$10`(`this$0`: VehicleBeltScreen, it: Button) {
      `this$0`.onClose()
   }

   private companion object {
      public const val ROW_HEIGHT: Int
      public final val SUFFIX: Regex
   }

   private class Row(weapon: String,
      name: String,
      belts: List<Belt>,
      primary: Int,
      secondary: Int,
      loadedPrimary: Int,
      loadedSecondary: Int,
      configured: Boolean
   ) {
      public final val weapon: String
      public final val name: String
      public final val belts: List<Belt>

      public final var primary: Int
         internal set

      public final var secondary: Int
         internal set

      public final val loadedPrimary: Int
      public final val loadedSecondary: Int
      public final val configured: Boolean

      init {
         this.weapon = weapon
         this.name = name
         this.belts = belts
         this.primary = primary
         this.secondary = secondary
         this.loadedPrimary = loadedPrimary
         this.loadedSecondary = loadedSecondary
         this.configured = configured
      }
   }
}
