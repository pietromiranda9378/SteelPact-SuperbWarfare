package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry
import com.atsuishio.superbwarfare.client.RenderHelper
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.AutoAimableEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.TraceTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.RenderType
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.OwnableEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.minecraft.world.scores.PlayerTeam
import net.minecraft.world.scores.Team
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber([Dist.CLIENT])
public object VehicleTeamOverlay : CommonOverlay("vehicle_team") {
   private final var targetSnapshot: VehicleTargetSnapshot?
   private final val targetRenderers: OrderedProviderRegistry<ResourceLocation, VehicleTargetRenderer> = OrderedProviderRegistry()

   public override fun shouldRender(): Boolean {
      return super.shouldRender() && DisplayConfig.VEHICLE_INFO.get() as java.lang.Boolean
   }

   @JvmStatic
   public fun getTargetSnapshot(): VehicleTargetSnapshot? {
      return targetSnapshot
   }

   @JvmStatic
   public fun registerTargetRenderer(id: ResourceLocation, renderer: VehicleTargetRenderer) {
      targetRenderers.register(id, renderer)
   }

   @JvmStatic
   public fun unregisterTargetRenderer(id: ResourceLocation): Boolean {
      return targetRenderers.unregister(id)
   }

   @SubscribeEvent
   public fun onVehicleTeamOverlayClientTick(event: ClientTickEvent) {
      if (event.phase != Phase.START) {
         val var10000: LocalPlayer = MinecraftUtil.getLocalPlayer()
         if (var10000 == null) {
            this.clearTarget()
         } else {
            val camera: Camera = MinecraftUtil.getMc().gameRenderer.getMainCamera()
            var var15: Vec3 = camera.getPosition()
            var var16: Vec3 = Vec3(camera.getLookVector())
            var var18: VehicleTargetTraceSource = VehicleTargetTraceSource.CAMERA

            var lookingEntity: Double
            try {
               lookingEntity = (VehicleConfig.VEHICLE_INFO_DISPLAY_DISTANCE.get() as java.lang.Number).intValue()
            } catch (var14: Exception) {
               lookingEntity = 196.0
            }

            var var21: Entity = TraceTool.camerafFindLookingEntity(var10000 as Player, var15, var16, lookingEntity)
            val decoy: Entity = var10000.getVehicle()
            val var24: VehicleEntity = decoy as? VehicleEntity
            if ((decoy as? VehicleEntity) != null) {
               if (var24.hasWeapon(var24.getSeatIndex(var10000 as Entity))) {
                  var16 = var24.getShootDirectionForHud(var10000 as Entity, 1.0F)
                  var15 = var24.getShootPosForHud(var10000 as Entity, 1.0F)
                  var18 = VehicleTargetTraceSource.VEHICLE_WEAPON
                  var21 = TraceTool.camerafFindLookingEntity(var10000 as Player, var15, var16, lookingEntity)
               }
            }

            val target: VehicleEntity = var21 as? VehicleEntity
            if ((var21 as? VehicleEntity) != null) {
               if (TraceTool.findLookDecoy(var10000 as Player, var15, var16, lookingEntity) == null) {
                  val var23: Double = var10000.distanceTo(target)
                  targetSnapshot = VehicleTargetSnapshot(target, var23, var15, var16, var18)
               } else {
                  this.clearTarget()
               }
            } else {
               this.clearTarget()
            }
         }
      }
   }

   public override fun RenderContext.render() {
      if (targetSnapshot != null) {
         val snapshot: VehicleTargetSnapshot = targetSnapshot
         if (!this.renderTargetWithProvider(`$this$render`, targetSnapshot)) {
            val lookingEntity: VehicleEntity = snapshot.getTarget()
            val entityRange: Double = snapshot.getRange()
            val stack: ItemStack = `$this$render`.getPlayer().getMainHandItem()
            val usingDrone: Boolean = stack.is(ModItems.MONITOR.get() as Item)
               && stack.getOrCreateTag().getBoolean("Using")
               && stack.getOrCreateTag().getBoolean("Linked")
            val poseStack: PoseStack = `$this$render`.getGuiGraphics().pose()
            if (!usingDrone) {
               val pos: Vec3 = VectorTool.lerpGetEntityBoundingBoxCenter(lookingEntity, `$this$render`.getPartialTick())
                  .add(Vec3(0.0, (double)(lookingEntity.getBbHeight() / 2.toFloat()) + 0.5, 0.0))
               val centerPos: Vec3 = VectorTool.lerpGetEntityBoundingBoxCenter(lookingEntity, `$this$render`.getPartialTick())
               if (VectorToolKt.canSee(pos)) {
                  val point: Vec3 = VectorToolKt.worldToScreen(pos)
                  val x: Float = point.x.toFloat()
                  val y: Float = point.y.toFloat()
                  poseStack.pushPose()
                  poseStack.translate(x, y - 12.toFloat(), 0.0F)
                  val font: Float = (float)(
                     50 / ClientEventHandler.fov * 0.9F * RangesKt.coerceIn(Math.max((512.toDouble() - entityRange) / 512.toDouble(), 0.1), 0.4, 1.0)
                  )
                  poseStack.scale(font, font, font)
                  val owner: Font = `$this$render`.getGui().getMinecraft().font
                  var color: Int = -1
                  if (lookingEntity is DroneEntity) {
                     val var10000: Level = lookingEntity.level()
                     val var10001: Any = lookingEntity.getEntityData().get(DroneEntity.CONTROLLER)
                     val active: Player = EntityFindUtil.findPlayer(var10000, var10001 as java.lang.String)
                     if (active != null) {
                        color = active.getTeamColor()
                        val info: Team = active.getTeam()
                        if (info is PlayerTeam) {
                           val component: java.lang.String = "${(lookingEntity as DroneEntity).getDisplayName().getString()} ${active.getDisplayName()
                              .getString()}${if (active.getTeam() == null) "" else " <${(info as PlayerTeam).getDisplayName().getString()}>"}"
                           `$this$render`.getGuiGraphics()
                              .drawString(owner, Component.literal(component) as Component, -owner.width(component) / 2, -13, color, false)
                        } else {
                           val var38: java.lang.String = "${(lookingEntity as DroneEntity).getDisplayName().getString()} ${active.getDisplayName().getString()}"
                           `$this$render`.getGuiGraphics().drawString(owner, Component.literal(var38) as Component, -owner.width(var38) / 2, -13, color, false)
                        }
                     } else {
                        val var31: java.lang.String = (lookingEntity as DroneEntity).getDisplayName().getString()
                        `$this$render`.getGuiGraphics().drawString(owner, Component.literal(var31) as Component, -owner.width(var31) / 2, -13, -1, false)
                     }
                  } else if (lookingEntity is OwnableEntity) {
                     val var27: LivingEntity = (lookingEntity as OwnableEntity).getOwner()
                     if (var27 is Player) {
                        color = (var27 as Player).getTeamColor()
                        val var32: Team = (var27 as Player).getTeam()
                        if (var32 is PlayerTeam) {
                           val var39: java.lang.String = "${lookingEntity.getDisplayName().getString()} ${(var27 as Player).getDisplayName().getString()}${if ((var27 as Player)
                                    .getTeam()
                                 == null)
                              ""
                              else
                              " <${(var32 as PlayerTeam).getDisplayName().getString()}>"}"
                           `$this$render`.getGuiGraphics().drawString(owner, Component.literal(var39) as Component, -owner.width(var39) / 2, -13, color, false)
                        } else {
                           val var40: java.lang.String = "${lookingEntity.getDisplayName().getString()} ${(var27 as Player).getDisplayName().getString()}"
                           `$this$render`.getGuiGraphics().drawString(owner, Component.literal(var40) as Component, -owner.width(var40) / 2, -13, color, false)
                        }
                     } else {
                        val var33: java.lang.String = lookingEntity.getDisplayName().getString()
                        `$this$render`.getGuiGraphics().drawString(owner, Component.literal(var33) as Component, -owner.width(var33) / 2, -13, -1, false)
                     }
                  } else {
                     val var28: Entity = lookingEntity.getFirstPassenger()
                     if (lookingEntity.getMaxPassengers() > 0 && var28 is Player) {
                        color = (var28 as Player).getTeamColor()
                        val var35: Team = (var28 as Player).getTeam()
                        if (var35 is PlayerTeam) {
                           val var41: java.lang.String = "${lookingEntity.getDisplayName().getString()} ${(var28 as Player).getDisplayName().getString()}${if ((var28 as Player)
                                    .getTeam()
                                 == null)
                              ""
                              else
                              " <${(var35 as PlayerTeam).getDisplayName().getString()}>"}"
                           `$this$render`.getGuiGraphics().drawString(owner, Component.literal(var41) as Component, -owner.width(var41) / 2, -13, color, false)
                        } else {
                           val var42: java.lang.String = "${lookingEntity.getDisplayName().getString()} ${(var28 as Player).getDisplayName().getString()}"
                           `$this$render`.getGuiGraphics().drawString(owner, Component.literal(var42) as Component, -owner.width(var42) / 2, -13, color, false)
                        }
                     } else {
                        val var34: java.lang.String = lookingEntity.getDisplayName().getString()
                        `$this$render`.getGuiGraphics().drawString(owner, Component.literal(var34) as Component, -owner.width(var34) / 2, -13, -1, false)
                     }
                  }

                  val var29: java.lang.String = FormatTool.format1D(entityRange, "M")
                  val var36: Int = -16777216 or color
                  `$this$render`.getGuiGraphics().drawString(owner, Component.literal(var29) as Component, -owner.width(var29) / 2, 7, color, false)
                  RenderHelper.fill(`$this$render`.getGuiGraphics(), RenderType.guiOverlay(), -40.5F, -2.0F, 40.5F, 2.0F, 0.0F, Integer.MIN_VALUE)
                  RenderHelper.fill(`$this$render`.getGuiGraphics(), RenderType.guiOverlay(), -41.5F, -3.0F, -40.5F, 3.0F, 0.0F, var36)
                  RenderHelper.fill(`$this$render`.getGuiGraphics(), RenderType.guiOverlay(), -40.5F, -3.0F, 40.5F, -2.0F, 0.0F, var36)
                  RenderHelper.fill(`$this$render`.getGuiGraphics(), RenderType.guiOverlay(), -40.5F, 2.0F, 40.5F, 3.0F, 0.0F, var36)
                  RenderHelper.fill(`$this$render`.getGuiGraphics(), RenderType.guiOverlay(), 40.5F, -3.0F, 41.5F, 3.0F, 0.0F, var36)
                  val var43: Float = lookingEntity.getHealth()
                  val ownerInfo: Float = lookingEntity.getMaxHealth()
                  RenderHelper.fill(
                     `$this$render`.getGuiGraphics(),
                     RenderType.guiOverlay(),
                     -40.0F,
                     -1.5F,
                     (float)-40 + 80.toFloat() * ((if (lookingEntity.isWreck()) var43 + ownerInfo else var43) / ownerInfo),
                     1.5F,
                     0.0F,
                     var36
                  )
                  poseStack.popPose()
               }

               if (lookingEntity is AutoAimableEntity && VectorToolKt.canSee(centerPos) && `$this$render`.getPlayer().distanceTo(lookingEntity) < 4.0F) {
                  val var21: Vec3 = VectorToolKt.worldToScreen(centerPos)
                  val var22: Float = var21.x.toFloat()
                  val var23: Float = var21.y.toFloat()
                  poseStack.pushPose()
                  poseStack.translate(var22, var23 - 12.toFloat(), 0.0F)
                  val var24: Font = Minecraft.getInstance().font
                  val var25: LivingEntity = (lookingEntity as AutoAimableEntity).getOwner()
                  if (var25 != null) {
                     val var26: Int = var25.getTeamColor()
                     var var46: MutableComponent = Component.translatable(
                        if ((lookingEntity as AutoAimableEntity).getActive())
                           "tips.superbwarfare.auto_aimable_entity.active"
                           else
                           "tips.superbwarfare.auto_aimable_entity.inactive"
                     )
                     `$this$render`.getGuiGraphics()
                        .drawString(var24, var46 as Component, -var24.width((var46 as Component) as FormattedText) / 2, -5, var26, false)
                     var46 = Component.literal("[${var25.getDisplayName().getString()}]")
                     `$this$render`.getGuiGraphics()
                        .drawString(var24, var46 as Component, -var24.width((var46 as Component) as FormattedText) / 2, 5, var26, false)
                  }

                  poseStack.popPose()
               }
            }
         }
      }
   }

   private fun clearTarget() {
      targetSnapshot = null
   }

   private fun RenderContext.renderTargetWithProvider(snapshot: VehicleTargetSnapshot): Boolean {
      for (VehicleTargetRenderer renderer : targetRenderers.snapshot().values()) {
         if (renderer.render(
            snapshot,
            `$this$renderTargetWithProvider`.getGuiGraphics(),
            `$this$renderTargetWithProvider`.getPartialTick(),
            `$this$renderTargetWithProvider`.getScreenWidth(),
            `$this$renderTargetWithProvider`.getScreenHeight()
         )) {
            return true
         }
      }

      return false
   }
}
