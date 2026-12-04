package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.effect.MissilePresentation
import com.atsuishio.superbwarfare.api.projectile.ClientFlownImpact
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile
import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals
import com.atsuishio.superbwarfare.client.decorator.ContainerItemDecorator
import com.atsuishio.superbwarfare.client.decorator.LuckyContainerItemDecorator
import com.atsuishio.superbwarfare.client.model.curio.ParachuteModel
import com.atsuishio.superbwarfare.client.model.curio.ThermalImagingGogglesModel
import com.atsuishio.superbwarfare.client.overlay.AmmoBarOverlay
import com.atsuishio.superbwarfare.client.overlay.AmmoCountOverlay
import com.atsuishio.superbwarfare.client.overlay.AoaLimitOverlay
import com.atsuishio.superbwarfare.client.overlay.ArmorPlateOverlay
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay
import com.atsuishio.superbwarfare.client.overlay.DroneHudOverlay
import com.atsuishio.superbwarfare.client.overlay.HandsomeFrameOverlay
import com.atsuishio.superbwarfare.client.overlay.HeatBarOverlay
import com.atsuishio.superbwarfare.client.overlay.IFFOverlay
import com.atsuishio.superbwarfare.client.overlay.IglaHudOverlay
import com.atsuishio.superbwarfare.client.overlay.IncomingMissileOverlay
import com.atsuishio.superbwarfare.client.overlay.ItemRendererFixOverlay
import com.atsuishio.superbwarfare.client.overlay.JavelinHudOverlay
import com.atsuishio.superbwarfare.client.overlay.KillMessageOverlay
import com.atsuishio.superbwarfare.client.overlay.MortarInfoOverlay
import com.atsuishio.superbwarfare.client.overlay.RedTriangleOverlay
import com.atsuishio.superbwarfare.client.overlay.SodayoRocketInfoOverlay
import com.atsuishio.superbwarfare.client.overlay.SpyglassRangeOverlay
import com.atsuishio.superbwarfare.client.overlay.StaminaOverlay
import com.atsuishio.superbwarfare.client.overlay.TowOverlay
import com.atsuishio.superbwarfare.client.overlay.Type63InfoOverlay
import com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay
import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay
import com.atsuishio.superbwarfare.client.overlay.VehicleTeamOverlay
import com.atsuishio.superbwarfare.client.renderer.block.BlueprintResearchTableBlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.block.ChargingStationBlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.block.ContainerBlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.block.FuMO25BlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.block.LuckyContainerBlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.block.SmallContainerBlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.block.VehicleAssemblingTableBlockEntityRenderer
import com.atsuishio.superbwarfare.client.renderer.curio.ParachuteRenderer
import com.atsuishio.superbwarfare.client.renderer.curio.ThermalImagingGogglesRenderer
import com.atsuishio.superbwarfare.client.tooltip.ClientBocekImageTooltip
import com.atsuishio.superbwarfare.client.tooltip.ClientCellImageTooltip
import com.atsuishio.superbwarfare.client.tooltip.ClientChargingStationImageTooltip
import com.atsuishio.superbwarfare.client.tooltip.ClientDogTagImageTooltip
import com.atsuishio.superbwarfare.client.tooltip.ClientGunImageTooltip
import com.atsuishio.superbwarfare.client.tooltip.ClientSentinelImageTooltip
import com.atsuishio.superbwarfare.client.tooltip.component.BocekImageComponent
import com.atsuishio.superbwarfare.client.tooltip.component.CellImageComponent
import com.atsuishio.superbwarfare.client.tooltip.component.ChargingStationImageComponent
import com.atsuishio.superbwarfare.client.tooltip.component.DogTagImageComponent
import com.atsuishio.superbwarfare.client.tooltip.component.GunImageComponent
import com.atsuishio.superbwarfare.client.tooltip.component.SentinelImageComponent
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModBlockEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.mojang.blaze3d.vertex.PoseStack
import java.util.LinkedHashMap
import java.util.UUID
import java.util.Map.Entry
import kotlin.jvm.functions.Function1
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent
import net.minecraftforge.client.event.RegisterItemDecorationsEvent
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
import net/minecraftforge/fml/common/Mod.EventBusSubscriber.Bus
import org.joml.Matrix4d
import org.joml.Vector3d
import top.theillusivec4.curios.api.client.CuriosRendererRegistry
import top.theillusivec4.curios.api.client.ICurioRenderer

@EventBusSubscriber(value = [Dist.CLIENT], bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
public object ClientRenderHandler {
   private const val MAX_BULLET_RENDER_ORIGINS: Int = 2048
   private const val AIRCRAFT_DROP_BLEND_TICKS: Double = 14.0

   private final val bulletRenderOrigins: <unrepresentable> = LinkedHashMap<UUID, ClientRenderHandler.BulletRenderOrigin>() {
      {
         super(64, 0.75F, true)
      }

      @Override
      protected boolean removeEldestEntry(Entry<UUID, ClientRenderHandler.BulletRenderOrigin> eldest) {
         return this.size() > 2048
      }
   }

   private final val aircraftDropOrigins: <unrepresentable> = LinkedHashMap<UUID, ClientRenderHandler.AircraftDropOrigin>() {
      {
         super(32, 0.75F, true)
      }

      @Override
      protected boolean removeEldestEntry(Entry<UUID, ClientRenderHandler.AircraftDropOrigin> eldest) {
         return this.size() > 512
      }
   }

   private final val drawnWithoutOrigin: <unrepresentable> = LinkedHashMap<UUID, java.lang.Boolean>() {
      {
         super(64, 0.75F, true)
      }

      @Override
      protected boolean removeEldestEntry(Entry<UUID, java.lang.Boolean> eldest) {
         return this.size() > 2048
      }
   }

   private final var lastMissingPresentationWarnNs: Long = java.lang.Long.MIN_VALUE

   @JvmStatic
   public fun registerAircraftDropOrigin(projectileId: UUID, aircraftEntityId: Int, localAttachment: Vec3) {
      if (INSTANCE.isFinite(localAttachment) && drawnWithoutOrigin.remove((Object)projectileId) == null) {
         aircraftDropOrigins.put(projectileId, ClientRenderHandler.AircraftDropOrigin(aircraftEntityId, localAttachment))
      }
   }

   @JvmStatic
   public fun registerBulletRenderOrigin(projectileId: UUID, position: Vec3) {
      registerBulletRenderOrigin(projectileId, position, null)
   }

   @JvmStatic
   public fun registerBulletRenderOrigin(
      projectileId: UUID,
      position: Vec3,
      resolver: com.atsuishio.superbwarfare.client.ClientRenderHandler.BulletRenderOriginResolver?
   ) {
      if (INSTANCE.isFinite(position)) {
         if (drawnWithoutOrigin.remove((Object)projectileId) != null) {
            ProjectileDrawReport.INSTANCE.originAfterFirstDraw()
         } else {
            bulletRenderOrigins.put(projectileId, ClientRenderHandler.BulletRenderOrigin(position, resolver))
         }
      }
   }

   @JvmStatic
   public fun markBulletRenderVisible(projectile: Projectile, partialTick: Float) {
      val var10000: ClientRenderHandler.BulletRenderOrigin = bulletRenderOrigins.get(projectile.getUUID()) as ClientRenderHandler.BulletRenderOrigin
      if (var10000 != null) {
         if (var10000.getFirstVisibleAge() == null) {
            val age: Double = INSTANCE.flightAge(projectile, partialTick)
            var10000.setFirstVisibleAge(age)
            ProjectileDrawReport.INSTANCE.firstShown(age)
         }
      }
   }

   @JvmStatic
   public fun projectileRenderSample(entity: Entity, partialTick: Float): FlightRoundClientSample {
      val var10000: UUID = entity.getUUID()
      return FlightRoundVisuals.clientSample(var10000, partialTick)
   }

   @JvmStatic
   public fun hideProjectileModel(sample: FlightRoundClientSample): Boolean {
      return ProjectileModelPresentation.INSTANCE.hidden(sample)
   }

   @JvmStatic
   public fun transformProjectileModel(stack: PoseStack, entity: Entity, partialTick: Float, sample: FlightRoundClientSample) {
      val position: Vec3 = entity.getPosition(partialTick)
      val var10000: ProjectileModelPresentation = ProjectileModelPresentation.INSTANCE
      if (var10000.apply(stack, position, sample)) {
         if (sample.getStatus() === FlightRoundSampleStatus.ACTIVE) {
            ProjectileDrawReport.INSTANCE.drawn(entity, sample.getPosition(), true)
         }
      } else {
         if (entity is Projectile) {
            if (!bulletRenderOrigins.containsKey((entity as Projectile).getUUID()) && !aircraftDropOrigins.containsKey((entity as Projectile).getUUID())) {
               drawnWithoutOrigin.put((entity as Projectile).getUUID(), true)
            }

            val offset: Vec3 = INSTANCE.legacyVirtualRenderOffset(entity as Projectile, partialTick)
            stack.translate(offset.x, offset.y, offset.z)
            val var6: ProjectileDrawReport = ProjectileDrawReport.INSTANCE
            val var10002: Vec3 = position.add(offset)
            var6.drawn(entity, var10002, false)
         }
      }
   }

   @JvmStatic
   public fun transformVirtualRenderPosition(stack: PoseStack, projectile: Projectile, partialTick: Float) {
      transformProjectileModel(stack, projectile as Entity, partialTick, projectileRenderSample(projectile as Entity, partialTick))
   }

   @JvmStatic
   public fun virtualRenderOffset(projectile: Projectile, partialTick: Float): Vec3 {
      val sample: FlightRoundClientSample = projectileRenderSample(projectile as Entity, partialTick)
      var var10000: Vec3
      switch (ClientRenderHandler.WhenMappings.$EnumSwitchMapping$0[sample.getStatus().ordinal()]) {
         case 1:
            var10000 = sample.getPosition().subtract(projectile.getPosition(partialTick))
            break
         case 2:
            var10000 = INSTANCE.legacyVirtualRenderOffset(projectile, partialTick)
            break
         default:
            var10000 = Vec3.ZERO
      }

      return var10000
   }

   private fun legacyVirtualRenderOffset(projectile: Projectile, partialTick: Float): Vec3 {
      if (projectile !is SmallRocketEntity && projectile !is MediumRocketEntity) {
         val projectileId: UUID = projectile.getUUID()
         val entry: ClientRenderHandler.AircraftDropOrigin = aircraftDropOrigins.get((Object)projectileId) as ClientRenderHandler.AircraftDropOrigin
         if (entry != null) {
            if (projectile is ClientFlownImpact && (projectile as ClientFlownImpact).clientFinalImpactKnown()) {
               aircraftDropOrigins.remove((Object)projectileId)
               val var44: Vec3 = Vec3.ZERO
               return var44
            } else {
               val rawAge: Double = INSTANCE.flightAge(projectile, partialTick)
               val var37: java.lang.Double = entry.getFirstAge()
               val var38: Double
               if (var37 != null) {
                  var38 = var37
               } else {
                  val it: ClientRenderHandler = INSTANCE
                  if (rawAge > 3.0) {
                     aircraftDropOrigins.remove((Object)projectileId)
                     val var43: Vec3 = Vec3.ZERO
                     return var43
                  }

                  run label56@{
                     val world: Entity = projectile.level().getEntity(entry.getAircraftEntityId())
                     val aircraft: VehicleEntity = world as? VehicleEntity
                     if ((world as? VehicleEntity) != null) {
                        val var14: Matrix4d = aircraft.getVehicleTransform(partialTick)
                        if (var14 != null) {
                           val var15: Vector3d = var14.transformPosition(
                              Vector3d(entry.getLocalAttachment().x, entry.getLocalAttachment().y, entry.getLocalAttachment().z)
                           )
                           if (var15 != null) {
                              val var18: Vec3 = Vec3(var15.x, var15.y, var15.z)
                              var39 = if (it.isFinite(var18)) var18 else null
                              return@label56
                           }
                        }
                     }

                     var39 = null
                  }

                  if (var39 == null) {
                     aircraftDropOrigins.remove((Object)projectileId)
                     val var42: Vec3 = Vec3.ZERO
                     return var42
                  }

                  entry.setInitialLagOffset(var39.subtract(projectile.getPosition(partialTick)))
                  entry.setFirstAge(rawAge)
                  var38 = rawAge
               }

               val elapsed: Double = RangesKt.coerceAtLeast(rawAge - var38, 0.0)
               if (elapsed >= 14.0) {
                  aircraftDropOrigins.remove((Object)projectileId)
                  val var41: Vec3 = Vec3.ZERO
                  return var41
               } else {
                  val u: Double = RangesKt.coerceIn(elapsed / 14.0, 0.0, 1.0)
                  val var40: Vec3 = entry.getInitialLagOffset().scale(1.0 - u * u * (3.0 - 2.0 * u))
                  return var40
               }
            }
         } else {
            val var32: ClientRenderHandler.BulletRenderOrigin = bulletRenderOrigins.get((Object)projectileId) as ClientRenderHandler.BulletRenderOrigin
            if (var32 == null) {
               val var36: Vec3 = Vec3.ZERO
               return var36
            } else {
               val age: Double = this.flightAge(projectile, partialTick)
               if (age >= 5.0) {
                  bulletRenderOrigins.remove((Object)projectileId)
                  val var35: Vec3 = Vec3.ZERO
                  return var35
               } else {
                  var var33: Vec3 = var32.getResolvedOrigin()
                  if (var33 == null) {
                     val var9: Vec3 = var32.resolve(partialTick)
                     var32.setResolvedOrigin(var9)
                     var33 = var9
                  }

                  val var34: BulletOriginEase = BulletOriginEase.INSTANCE
                  val var10002: Vec3 = projectile.getPosition(partialTick)
                  return var34.offset(var33, var10002, age)
               }
            }
         }
      } else {
         val var10000: Vec3 = Vec3.ZERO
         return var10000
      }
   }

   private fun flightAge(projectile: Projectile, partialTick: Float): Double {
      if (projectile is SmoothedBallisticProjectile && (projectile as SmoothedBallisticProjectile).smoothsBallisticFlight()) {
         val presented: Double = (projectile as SmoothedBallisticProjectile).clientPresentedSteps(partialTick)
         if (!java.lang.Double.isNaN(presented)) {
            return presented + 1.0
         } else {
            val now: Long = System.nanoTime()
            if (lastMissingPresentationWarnNs == java.lang.Long.MIN_VALUE || now - lastMissingPresentationWarnNs > 10000000000L) {
               lastMissingPresentationWarnNs = now
               Mod.LOGGER
                  .warn(
                     "[SBW PROJECTILE] Client-flown round {} drawn before presentation initialized; falling back to tick age",
                     (projectile as Entity).getStringUUID()
                  )
            }

            return projectile.tickCount.toDouble() + partialTick
         }
      } else {
         return projectile.tickCount.toDouble() + partialTick
      }
   }

   @JvmStatic
   public fun missileNozzlePosition(entity: Entity, partial: Float): Vec3 {
      val sample: FlightRoundClientSample = projectileRenderSample(entity, partial)
      if (sample.getStatus() === FlightRoundSampleStatus.ACTIVE) {
         val nozzle: MissilePresentation.NozzleOffset = MissilePresentation.nozzleOffset(entity)
         return ProjectileExhaustPresentation.anchor(sample, nozzle.getCenterHeight(), Vec3(0.0, 0.0, -nozzle.getRear()))
      } else {
         val it: Vec3 = MissilePresentation.nozzlePosition(entity, partial)
         val var10000: Vec3 = if (sample.getStatus() === FlightRoundSampleStatus.UNOWNED && entity is Projectile)
            it.add(INSTANCE.legacyVirtualRenderOffset(entity as Projectile, partial))
            else
            it
         return var10000
      }
   }

   private fun Vec3.isFinite(): Boolean {
      var var2: Double = `$this$isFinite`.x
      if (!java.lang.Double.isInfinite(`$this$isFinite`.x) && !java.lang.Double.isNaN(var2)) {
         var2 = `$this$isFinite`.y
         if (!java.lang.Double.isInfinite(`$this$isFinite`.y) && !java.lang.Double.isNaN(var2)) {
            var2 = `$this$isFinite`.z
            if (!java.lang.Double.isInfinite(`$this$isFinite`.z) && !java.lang.Double.isNaN(var2)) {
               return true
            }
         }
      }

      return false
   }

   @SubscribeEvent
   public fun registerTooltip(event: RegisterClientTooltipComponentFactoriesEvent) {
      event.register(GunImageComponent::class.java, ClientRenderHandler::registerTooltip$lambda$7)
      event.register(BocekImageComponent::class.java, ClientRenderHandler::registerTooltip$lambda$9)
      event.register(CellImageComponent::class.java, ClientRenderHandler::registerTooltip$lambda$11)
      event.register(SentinelImageComponent::class.java, ClientRenderHandler::registerTooltip$lambda$13)
      event.register(ChargingStationImageComponent::class.java, ClientRenderHandler::registerTooltip$lambda$15)
      event.register(DogTagImageComponent::class.java, ClientRenderHandler::registerTooltip$lambda$17)
   }

   @SubscribeEvent
   public fun registerRenderers(event: RegisterRenderers) {
      event.registerBlockEntityRenderer(ModBlockEntities.CONTAINER.get() as BlockEntityType, ClientRenderHandler::registerRenderers$lambda$18)
      event.registerBlockEntityRenderer(ModBlockEntities.FUMO_25.get() as BlockEntityType, ClientRenderHandler::registerRenderers$lambda$19)
      event.registerBlockEntityRenderer(ModBlockEntities.CHARGING_STATION.get() as BlockEntityType, ClientRenderHandler::registerRenderers$lambda$20)
      event.registerBlockEntityRenderer(ModBlockEntities.SMALL_CONTAINER.get() as BlockEntityType, ClientRenderHandler::registerRenderers$lambda$21)
      event.registerBlockEntityRenderer(ModBlockEntities.LUCKY_CONTAINER.get() as BlockEntityType, ClientRenderHandler::registerRenderers$lambda$22)
      event.registerBlockEntityRenderer(ModBlockEntities.VEHICLE_ASSEMBLING_TABLE.get() as BlockEntityType, ClientRenderHandler::registerRenderers$lambda$23)
      event.registerBlockEntityRenderer(ModBlockEntities.BLUEPRINT_RESEARCH_TABLE.get() as BlockEntityType, ClientRenderHandler::registerRenderers$lambda$24)
   }

   @SubscribeEvent
   public fun registerGuiOverlays(event: RegisterGuiOverlaysEvent) {
      event.registerBelowAll(KillMessageOverlay.INSTANCE.getID(), KillMessageOverlay.INSTANCE)
      event.registerBelow(Mod.Companion.loc(KillMessageOverlay.INSTANCE.getID()), ArmorPlateOverlay.INSTANCE.getID(), ArmorPlateOverlay.INSTANCE)
      event.registerBelow(Mod.Companion.loc(ArmorPlateOverlay.INSTANCE.getID()), AmmoBarOverlay.INSTANCE.getID(), AmmoBarOverlay.INSTANCE)
      event.registerBelow(Mod.Companion.loc(AmmoBarOverlay.INSTANCE.getID()), IFFOverlay.INSTANCE.getID(), IFFOverlay.INSTANCE)
      event.registerBelow(Mod.Companion.loc(IFFOverlay.INSTANCE.getID()), VehicleTeamOverlay.INSTANCE.getID(), VehicleTeamOverlay.INSTANCE)
      event.registerBelow(Mod.Companion.loc(VehicleTeamOverlay.INSTANCE.getID()), JavelinHudOverlay.INSTANCE.getID(), JavelinHudOverlay.INSTANCE)
      event.registerBelow(Mod.Companion.loc(JavelinHudOverlay.INSTANCE.getID()), IglaHudOverlay.INSTANCE.getID(), IglaHudOverlay.INSTANCE)
      event.registerBelow(Mod.Companion.loc(IglaHudOverlay.INSTANCE.getID()), VehicleHudOverlay.INSTANCE.getID(), VehicleHudOverlay.INSTANCE)
      event.registerBelow(
         Mod.Companion.loc(VehicleHudOverlay.INSTANCE.getID()), VehicleMainWeaponHudOverlay.INSTANCE.getID(), VehicleMainWeaponHudOverlay.INSTANCE
      )
      event.registerBelow(
         Mod.Companion.loc(VehicleMainWeaponHudOverlay.INSTANCE.getID()), VehicleCrosshairOverlay.INSTANCE.getID(), VehicleCrosshairOverlay.INSTANCE
      )
      event.registerBelowAll(StaminaOverlay.INSTANCE.getID(), StaminaOverlay.INSTANCE)
      event.registerBelowAll(AmmoCountOverlay.INSTANCE.getID(), AmmoCountOverlay.INSTANCE)
      event.registerBelowAll(ItemRendererFixOverlay.INSTANCE.getID(), ItemRendererFixOverlay.INSTANCE)
      event.registerBelowAll(CrossHairOverlay.INSTANCE.getID(), CrossHairOverlay.INSTANCE)
      event.registerBelowAll(HeatBarOverlay.INSTANCE.getID(), HeatBarOverlay.INSTANCE)
      event.registerBelowAll(DroneHudOverlay.INSTANCE.getID(), DroneHudOverlay.INSTANCE)
      event.registerBelowAll(RedTriangleOverlay.INSTANCE.getID(), RedTriangleOverlay.INSTANCE)
      event.registerBelowAll(HandsomeFrameOverlay.INSTANCE.getID(), HandsomeFrameOverlay.INSTANCE)
      event.registerBelowAll(SpyglassRangeOverlay.INSTANCE.getID(), SpyglassRangeOverlay.INSTANCE)
      event.registerBelowAll(TowOverlay.INSTANCE.getID(), TowOverlay.INSTANCE)
      event.registerBelowAll(MortarInfoOverlay.INSTANCE.getID(), MortarInfoOverlay.INSTANCE)
      event.registerBelowAll(Type63InfoOverlay.INSTANCE.getID(), Type63InfoOverlay.INSTANCE)
      event.registerBelowAll(SodayoRocketInfoOverlay.INSTANCE.getID(), SodayoRocketInfoOverlay.INSTANCE)
      event.registerAboveAll(IncomingMissileOverlay.INSTANCE.getID(), IncomingMissileOverlay.INSTANCE)
      event.registerAboveAll(AoaLimitOverlay.INSTANCE.getID(), AoaLimitOverlay.INSTANCE)
   }

   @SubscribeEvent
   public fun registerItemDecorations(event: RegisterItemDecorationsEvent) {
      event.register(ModItems.CONTAINER.get() as ItemLike, ContainerItemDecorator())
      event.register(ModItems.LUCKY_CONTAINER.get() as ItemLike, LuckyContainerItemDecorator())
   }

   @SubscribeEvent
   public fun onClientSetup(event: FMLClientSetupEvent?) {
      CuriosRendererRegistry.register(ModItems.PARACHUTE.get() as Item, ClientRenderHandler::onClientSetup$lambda$25)
      CuriosRendererRegistry.register(ModItems.THERMAL_IMAGING_GOGGLES.get() as Item, ClientRenderHandler::onClientSetup$lambda$26)
   }

   @SubscribeEvent
   public fun registerLayer(event: RegisterLayerDefinitions) {
      event.registerLayerDefinition(ParachuteModel.Companion.getLAYER_LOCATION(), ClientRenderHandler::registerLayer$lambda$27)
      event.registerLayerDefinition(ThermalImagingGogglesModel.Companion.getLAYER_LOCATION(), ClientRenderHandler::registerLayer$lambda$28)
   }

   @JvmStatic
   fun `registerTooltip$lambda$6`(it: GunImageComponent): ClientTooltipComponent {
      return ClientGunImageTooltip(it)
   }

   @JvmStatic
   fun `registerTooltip$lambda$7`(`$tmp0`: Function1, p0: Any): ClientTooltipComponent {
      return `$tmp0`.invoke(p0) as ClientTooltipComponent
   }

   @JvmStatic
   fun `registerTooltip$lambda$8`(it: BocekImageComponent): ClientTooltipComponent {
      return ClientBocekImageTooltip(it)
   }

   @JvmStatic
   fun `registerTooltip$lambda$9`(`$tmp0`: Function1, p0: Any): ClientTooltipComponent {
      return `$tmp0`.invoke(p0) as ClientTooltipComponent
   }

   @JvmStatic
   fun `registerTooltip$lambda$10`(it: CellImageComponent): ClientTooltipComponent {
      return ClientCellImageTooltip(it)
   }

   @JvmStatic
   fun `registerTooltip$lambda$11`(`$tmp0`: Function1, p0: Any): ClientTooltipComponent {
      return `$tmp0`.invoke(p0) as ClientTooltipComponent
   }

   @JvmStatic
   fun `registerTooltip$lambda$12`(it: SentinelImageComponent): ClientTooltipComponent {
      return ClientSentinelImageTooltip(it)
   }

   @JvmStatic
   fun `registerTooltip$lambda$13`(`$tmp0`: Function1, p0: Any): ClientTooltipComponent {
      return `$tmp0`.invoke(p0) as ClientTooltipComponent
   }

   @JvmStatic
   fun `registerTooltip$lambda$14`(it: ChargingStationImageComponent): ClientTooltipComponent {
      return ClientChargingStationImageTooltip(it)
   }

   @JvmStatic
   fun `registerTooltip$lambda$15`(`$tmp0`: Function1, p0: Any): ClientTooltipComponent {
      return `$tmp0`.invoke(p0) as ClientTooltipComponent
   }

   @JvmStatic
   fun `registerTooltip$lambda$16`(it: DogTagImageComponent): ClientTooltipComponent {
      return ClientDogTagImageTooltip(it)
   }

   @JvmStatic
   fun `registerTooltip$lambda$17`(`$tmp0`: Function1, p0: Any): ClientTooltipComponent {
      return `$tmp0`.invoke(p0) as ClientTooltipComponent
   }

   @JvmStatic
   fun `registerRenderers$lambda$18`(var0: Context): BlockEntityRenderer {
      return (ContainerBlockEntityRenderer()) as BlockEntityRenderer
   }

   @JvmStatic
   fun `registerRenderers$lambda$19`(var0: Context): BlockEntityRenderer {
      return FuMO25BlockEntityRenderer()
   }

   @JvmStatic
   fun `registerRenderers$lambda$20`(var0: Context): BlockEntityRenderer {
      return ChargingStationBlockEntityRenderer()
   }

   @JvmStatic
   fun `registerRenderers$lambda$21`(var0: Context): BlockEntityRenderer {
      return (SmallContainerBlockEntityRenderer()) as BlockEntityRenderer
   }

   @JvmStatic
   fun `registerRenderers$lambda$22`(var0: Context): BlockEntityRenderer {
      return (LuckyContainerBlockEntityRenderer()) as BlockEntityRenderer
   }

   @JvmStatic
   fun `registerRenderers$lambda$23`(var0: Context): BlockEntityRenderer {
      return (VehicleAssemblingTableBlockEntityRenderer()) as BlockEntityRenderer
   }

   @JvmStatic
   fun `registerRenderers$lambda$24`(var0: Context): BlockEntityRenderer {
      return BlueprintResearchTableBlockEntityRenderer()
   }

   @JvmStatic
   fun `onClientSetup$lambda$25`(): ICurioRenderer {
      return ParachuteRenderer()
   }

   @JvmStatic
   fun `onClientSetup$lambda$26`(): ICurioRenderer {
      return ThermalImagingGogglesRenderer()
   }

   @JvmStatic
   fun `registerLayer$lambda$27`(): LayerDefinition {
      return ParachuteModel.Companion.createBodyLayer()
   }

   @JvmStatic
   fun `registerLayer$lambda$28`(): LayerDefinition {
      return ThermalImagingGogglesModel.Companion.createBodyLayer()
   }

   private class AircraftDropOrigin(aircraftEntityId: Int, localAttachment: Vec3) {
      public final val aircraftEntityId: Int
      public final val localAttachment: Vec3

      public final var firstAge: Double?
         internal set

      public final var initialLagOffset: Vec3
         internal set

      init {
         this.aircraftEntityId = aircraftEntityId
         this.localAttachment = localAttachment
         val var10001: Vec3 = Vec3.ZERO
         this.initialLagOffset = var10001
      }
   }

      private class BulletRenderOrigin(fallback: Vec3, resolver: com.atsuishio.superbwarfare.client.ClientRenderHandler.BulletRenderOriginResolver?) {
      private final val fallback: Vec3
      private final val resolver: com.atsuishio.superbwarfare.client.ClientRenderHandler.BulletRenderOriginResolver?

      public final var resolvedOrigin: Vec3?
         internal set

      public final var firstVisibleAge: Double?
         internal set

      init {
         this.fallback = fallback
         this.resolver = resolver
      }

      public fun resolve(partialTick: Float): Vec3 {
         if (this.resolver != null) {
            var var10000: Vec3 = this.resolver.resolve(partialTick)
            if (var10000 != null) {
               var10000 = if (ClientRenderHandler.access$isFinite(ClientRenderHandler.INSTANCE, var10000)) var10000 else null
               if (var10000 != null) {
                  return var10000
               }
            }
         }

         return this.fallback
      }
   }

   public fun interface BulletRenderOriginResolver {
      public abstract fun resolve(partialTick: Float): Vec3? {
      }
   }
}
