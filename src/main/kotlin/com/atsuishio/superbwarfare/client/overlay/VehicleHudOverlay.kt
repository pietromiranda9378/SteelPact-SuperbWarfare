package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleLaserRangefinder
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient
import com.atsuishio.superbwarfare.client.VehicleHudScaleController
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomController
import com.atsuishio.superbwarfare.client.camera.VehicleOpticalZoomView
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltFamily
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltProfile
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.network.VehicleGeometricZeroWireStatus
import com.atsuishio.superbwarfare.tools.FormatTool
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import java.util.Locale
import kotlin.enums.EnumEntries
import kotlin.jvm.functions.Function1
import kotlin.jvm.internal.Ref.ObjectRef
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import org.joml.Math
import top.theillusivec4.curios.api.CuriosApi
import top.theillusivec4.curios.api.SlotResult
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler

@OnlyIn(Dist.CLIENT)
public object VehicleHudOverlay : CommonOverlay("vehicle_hud") {
   private final val ARMOR: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/armor.png")
   private final val ENERGY: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/energy.png")
   private final val VALUE_BAR: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/value_bar.png")
   private final val VALUE_FRAME: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/value_frame.png")
   private final val DRIVER: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/driver.png")
   private final val PASSENGER: ResourceLocation = Mod.Companion.loc("textures/overlay/vehicle/base/passenger.png")
   private final val HIT_MARKER: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/hit_marker.png")
   private final val HIT_MARKER_VEHICLE: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/hit_marker_vehicle.png")
   private final val HEADSHOT_MARKER: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/headshot_marker.png")
   private final val KILL_MARKER_1: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_1.png")
   private final val KILL_MARKER_2: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_2.png")
   private final val KILL_MARKER_3: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_3.png")
   private final val KILL_MARKER_4: ResourceLocation = Mod.Companion.loc("textures/overlay/crosshair/kill_marker_4.png")

   public override fun RenderContext.render() {
      VehicleHudScaleController.INSTANCE.sync(`$this$render`.getPlayer() as Player)
      if (this.shouldRenderHud(`$this$render`.getPlayer() as Player)) {
         val entity: Entity = `$this$render`.getPlayer().getVehicle()
         if (entity is VehicleEntity) {
            val poseStack: PoseStack = `$this$render`.getGuiGraphics().pose()
            poseStack.pushPose()
            RenderSystem.disableDepthTest()
            RenderSystem.depthMask(false)
            RenderSystem.enableBlend()
            RenderSystem.setShader(VehicleHudOverlay::render$lambda$0)
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
            if (!((entity as VehicleEntity).computed().getHudType() == "@Land")) {
               val compatHeight: Int = this.getArmorPlateCompatHeight(`$this$render`.getPlayer() as Player)
               if ((entity as VehicleEntity).isOperationalPowerLimited() && (entity as VehicleEntity).hasEnergyStorage()) {
                  val energy: Float = (entity as VehicleEntity).getEnergy()
                  val `$this$render_u24lambda_u241`: Float = (entity as VehicleEntity).getMaxEnergy()
                  RenderHelper.preciseBlit(
                     `$this$render`.getGuiGraphics(),
                     ENERGY,
                     10.0F,
                     (float)(`$this$render`.getScreenHeight() - 22 - compatHeight),
                     100.0F,
                     0.0F,
                     0.0F,
                     8.0F,
                     8.0F,
                     8.0F,
                     8.0F
                  )
                  RenderHelper.preciseBlit(
                     `$this$render`.getGuiGraphics(),
                     VALUE_FRAME,
                     20.0F,
                     (float)(`$this$render`.getScreenHeight() - 21 - compatHeight),
                     100.0F,
                     0.0F,
                     0.0F,
                     60.0F,
                     6.0F,
                     60.0F,
                     6.0F
                  )
                  RenderHelper.preciseBlit(
                     `$this$render`.getGuiGraphics(),
                     VALUE_BAR,
                     20.0F,
                     (float)(`$this$render`.getScreenHeight() - 21 - compatHeight),
                     100.0F,
                     0.0F,
                     0.0F,
                     (float)((int)(60.toFloat() * energy / `$this$render_u24lambda_u241`)),
                     6.0F,
                     60.0F,
                     6.0F
                  )
               }

               val health: Float = (entity as VehicleEntity).getHealth()
               val maxHealth: Float = (entity as VehicleEntity).getMaxHealth()
               RenderHelper.preciseBlit(
                  `$this$render`.getGuiGraphics(),
                  ARMOR,
                  10.0F,
                  (float)(`$this$render`.getScreenHeight() - 13 - compatHeight),
                  100.0F,
                  0.0F,
                  0.0F,
                  8.0F,
                  8.0F,
                  8.0F,
                  8.0F
               )
               RenderHelper.preciseBlit(
                  `$this$render`.getGuiGraphics(),
                  VALUE_FRAME,
                  20.0F,
                  (float)(`$this$render`.getScreenHeight() - 12 - compatHeight),
                  100.0F,
                  0.0F,
                  0.0F,
                  60.0F,
                  6.0F,
                  60.0F,
                  6.0F
               )
               RenderHelper.preciseBlit(
                  `$this$render`.getGuiGraphics(),
                  VALUE_BAR,
                  20.0F,
                  (float)(`$this$render`.getScreenHeight() - 12 - compatHeight),
                  100.0F,
                  0.0F,
                  0.0F,
                  (float)((int)(60.toFloat() * health / maxHealth)),
                  6.0F,
                  60.0F,
                  6.0F
               )
            }

            if (AircraftDamageSections.segmented(entity as VehicleEntity)) {
               AircraftModuleHud.INSTANCE
                  .render(`$this$render`.getGuiGraphics(), entity as VehicleEntity, `$this$render`.getScreenWidth(), `$this$render`.getScreenHeight())
            }

            this.renderWeaponInfo(`$this$render`.getGuiGraphics(), entity as VehicleEntity, `$this$render`.getScreenWidth(), `$this$render`.getScreenHeight())
            this.renderGroundSpeed(
               `$this$render`.getGuiGraphics(),
               entity as VehicleEntity,
               `$this$render`.getPartialTick(),
               `$this$render`.getScreenWidth(),
               `$this$render`.getScreenHeight()
            )
            this.renderGroundZero(`$this$render`.getGuiGraphics(), entity as VehicleEntity, `$this$render`.getScreenWidth(), `$this$render`.getScreenHeight())
            this.renderPassengerInfo(
               `$this$render`.getGuiGraphics(), entity as VehicleEntity, `$this$render`.getScreenWidth(), `$this$render`.getScreenHeight()
            )
            this.renderOpticalZoomInfo(
               `$this$render`.getGuiGraphics(),
               `$this$render`.getPlayer() as Player,
               entity as VehicleEntity,
               `$this$render`.getScreenWidth(),
               `$this$render`.getScreenHeight()
            )
            poseStack.popPose()
         }
      }
   }

   private fun renderGroundSpeed(guiGraphics: GuiGraphics, vehicle: VehicleEntity, partialTick: Float, screenWidth: Int, screenHeight: Int) {
      if (vehicle.computed().getHudType() == "@Land") {
         GroundVehicleStatusHud.INSTANCE.render(guiGraphics, vehicle, partialTick, screenWidth, screenHeight)
      }
   }

   private fun renderGroundZero(guiGraphics: GuiGraphics, vehicle: VehicleEntity, screenWidth: Int, screenHeight: Int) {
      if (vehicle.computed().getHudType() == "@Land") {
         val var10000: LocalPlayer = Minecraft.getInstance().player
         if (var10000 != null) {
            val key: java.lang.String = ModKeyMappings.VEHICLE_CYCLE_SIGHT_ZERO.getKey().getDisplayName().getString()
            val seat: Int = vehicle.getSeatIndex(var10000 as Entity)
            var var21: java.lang.String
            if (VehicleLaserRangefinder.INSTANCE.enabled(vehicle, seat, vehicle.getSelectedWeapon(seat))) {
               val distance: VehicleGeometricZeroDistanceClient.ActiveFcsView = VehicleGeometricZeroDistanceClient.activeFcsState(var10000 as Player)
               if ((if (distance != null) distance.getStatus() else null) === VehicleGeometricZeroWireStatus.SOLUTION) {
                  val var19: java.lang.Double = distance.getMeasuredRangeBlocks()
                  if (var19 == null) {
                     return
                  }

                  val it: Double = var19.doubleValue()
                  val var20: java.lang.Double = if (!java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it) && it >= 0.0) var19 else null
                  if (var20 == null) {
                     return
                  }

                  var21 = "[$key] Zero ${FormatTool.format1DZ$default(var20, null, 2, null)} m"
               } else {
                  val var22: VehicleGeometricZeroWireStatus = if (distance != null) distance.getStatus() else null
                  switch (var22 == null ? -1 : VehicleHudOverlay.WhenMappings.$EnumSwitchMapping$0[var22.ordinal()]) {
                     case 1:
                        var21 = "[$key] LRF: no return"
                        break
                     case 2:
                        var21 = "[$key] LRF: no ballistic solution"
                        break
                     default:
                        var21 = "[$key] Laser rangefinder"
                  }
               }
            } else {
               val var23: Int = VehicleGeometricZeroDistanceClient.activeDistance(var10000 as Player)
               if (var23 == null) {
                  return
               }

               var21 = "[$key] Zero ${var23}"
            }

            this.drawBounded(
               guiGraphics,
               var21,
               12,
               GroundVehicleStatusHud.auxiliaryY(screenHeight, 1),
               GroundVehicleStatusHud.textWidth(screenWidth),
               vehicle.getHudColor(),
               VehicleHudOverlay.HudTextAlign.LEFT
            )
         }
      }
   }

   private fun renderOpticalZoomInfo(guiGraphics: GuiGraphics, player: Player, vehicle: VehicleEntity, screenWidth: Int, screenHeight: Int) {
      val var10000: VehicleOpticalZoomView = VehicleOpticalZoomController.activeView(player)
      if (var10000 != null) {
         val text: MutableComponent = Component.literal("ZOOM ${FormatTool.format1DZ(var10000.getMagnification(), "×")}")
         if (vehicle.computed().getHudType() == "@Land") {
            val var10002: java.lang.String = text.getString()
            this.drawBounded(
               guiGraphics,
               var10002,
               12,
               GroundVehicleStatusHud.auxiliaryY(screenHeight, 3),
               GroundVehicleStatusHud.textWidth(screenWidth),
               vehicle.getHudColor(),
               VehicleHudOverlay.HudTextAlign.LEFT
            )
         } else {
            val font: Font = Minecraft.getInstance().font
            guiGraphics.drawString(
               font, text as Component, (screenWidth - font.width(text as FormattedText)) / 2, screenHeight - 42, vehicle.getHudColor(), true
            )
         }
      }
   }

   private fun shouldRenderHud(player: Player?): Boolean {
      if (player == null) {
         return false
      } else {
         return !player.isSpectator() && player.getVehicle() is VehicleEntity
      }
   }

   private fun getArmorPlateCompatHeight(player: Player): Int {
      val stack: ItemStack = player.getItemBySlot(EquipmentSlot.CHEST)
      if (stack == ItemStack.EMPTY) {
         return 0
      } else {
         if (stack.getTag() != null) {
            val var10000: CompoundTag = stack.getTag()
            if (var10000.contains("ArmorPlate")) {
               if (!DisplayConfig.ARMOR_PLATE_HUD.get() as java.lang.Boolean) {
                  return 0
               }

               return 9
            }
         }

         return 0
      }
   }

   @JvmStatic
   public fun renderKillIndicator(guiGraphics: GuiGraphics?, w: Float, h: Float) {
      val posX: Float = w / 2.0F - 7.5F + (float)(2 * (Math.random() - 0.5F))
      val posY: Float = h / 2.0F - 7.5F + (float)(2 * (Math.random() - 0.5F))
      val rate: Float = (40 - CrossHairOverlay.killIndicator * 5) / 5.5F
      if (CrossHairOverlay.hitIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HIT_MARKER, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
      }

      if (CrossHairOverlay.vehicleIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HIT_MARKER_VEHICLE, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
      }

      if (CrossHairOverlay.headIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HEADSHOT_MARKER, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
      }

      if (CrossHairOverlay.killIndicator > 0) {
         val posX1: Float = w / 2.0F - 7.5F - 2 + rate
         val posY1: Float = h / 2.0F - 7.5F - 2 + rate
         val posX2: Float = w / 2.0F - 7.5F + 2 - rate
         val posY2: Float = h / 2.0F - 7.5F + 2 - rate
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_1, posX1, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_2, posX2, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_3, posX1, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_4, posX2, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
      }
   }

   @JvmStatic
   public fun renderKillIndicatorDynamic(guiGraphics: GuiGraphics?, posX: Float, posY: Float) {
      val rate: Float = (40 - CrossHairOverlay.killIndicator * 5) / 5.5F
      if (CrossHairOverlay.hitIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HIT_MARKER, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
      }

      if (CrossHairOverlay.vehicleIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HIT_MARKER_VEHICLE, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
      }

      if (CrossHairOverlay.headIndicator > 0) {
         RenderHelper.preciseBlit(guiGraphics, HEADSHOT_MARKER, posX, posY, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
      }

      if (CrossHairOverlay.killIndicator > 0) {
         val posX1: Float = posX - 2 + rate
         val posY1: Float = posY - 2 + rate
         val posX2: Float = posX + 2 - rate
         val posY2: Float = posY + 2 - rate
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_1, posX1, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_2, posX2, posY1, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_3, posX1, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
         RenderHelper.preciseBlit(guiGraphics, KILL_MARKER_4, posX2, posY2, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 16.0F)
      }
   }

   private fun renderPassengerInfo(guiGraphics: GuiGraphics, vehicle: VehicleEntity, w: Int, h: Int) {
      val font: Font = Minecraft.getInstance().font
      val passengers: java.util.List = vehicle.getOrderedPassengers()
      var var7: Int = passengers.size() + -1
      var var8: Int = 0
      if (0 <= var7) {
         do {
            val index: Int = var8++
            val i: Int = var7--
            val passenger: Entity = passengers.get(i) as Entity
            val ground: Boolean = vehicle.computed().getHudType() == "@Land"
            val y: Int = if (ground) GroundHudLayout.Companion.passengerRowY(h, index) else h - 35 - index * 12
            val name: ObjectRef = ObjectRef()
            name.element = "---"
            if (passenger != null) {
               name.element = passenger.getName().getString()
            }

            if (passenger is Player) {
               CuriosApi.getCuriosInventory(passenger as LivingEntity).ifPresent(VehicleHudOverlay::renderPassengerInfo$lambda$6)
            }

            guiGraphics.drawString(
               font, if (ground) font.plainSubstrByWidth(name.element as java.lang.String, 72) else name.element as java.lang.String, 42, y, 6749952, true
            )
            val num: java.lang.String = "[${i + 1}]"
            guiGraphics.drawString(font, num, 25 - font.width(num), y, 6749952, true)
            RenderHelper.preciseBlit(
               guiGraphics, if (index == passengers.size() - 1) DRIVER else PASSENGER, 30.0F, y.toFloat(), 100.0F, 0.0F, 0.0F, 8.0F, 8.0F, 8.0F, 8.0F
            )
         } while (0 <= var7)
      }
   }

   private fun renderWeaponInfo(guiGraphics: GuiGraphics, vehicle: VehicleEntity, w: Int, h: Int) {
      val var10000: LocalPlayer = Minecraft.getInstance().player
      if (var10000 != null) {
         val aircraft: Boolean = AircraftHudRouting.INSTANCE.isAircraft(vehicle)
         val groundScheme: Boolean = vehicle.usesGroundVehicleWeaponScheme()
         if (VehicleWeaponHudRouting.INSTANCE.independentPanel(groundScheme, vehicle.banHand(var10000 as LivingEntity), aircraft)) {
            VehicleSystemsHud.INSTANCE.ground(guiGraphics, vehicle, var10000 as Player, w, h, aircraft && !groundScheme)
         }
      }
   }

   private fun displayAmmoName(data: GunData): String {
      val belt: ProjectileBeltProfile = data.get(GunProp.PROJECTILE_BELT)
      if (belt != null && belt.isValid()) {
         switch (VehicleHudOverlay.WhenMappings.$EnumSwitchMapping$1[belt.getFamily().ordinal()]) {
            case 1:
            case 2:
               return "12.7mm Belt"
            case 3:
            case 4:
               return "7.62mm Belt"
            case 5:
               return this.displayKpvtBeltLabel(belt)
            default:
               val resourceId: java.lang.String = belt.getName()
               val consumer: java.lang.String = if (!StringsKt.isBlank(resourceId)) resourceId else null
               if (consumer != null) {
                  return INSTANCE.sanitizeDisplayText(INSTANCE.stripDisplayCountSuffix(consumer))
               }
         }
      }

      val selectedName: java.lang.String = data.get(GunProp.NAME)
      if (selectedName != null && !StringsKt.isBlank(selectedName) && !(selectedName == data.getDefault().getName()) && !this.isGenericDescriptor(selectedName)
         )
       {
         val var10002: java.lang.String = Component.translatable(selectedName).getString()
         val var13: java.lang.String = this.sanitizeDisplayText(this.stripDisplayCountSuffix(var10002))
         if (!this.isGenericDescriptor(var13)) {
            return var13
         }
      }

      val var14: AmmoConsumer = GunData.selectedAmmoConsumer$default(data, null, 1, null)
      var var10000: java.lang.String
      if (var14.getType() === AmmoConsumer.AmmoConsumeType.INFINITE) {
         var10000 = "Infinity"
      } else if (var14.getType() === AmmoConsumer.AmmoConsumeType.ENERGY) {
         var10000 = "Energy"
      } else if (!var14.stack().isEmpty()) {
         var10000 = var14.stack().getDescriptionId()
         var10000 = var10000.toLowerCase(Locale.ROOT)
         val display: java.lang.String = var14.stack().getHoverName().getString()
         if (!StringsKt.contains$default(var10000, "level_", false, 2, null)
            && !StringsKt.contains$default(var10000, "anti_ground", false, 2, null)
            && !StringsKt.contains$default(var10000, "large_caliber", false, 2, null)
            && !StringsKt.endsWith$default(var10000, "_ammo", false, 2, null)
            && !this.isGenericDescriptor(var10000)
            && !this.isGenericDescriptor(display)) {
            val var9: java.lang.String = this.sanitizeDisplayText(this.stripDisplayCountSuffix(display))
            var10000 = if (!StringsKt.isBlank(var9)) var9 else null
            if (var10000 == null) {
               var10000 = ""
            }
         } else {
            var10000 = ""
         }
      } else {
         var10000 = ""
      }

      return var10000
   }

   private fun displayWeaponName(data: GunData): String {
      var var7: java.lang.String
      label44: {
         var7 = data.getDefault().getName()
         if (var7 != null) {
            var7 = if (!StringsKt.isBlank(var7)) var7 else null
            if (var7 != null) {
               break label44
            }
         }

         var7 = data.get(GunProp.NAME)
      }

      if (var7 != null && !this.isGenericDescriptor(var7)) {
         if (this.isKpvtBelt(data) || !(var7 == "weapon.superbwarfare.7_62mm_coax") && !this.isCoaxBelt(data)) {
            val var10002: java.lang.String = Component.translatable(var7).getString()
            val translated: java.lang.String = this.sanitizeDisplayText(this.stripDisplayCountSuffix(var10002))
            return if (this.isGenericDescriptor(translated)) "unavailable" else translated
         } else {
            return "7.62mm Coax"
         }
      } else {
         return "unavailable"
      }
   }

   private fun loadedAmmoLabel(vehicle: VehicleEntity, data: GunData): String {
      val available: Int = vehicle.getAmmo(data)
      val count: java.lang.String = if (available == Integer.MAX_VALUE) "∞" else java.lang.String.valueOf(RangesKt.coerceAtLeast(available, 0))
      if (data.reloading()) {
         return "$count · RELOADING"
      } else {
         val cost: Int = data.get(GunProp.AMMO_COST_PER_SHOOT).intValue()
         return if (available < cost && data.backupAmmoCount.get() < cost) "$count · AMMO NEEDED" else count
      }
   }

   private fun displayKpvtBeltLabel(belt: ProjectileBeltProfile): String {
      var var10000: java.lang.String
      label38: {
         var var4: java.lang.String = belt.getName()
         val var3: java.lang.String = if (!StringsKt.isBlank(var4)) var4 else null
         if (var3 != null) {
            var4 = INSTANCE.sanitizeDisplayText(INSTANCE.stripDisplayCountSuffix(var3))
            if (var4 != null) {
               val it: java.lang.String = if (!StringsKt.isBlank(var4)) var4 else null
               if (it != null) {
                  var10000 = it
                  break label38
               }
            }
         }

         var10000 = "Belt"
      }

      return if (StringsKt.contains(var10000, "14.5", true)) var10000 else "14.5mm $var10000"
   }

   private fun isKpvtBelt(data: GunData): Boolean {
      val var10000: ProjectileBeltProfile = data.get(GunProp.PROJECTILE_BELT)
      return var10000 != null && var10000.isKpvtTyped()
   }

   private fun isCoaxBelt(data: GunData): Boolean {
      val var10000: ProjectileBeltProfile = data.get(GunProp.PROJECTILE_BELT)
      if (var10000 != null) {
         val var3: ProjectileBeltFamily = var10000.getFamily()
         if (var3 != null) {
            return var3 === ProjectileBeltFamily.RUSSIAN_COAX_762 || var3 === ProjectileBeltFamily.WESTERN_COAX_762
         }
      }

      return false
   }

   private fun sanitizeDisplayText(value: String): String {
      var result: java.lang.String = value
      var marker: Int = StringsKt.indexOf$default(value, '%', 0, false, 6, null)

      while (marker >= 0 && marker + 3 < result.length()) {
         var cursor: Int = marker + 1

         while (cursor < result.length() && Character.isDigit(result.charAt(cursor))) {
            cursor++
         }

         if (cursor > marker + 1 && cursor + 1 < result.length() && result.charAt(cursor) == '$' && Character.isLetter(result.charAt(cursor + 1))) {
            val var10000: java.lang.String = result.substring(0, marker)
            val var10001: java.lang.String = result.substring(cursor + 2)
            result = StringsKt.trim("$var10000$var10001").toString()
            marker = StringsKt.indexOf$default(result, '%', RangesKt.coerceAtMost(marker, result.length()), false, 4, null)
         } else {
            marker = StringsKt.indexOf$default(result, '%', marker + 1, false, 4, null)
         }
      }

      return StringsKt.trim(Regex("\\s+").replace(result, " ")).toString()
   }

   private fun stripDisplayCountSuffix(value: String): String {
      var end: Int = value.length()

      while (end > 0 && CharsKt.isWhitespace(value.charAt(end - 1))) {
         end--
      }

      if (end < 2) {
         return StringsKt.trim(value).toString()
      } else {
         var digitStart: Int = end

         while (digitStart > 0 && Character.isDigit(value.charAt(digitStart - 1))) {
            digitStart--
         }

         if (digitStart == end) {
            return StringsKt.trim(value).toString()
         } else {
            var marker: Int = digitStart
            if (digitStart > 0 && (value.charAt(digitStart - 1) == 's' || value.charAt(digitStart - 1) == 'S')) {
               marker = digitStart - 1
            }

            if (marker > 0 && (value.charAt(marker - 1) == 'x' || value.charAt(marker - 1) == 'X' || value.charAt(marker - 1) == 215)) {
               marker--

               while (marker > 0 && CharsKt.isWhitespace(value.charAt(marker - 1))) {
                  marker--
               }

               val var10000: java.lang.String = value.substring(0, marker)
               return StringsKt.trimEnd(var10000).toString()
            } else {
               return StringsKt.trim(value).toString()
            }
         }
      }
   }

   private fun isGenericDescriptor(value: String?): Boolean {
      if (value != null) {
         var var10000: java.lang.String = value.toLowerCase(Locale.ROOT)
         if (var10000 != null) {
            var10000 = StringsKt.replace$default(var10000, '_', ' ', false, 4, null)
            if (var10000 != null) {
               var10000 = StringsKt.replace$default(var10000, '-', ' ', false, 4, null)
               if (var10000 != null) {
                  return StringsKt.contains$default(var10000, "level 2 ap shell", false, 2, null)
                     || StringsKt.contains$default(var10000, "small caliber armor piercing", false, 2, null)
                     || StringsKt.contains$default(var10000, "large caliber armor piercing", false, 2, null)
                     || StringsKt.contains$default(var10000, "medium anti ground missile", false, 2, null)
                     || StringsKt.contains$default(var10000, "small anti ground missile", false, 2, null)
                     || StringsKt.contains$default(var10000, "large anti ground missile", false, 2, null)
               }
            }
         }
      }

      return false
   }

   private fun displayWeaponLine(data: GunData): String {
      val platform: java.lang.String = this.displayWeaponName(data)
      var var4: java.lang.String = INSTANCE.displayAmmoName(data)
      val var7: java.lang.String = if (!StringsKt.isBlank(var4) && !StringsKt.equals(var4, platform, true)) var4 else null
      if (var7 != null) {
         var4 = "$platform · $var7"
         if (var4 != null) {
            return var4
         }
      }

      return platform
   }

   private fun drawBounded(
      guiGraphics: GuiGraphics,
      text: String,
      anchorX: Int,
      y: Int,
      maxWidth: Int,
      color: Int,
      align: com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay.HudTextAlign
   ) {
      val font: Font = Minecraft.getInstance().font
      val boundedWidth: Int = RangesKt.coerceAtLeast(maxWidth, 1)
      val var10000: java.lang.String = if (font.width(text) <= boundedWidth)
         text
         else
         "${font.plainSubstrByWidth(text, RangesKt.coerceAtLeast(boundedWidth - font.width("…"), 0))}…"
      val var14: Int = font.width(var10000)
      var var16: Int
      switch (VehicleHudOverlay.WhenMappings.$EnumSwitchMapping$2[align.ordinal()]) {
         case 1:
            var16 = 0
            break
         case 2:
            var16 = -var14 / 2
            break
         case 3:
            var16 = -var14
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      val pose: PoseStack = guiGraphics.pose()
      pose.pushPose()
      pose.translate(anchorX.toFloat(), y.toFloat(), 0.0F)
      guiGraphics.drawString(font, var10000, var16, 0, color, true)
      pose.popPose()
   }

   @JvmStatic
   fun `render$lambda$0`(): ShaderInstance {
      return GameRenderer.getPositionTexShader()
   }

   @JvmStatic
   fun `renderPassengerInfo$lambda$5$lambda$3`(`$name`: ObjectRef, s: SlotResult): Unit {
      if (s.stack().hasCustomHoverName()) {
         `$name`.element = s.stack().getHoverName().getString()
      }

      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderPassengerInfo$lambda$5$lambda$4`(`$tmp0`: Function1, p0: Any) {
      `$tmp0`.invoke(p0)
   }

   @JvmStatic
   fun `renderPassengerInfo$lambda$5`(`$name`: ObjectRef, c: ICuriosItemHandler): Unit {
      c.findFirstCurio(ModItems.DOG_TAG.get() as Item).ifPresent(VehicleHudOverlay::renderPassengerInfo$lambda$5$lambda$4)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderPassengerInfo$lambda$6`(`$tmp0`: Function1, p0: Any) {
      `$tmp0`.invoke(p0)
   }

   private enum class HudTextAlign {
      LEFT,
      CENTER,
      RIGHT
      @JvmStatic
      fun getEntries(): EnumEntries<VehicleHudOverlay.HudTextAlign> {
         return $ENTRIES;
      }
   }
}
