package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.client.language.ClientLanguageGetter
import com.atsuishio.superbwarfare.client.weapon.HighRateAmmoHud
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.tools.FormatTool
import com.mojang.blaze3d.vertex.PoseStack
import java.util.function.Function
import java.util.regex.Pattern
import net.minecraft.Util
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.network.chat.ComponentContents
import net.minecraft.network.chat.contents.TranslatableContents
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.common.capabilities.ForgeCapabilities
import net.minecraftforge.energy.IEnergyStorage

@OnlyIn(Dist.CLIENT)
public object AmmoBarOverlay : CommonOverlay("ammo_bar") {
   private final val LINE: ResourceLocation = Mod.Companion.loc("textures/overlay/ammo_bar/fire_mode/line.png")
   private final val MOUSE: ResourceLocation = Mod.Companion.loc("textures/overlay/ammo_bar/fire_mode/mouse.png")
   private final val CHOSEN: ResourceLocation = Mod.Companion.loc("textures/gui/attachment/chosen.png")
   private final val NOT_CHOSEN: ResourceLocation = Mod.Companion.loc("textures/gui/attachment/not_chosen.png")
   private final val AMMO_STACK: ResourceLocation = Mod.Companion.loc("textures/gui/attachment/ammo_stack.png")
   private final val TO_RESOURCE_LOCATION: Function<String, ResourceLocation> = Util.memoize(AmmoBarOverlay::TO_RESOURCE_LOCATION$lambda$0)
   private final val REPLACE_FORMAT_CODE: Pattern

   public override fun shouldRender(): Boolean {
      return super.shouldRender() && DisplayConfig.AMMO_HUD.get() as java.lang.Boolean
   }

   public override fun RenderContext.render() {
      val stack: ItemStack = `$this$render`.getPlayer().getMainHandItem()
      val vehicle: Entity = `$this$render`.getPlayer().getVehicle()
      val item: Item = stack.getItem()
      if (item is GunItem && (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(`$this$render`.getPlayer() as LivingEntity))) {
         var var10000: Int = `$this$render`.getScreenWidth()
         var var10001: Any = DisplayConfig.WEAPON_HUD_X_OFFSET.get()
         val x: Int = var10000 + (var10001 as java.lang.Number).intValue()
         var10000 = `$this$render`.getScreenHeight()
         var10001 = DisplayConfig.WEAPON_HUD_Y_OFFSET.get()
         val y: Int = var10000 + (var10001 as java.lang.Number).intValue()
         val poseStack: PoseStack = `$this$render`.getGuiGraphics().pose()
         val var34: GunData.Companion = GunData.Companion
         val data: GunData = GunData.Companion.from$default(var34, stack, null, 2, null)
         `$this$render`.getGuiGraphics().blit((item as GunItem).getGunIcon(data), x - 135, y - 40, 0.0F, 0.0F, 64, 16, 64, 16)
         val font: Font = Minecraft.getInstance().font
         if (item != ModItems.MINIGUN.get()) {
            val fireMode: java.lang.String = "[${ModKeyMappings.FIRE_MODE.getKey().getDisplayName().getString()}]"
            `$this$render`.getGuiGraphics().drawString(font, fireMode, x.toFloat() - 100.0F - font.width(fireMode).toFloat(), (y - 20).toFloat(), 16777215, false)
         }

         var var22: ResourceLocation = this.getFireMode(data)
         val selectedFireMode: Int = data.selectedFireMode.get()
         val fireModes: java.util.List = data.get(GunProp.AVAILABLE_FIRE_MODES)
         if (DisplayConfig.ADVANCED_AMMO_HUD.get() as java.lang.Boolean && fireModes.size() > 3) {
            `$this$render`.getGuiGraphics().drawCenteredString(font, "${selectedFireMode + 1}/${fireModes.size()}", x - 75, y - 20, 13421772)
         }

         if (item === ModItems.MINIGUN.get()) {
            var22 = MOUSE
            `$this$render`.getGuiGraphics().drawString(font, "${data.get(GunProp.RPM)} RPM", x.toFloat() - 111.0F, (y - 20).toFloat(), 16777215, false)
            `$this$render`.getGuiGraphics().blit(var22, x - 126, y - 22, 0.0F, 0.0F, 12, 12, 12, 12)
         } else {
            `$this$render`.getGuiGraphics().blit(var22, x - 95, y - 21, 0.0F, 0.0F, 8, 8, 8, 8)
            `$this$render`.getGuiGraphics().blit(LINE, x - 95, y - 16, 0.0F, 0.0F, 8, 8, 8, 8)
         }

         val size: Int = data.get(GunProp.AMMO_CONSUMER).size()
         if (DisplayConfig.ADVANCED_AMMO_HUD.get() as java.lang.Boolean
            && (size > 1 || size == 1 && GunData.selectedAmmoConsumer$default(data, null, 1, null).getType() != AmmoConsumer.AmmoConsumeType.PLAYER_AMMO)) {
            val gunAmmoY: AmmoConsumer = GunData.selectedAmmoConsumer$default(data, null, 1, null)
            RenderHelper.preciseBlit(`$this$render`.getGuiGraphics(), AMMO_STACK, (x - 62).toFloat(), y.toFloat() - 20.5F, 0.0F, 0.0F, 24.0F, 8.5F, 24.0F, 24.0F)
            poseStack.pushPose()
            poseStack.translate((x - 57).toFloat(), (y - 21).toFloat(), 0.0F)
            poseStack.scale(0.75F, 0.75F, 1.0F)
            val unifiedReserve: AmmoConsumer.AmmoConsumeType = gunAmmoY.getType()
            val remainingAmmo: Boolean = unifiedReserve === AmmoConsumer.AmmoConsumeType.ITEM || unifiedReserve === AmmoConsumer.AmmoConsumeType.PLAYER_AMMO
            if (unifiedReserve === AmmoConsumer.AmmoConsumeType.ITEM || unifiedReserve === AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
               val var27: ItemStack
               if (unifiedReserve === AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
                  val var35: Ammo = gunAmmoY.getPlayerAmmoType()
                  var var36: ItemStack
                  switch (AmmoBarOverlay.WhenMappings.$EnumSwitchMapping$0[var35.ordinal()]) {
                     case 1:
                        var36 = ItemStack(ModItems.HANDGUN_AMMO.get() as ItemLike)
                        break
                     case 2:
                        var36 = ItemStack(ModItems.RIFLE_AMMO.get() as ItemLike)
                        break
                     case 3:
                        var36 = ItemStack(ModItems.SHOTGUN_AMMO.get() as ItemLike)
                        break
                     case 4:
                        var36 = ItemStack(ModItems.SNIPER_AMMO.get() as ItemLike)
                        break
                     case 5:
                        var36 = ItemStack(ModItems.HEAVY_AMMO.get() as ItemLike)
                        break
                     default:
                        throw NoWhenBranchMatchedException()
                  }

                  var27 = var36
               } else {
                  var27 = gunAmmoY.stack()
               }

               poseStack.translate(1.75F, 0.0F, 0.0F)
               `$this$render`.getGuiGraphics().renderFakeItem(var27, 3, -1)
               poseStack.translate(-1.75F, 0.0F, 0.0F)
               `$this$render`.getGuiGraphics().drawString(font, "${data.countBackupAmmoItem(`$this$render`.getPlayer() as Entity)}", 24, 8, 16777215, true)
            }

            poseStack.popPose()
            if (!remainingAmmo) {
               switch (AmmoBarOverlay.WhenMappings.$EnumSwitchMapping$1[consumerType.ordinal()]) {
                  case 1:
                     RenderHelper.preciseBlit(
                        `$this$render`.getGuiGraphics(), AMMO_STACK, (x - 50).toFloat(), y.toFloat() - 19.5F, 12.0F, 8.5F, 5.0F, 8.0F, 24.0F, 24.0F
                     )
                     break
                  case 2:
                     RenderHelper.preciseBlit(
                        `$this$render`.getGuiGraphics(), AMMO_STACK, (x - 50).toFloat(), y.toFloat() - 19.5F, 12.0F, 16.5F, 5.0F, 8.0F, 24.0F, 24.0F
                     )
                     break
                  default:
                     RenderHelper.preciseBlit(
                        `$this$render`.getGuiGraphics(), AMMO_STACK, x.toFloat() - 51.0F, (y - 20).toFloat(), 0.0F, 8.5F, 7.0F, 8.0F, 24.0F, 24.0F
                     )
               }
            }

            if (size > 1) {
               val var28: Float = 47.0F
               val posX: Float = if (size % 2 == 0) x - size / 2 * 6 + 1 else x - size / 2 * 6 - 2
               val posY: Float = y - 8

               for (int i = 0; i < size; i++) {
                  RenderHelper.preciseBlit(
                     `$this$render`.getGuiGraphics(),
                     if (i == data.selectedAmmoType.get()) CHOSEN else NOT_CHOSEN,
                     posX - var28 + (6 * i).toFloat(),
                     posY,
                     0.0F,
                     0.0F,
                     4.0F,
                     4.0F,
                     4.0F,
                     4.0F
                  )
               }
            }
         }

         poseStack.pushPose()
         poseStack.scale(1.5F, 1.5F, 1.0F)
         val var24: Int = if (data.useBackpackAmmo()) y - 38 else y + 5 - 48
         val var25: Boolean = data.useBackpackAmmo()
            && !data.meleeOnly()
            && GunData.selectedAmmoConsumer$default(data, null, 1, null).getType() != AmmoConsumer.AmmoConsumeType.ENERGY
            && HighRateAmmoHud.INSTANCE.handRate(data) > 1800L
            && !data.hasInfiniteBackupAmmo(`$this$render`.getPlayer() as Entity)
         val var26: java.lang.String = this.getGunAmmoString(data, `$this$render`.getPlayer() as Player, var25)
         `$this$render`.getGuiGraphics().drawString(font, var26, x.toFloat() / 1.5F - 42.666668F, var24.toFloat() / 1.5F, 16777215, true)
         poseStack.popPose()
         if (data.virtualAmmo.get() > 0 && !data.meleeOnly() && !var25) {
            `$this$render`.getGuiGraphics()
               .drawString(font, "+${data.virtualAmmo.get()}", (x - 62).toFloat() + font.width(var26).toFloat() * 1.5F, (y - 46).toFloat(), 5636095, true)
         }

         `$this$render`.getGuiGraphics().drawString(font, this.getBackupAmmoString(data, `$this$render`.getPlayer() as Player), x - 64, y - 30, 13421772, true)
         poseStack.pushPose()
         poseStack.scale(0.9F, 0.9F, 1.0F)
         val var29: java.lang.String = this.getGunDisplayName(stack)
         `$this$render`.getGuiGraphics()
            .drawString(font, var29, x.toFloat() / 0.9F - (100.toFloat() + font.width(var29).toFloat() / 2.0F) / 0.9F, y.toFloat() / 0.9F - 66.66667F, 16777215, true)
         val var37: java.lang.String = REPLACE_FORMAT_CODE.matcher(this.getAmmoDisplayName(data)).replaceAll("")
         `$this$render`.getGuiGraphics()
            .drawString(font, var37, x.toFloat() / 0.9F - (100.toFloat() + font.width(var37).toFloat() / 2.0F) / 0.9F, y.toFloat() / 0.9F - 56.666668F, 13149817, true)
         poseStack.popPose()
      }
   }

   private fun getFireMode(data: GunData): ResourceLocation {
      val var10000: Any = TO_RESOURCE_LOCATION.apply(this.toUnderScores(GunData.selectedFireModeInfo$default(data, null, 1, null).name))
      return var10000 as ResourceLocation
   }

   private fun toUnderScores(str: String): String {
      val builder: StringBuilder = StringBuilder()
      var i: Int = 0

      for (int var4 = str.length(); i < var4; i++) {
         val c: Char = str.charAt(i)
         if (Character.isUpperCase(c)) {
            if (i != 0) {
               builder.append('_')
            }

            builder.append(Character.toLowerCase(c))
         } else {
            builder.append(c)
         }
      }

      val var10000: java.lang.String = builder.toString()
      return var10000
   }

   private fun getGunAmmoString(data: GunData, player: Player?, unifiedReserve: Boolean): String {
      label19:
      if (GunData.selectedAmmoConsumer$default(data, null, 1, null).getType() === AmmoConsumer.AmmoConsumeType.ENERGY) {
         return "${FormatTool.format1DZZ$default(
            data.stack.getCapability(ForgeCapabilities.ENERGY).map(AmmoBarOverlay::getGunAmmoString$lambda$1).orElse(0.0) * 100.toDouble(), null, 2, null
         )}%"
      } else {
         return if (!data.meleeOnly() && (!data.useBackpackAmmo() || !data.hasInfiniteBackupAmmo(player as Entity)))
            java.lang.String.valueOf(
               HighRateAmmoHud.INSTANCE
                  .hand(
                     data,
                     if (!data.useBackpackAmmo())
                        data.ammo.get()
                        else
                        (if (unifiedReserve) data.countBackupAmmo(player as Entity) else data.countBackupAmmo(player as Entity) - data.virtualAmmo.get())
                  )
            )
            else
            "∞"
      }
   }

   private fun getBackupAmmoString(data: GunData, player: Player?): String {
      if (!data.meleeOnly()
         && !data.useBackpackAmmo()
         && GunData.selectedAmmoConsumer$default(data, null, 1, null).getType() != AmmoConsumer.AmmoConsumeType.ENERGY) {
         return if (data.hasInfiniteBackupAmmo(player as Entity)) "∞" else "${data.countBackupAmmo(player as Entity) - data.virtualAmmo.get()}"
      } else {
         return ""
      }
   }

   private fun getGunDisplayName(stack: ItemStack): String {
      val var10000: java.lang.String
      if (!stack.isEmpty()) {
         val var2: java.lang.String = ClientLanguageGetter.getEN_US().getOrDefault(stack.getDescriptionId())
         var10000 = var2
      } else {
         var10000 = ""
      }

      return var10000
   }

   private fun getAmmoDisplayName(data: GunData): String {
      val consumer: AmmoConsumer = GunData.selectedAmmoConsumer$default(data, null, 1, null)
      if (consumer.getType() != AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
         if (consumer.getType() === AmmoConsumer.AmmoConsumeType.INFINITE) {
            return "Infinity"
         } else if (data.meleeOnly()) {
            return "Melee"
         } else if (consumer.getType() === AmmoConsumer.AmmoConsumeType.ENERGY) {
            return "Energy"
         } else if (!consumer.stack().isEmpty()) {
            val contents: ComponentContents = consumer.stack().getHoverName().getContents()
            if (contents is TranslatableContents) {
               val var7: java.lang.String = ClientLanguageGetter.getEN_US().getOrDefault((contents as TranslatableContents).getKey())
               return var7
            } else {
               val var6: java.lang.String = ClientLanguageGetter.getEN_US().getOrDefault(consumer.stack().getDescriptionId())
               return var6
            }
         } else {
            return ""
         }
      } else {
         val var10000: Ammo = consumer.getPlayerAmmoType()
         return if (var10000 != null && var10000.displayName != null) var10000.displayName else "Error"
      }
   }

   @JvmStatic
   fun `TO_RESOURCE_LOCATION$lambda$0`(str: java.lang.String): ResourceLocation {
      return Mod.Companion.loc("textures/overlay/ammo_bar/fire_mode/$str.png")
   }

   @JvmStatic
   fun `getGunAmmoString$lambda$1`(storage: IEnergyStorage): java.lang.Double {
      return Mth.clamp(storage.getEnergyStored().toDouble() / Math.max.toDouble()(1, storage.getMaxEnergyStored()), 0.0, 1.0)
   }

   @JvmStatic
   fun {
      val var10000: Pattern = Pattern.compile("§.")
      REPLACE_FORMAT_CODE = var10000
   }
}
