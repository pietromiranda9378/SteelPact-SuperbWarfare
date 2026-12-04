package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftGuidanceLabels
import com.atsuishio.superbwarfare.api.aircraft.AircraftHelmetSight
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutAccess
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutCost
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutRules
import com.atsuishio.superbwarfare.api.aircraft.AircraftStorePerformance
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutCost.Plan
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutCost.Rack
import com.atsuishio.superbwarfare.api.aircraft.AircraftLoadoutCost.Shortfall
import com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.Fit
import com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.BarLayout
import com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHotbar.Station
import com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.AffordableCap
import com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.LoadoutZone
import com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.SliderOption
import com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.SliderStep
import com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutZonePlanner.StationProposal
import com.atsuishio.superbwarfare.client.aircraft.AircraftStorePerformanceText.Line
import com.atsuishio.superbwarfare.client.camera.AircraftCameraPivot
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.InventoryTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.ArrayList
import java.util.HashMap
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.Locale
import java.util.NoSuchElementException
import java.util.UUID
import java.util.Map.Entry
import kotlin.jvm.functions.Function1
import kotlin.math.MathKt
import net.minecraft.ChatFormatting
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.BlockPos
import net.minecraft.core.NonNullList
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FormattedCharSequence
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraftforge.registries.ForgeRegistries
import org.joml.Matrix4d
import org.joml.Vector3d

public class AircraftLoadoutScreen(state: AircraftArmamentSnapshot) : Screen(Component.literal("Aircraft loadout") as Component) {
   private final var state: AircraftArmamentSnapshot
   private final val hits: ArrayList<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.Hit>
   private final val sliderRegions: ArrayList<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.SliderRegion>
   private final var baySliderRegion: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.BaySliderRegion?
   private final val oldView: CameraType
   private final val heading: Float
   private final var selectedMount: String?
   private final var tab: AircraftLoadoutTab?
   private final var subTab: AircraftTargetingSubTab?
   private final var page: Int
   private final var activeZone: LoadoutZone?
   private final var zoneTab: AircraftLoadoutTab?
   private final var zoneSubTab: AircraftTargetingSubTab?
   private final var zoneScroll: Int
   private final var zoneListBounds: IntArray?
   private final var activeZoneDrag: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.ActiveZoneDrag?
   private final var activeBayDrag: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.ActiveBayDrag?
   private final var hoveredSliderStoreId: String?
   private final var hoveredSliderMounts: Set<String>
   private final var cachedZoneOptionsKey: Pair<Long, LoadoutZone>?
   private final var cachedZoneOptions: List<SliderOption>
   private final var pendingPreviewSelections: Map<String, String>?
   private final var pendingPreviewCounts: Map<String, Int>?
   private final var orbit: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.Orbit?
   private final var orbitDragButton: Int?
   private final var orbitZoom: Double
   private final val uiPanelBounds: ArrayList<IntArray>
   private final var hotbarPage: Int
   private final var presetsOpen: Boolean
   private final var nameInput: EditBox?

   public final val vehicleId: UUID
      public final get() {
         return this.state.getVehicle()
      }


   private final var pending: Boolean
   private final var pendingTicks: Int
   private final var screenTicks: Int
   private final var notice: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.Notice?
   private final var hovered: List<Component>?
   private final var hoverStatus: String?
   private final var nextHoverStatus: String?
   private final var cachedFit: Fit?
   private final var cachedFitKey: List<Any>?
   private final var frameFitted: Map<String, Rack>?
   private final var frameExempt: Boolean?
   private final val frameOwned: HashMap<String, Int>

   init {
      this.state = state
      this.hits = new ArrayList<>()
      this.sliderRegions = new ArrayList<>()
      this.oldView = Minecraft.getInstance().options.getCameraType()
      val var10001: LocalPlayer = Minecraft.getInstance().player
      val var2: Entity = if (var10001 != null) var10001.getVehicle() else null
      this.heading = if ((var2 as? VehicleEntity) != null) (var2 as? VehicleEntity).getYaw(1.0F) else 0.0F
      this.hoveredSliderMounts = SetsKt.emptySet()
      this.cachedZoneOptions = CollectionsKt.emptyList()
      this.orbitZoom = 1.0
      this.uiPanelBounds = new ArrayList<>()
      this.frameOwned = new HashMap<>()
   }

   public fun notify(text: String, error: Boolean = false) {
      val clean: java.lang.String = StringsKt.trim(text).toString()
      if (clean.length() != 0) {
         this.notice = AircraftLoadoutScreen.Notice(clean, error, this.screenTicks + (if (error) 160 else 60), false)
      }
   }

   private fun stations(): List<Station> {
      return AircraftLoadoutHotbar.INSTANCE.externalStations(this.state.getDefinition())
   }

   private fun resetOrbit() {
      if (this.orbit != null || !(Math.abs(this.orbitZoom - 1.0) < 0.001)) {
         this.orbit = null
         this.orbitZoom = 1.0
         this.cachedFitKey = null
      }
   }

   private fun activeLeftInset(): Int {
      if (this.presetsOpen || this.nameInput != null) {
         return 0
      } else if (this.selectedMount == null) {
         return if (this.activeZone != null) 8 + RangesKt.coerceAtMost(Math.min(246, Math.max(188, (int)(this.width.toDouble() * 0.44))), this.width - 16) else 0
      } else {
         val var4: java.util.Iterator = this.state.getDefinition().getMounts().iterator()

         var var10000: Any
         while (true) {
            if (var4.hasNext()) {
               val `element$iv`: Any = var4.next()
               if (!((`element$iv` as AircraftMountView).getId() == this.selectedMount)) {
                  continue
               }

               var10000 = `element$iv`
               break
            }

            var10000 = null
            break
         }

         return if (var10000 as AircraftMountView != null && (var10000 as AircraftMountView).getInternal()) 12 + Math.min(204, this.width - 16) else 0
      }
   }

   private fun selectStation(mountId: String) {
      this.selectedMount = mountId
      this.tab = null
      this.subTab = null
      this.page = 0
      this.presetsOpen = false
      this.activeZoneDrag = null
      this.activeBayDrag = null
      this.cachedFitKey = null
      this.publishHologramState()
   }

   private fun openZone(zone: LoadoutZone?) {
      this.activeZone = if (this.activeZone === zone) null else zone
      this.selectedMount = null
      this.presetsOpen = false
      if (this.nameInput != null) {
         this.removeWidget(this.nameInput as GuiEventListener)
         this.nameInput = null
      }

      this.zoneTab = null
      this.zoneSubTab = null
      this.zoneScroll = 0
      this.activeZoneDrag = null
      this.activeBayDrag = null
      this.cachedFitKey = null
      this.publishHologramState()
   }

   private fun zoneOptions(zone: LoadoutZone): List<SliderOption> {
      val key: Pair = TuplesKt.to(this.state.getRevision(), zone)
      if (this.cachedZoneOptionsKey == key) {
         return this.cachedZoneOptions
      } else {
         val built: java.util.List = AircraftLoadoutZonePlanner.sliderOptions$default(AircraftLoadoutZonePlanner.INSTANCE, this.state, zone, null, 4, null)
         this.cachedZoneOptionsKey = key
         this.cachedZoneOptions = built
         return built
      }
   }

   private fun isBombBayModeActive(): Boolean {
      if (this.presetsOpen || this.nameInput != null) {
         return false
      } else if (this.activeZone === AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY) {
         return true
      } else {
         val var4: java.util.Iterator = this.state.getDefinition().getMounts().iterator()

         var var10000: Any
         while (true) {
            if (var4.hasNext()) {
               val `element$iv`: Any = var4.next()
               if (!((`element$iv` as AircraftMountView).getId() == this.selectedMount)) {
                  continue
               }

               var10000 = `element$iv`
               break
            }

            var10000 = null
            break
         }

         return var10000 as AircraftMountView != null && (var10000 as AircraftMountView).getInternal()
      }
   }

   private fun publishHologramState() {
      val bombBay: Boolean = this.isBombBayModeActive()
      val zoneDrag: AircraftLoadoutScreen.ActiveZoneDrag = this.activeZoneDrag
      val bayDrag: AircraftLoadoutScreen.ActiveBayDrag = this.activeBayDrag
      val focusStore: java.util.Iterator = this.state.getDefinition().getMounts().iterator()

      var var10000: Any
      while (true) {
         if (focusStore.hasNext()) {
            val focusMounts: Any = focusStore.next()
            if (!((focusMounts as AircraftMountView).getId() == this.selectedMount)) {
               continue
            }

            var10000 = focusMounts
            break
         }

         var10000 = null
         break
      }

      val selMount: AircraftMountView = var10000 as AircraftMountView
      val var14: java.util.Map
      val var16: java.util.Map
      val var18: java.lang.String
      val var20: java.util.Set
      if (zoneDrag != null) {
         val var21: AircraftLoadoutZonePlanner.SliderStep = zoneDrag.getOption()
            .getSteps()
            .get(RangesKt.coerceIn(zoneDrag.getStepIndex(), 0, CollectionsKt.getLastIndex(zoneDrag.getOption().getSteps())))
         var14 = var21.getChoices()
         var16 = var21.getCounts()
         var18 = zoneDrag.getStoreId()
         var20 = var21.getAffectedMounts()
      } else if (bayDrag != null) {
         var14 = this.state.getSelections()
         var16 = MapsKt.plus(this.state.getCounts(), TuplesKt.to(bayDrag.getMount().getId(), bayDrag.getCopies()))
         var18 = bayDrag.getStore().getId()
         var20 = SetsKt.setOf(bayDrag.getMount().getId())
      } else if (this.pending && this.pendingPreviewSelections != null && this.pendingPreviewCounts != null) {
         var10000 = this.pendingPreviewSelections
         var14 = (java.util.Map)var10000
         var10000 = this.pendingPreviewCounts
         var16 = (java.util.Map)var10000
         var18 = this.hoveredSliderStoreId
         var20 = this.hoveredSliderMounts
      } else {
         var14 = this.state.getSelections()
         var16 = this.state.getCounts()
         var10000 = this.hoveredSliderStoreId
         if (this.hoveredSliderStoreId == null) {
            var10000 = if (selMount != null) this.state.getSelections().get(selMount.getId()) else null
         }

         var18 = (java.lang.String)var10000
         if (!this.hoveredSliderMounts.isEmpty()) {
            var10000 = this.hoveredSliderMounts
         } else {
            label68: {
               if (selMount != null) {
                  var10000 = SetsKt.setOf(selMount.getId())
                  if (var10000 != null) {
                     break label68
                  }
               }

               var10000 = SetsKt.emptySet()
            }
         }

         var20 = (java.util.Set)var10000
      }

      AircraftLoadoutHologramState.publish(
         this.state.getVehicle(), bombBay, if (this.activeZone != null) this.activeZone.name() else null, var18, var20, var14, var16
      )
   }

   public open fun isPauseScreen(): Boolean {
      return false
   }

   protected open fun init() {
      Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK)
      if (this.nameInput != null) {
         val it: EditBox = this.nameInput
         this.nameInput.setX(this.width / 2 - 80)
         it.setY(64)
         val var10000: EditBox = this.addRenderableWidget(it as GuiEventListener) as EditBox
      }

      this.publishHologramState()
   }

   public open fun removed() {
      Minecraft.getInstance().options.setCameraType(this.oldView)
      AircraftLoadoutHologramState.clear()
      AircraftArmamentClient.request$default(AircraftArmamentClient.INSTANCE, "CLOSE", null, 2, null)
      super.removed()
   }

   public fun accept(next: AircraftArmamentSnapshot) {
      if (!(next.getVehicle() == this.state.getVehicle())) {
         Mod.LOGGER
            .error("AircraftLoadoutScreen for vehicle {} received snapshot for unrelated vehicle {}; ignoring.", this.state.getVehicle(), next.getVehicle())
         this.notify("Received loadout reply for another aircraft (${next.getVehicle()}); ignored.", true)
      } else {
         this.state = next
         this.pending = false
         this.pendingTicks = 0
         this.pendingPreviewSelections = null
         this.pendingPreviewCounts = null
         this.cachedZoneOptionsKey = null
         this.frameFitted = null
         this.frameExempt = null
         this.frameOwned.clear()
         this.publishHologramState()
      }
   }

   public fun cameraRotation(vehicle: VehicleEntity, partial: Float): Vec2? {
      val var10000: AircraftLoadoutFraming.Fit = this.cameraFit(vehicle, partial)
      return if (var10000 != null) Vec2(var10000.getYaw(), var10000.getPitch()) else null
   }

   public fun cameraPosition(vehicle: VehicleEntity, partial: Float): Vec3? {
      val var10000: AircraftLoadoutFraming.Fit = this.cameraFit(vehicle, partial)
      return if (var10000 != null) var10000.getPosition() else null
   }

   private fun cameraFit(vehicle: VehicleEntity, partial: Float): Fit? {
      if (vehicle.getUUID() == this.state.getVehicle() && !java.lang.Float.isInfinite(partial) && !java.lang.Float.isNaN(partial)) {
         val fov: Double = (Minecraft.getInstance().options.fov().get() as java.lang.Number).intValue()
         val sweep: Double = AircraftMountPresentation.sweepFraction(vehicle, partial)
         val bombBayView: Boolean = this.isBombBayModeActive()
         val leftInset: Int = this.activeLeftInset()
         val speed: Array<Any> = new Object[11]
         speed[0] = vehicle.tickCount
         speed[1] = partial
         speed[2] = this.width
         speed[3] = this.height
         speed[4] = fov
         speed[5] = this.state.getRevision()
         var var10002: Any = this.orbit
         if (this.orbit == null) {
            var10002 = Unit.INSTANCE
         }

         speed[6] = var10002
         speed[7] = this.orbitZoom
         speed[8] = leftInset
         speed[9] = bombBayView
         speed[10] = if (!java.lang.Double.isInfinite(sweep) && !java.lang.Double.isNaN(sweep)) sweep else -1.0
         val key: java.util.List = CollectionsKt.listOf(speed)
         if (key == this.cachedFitKey) {
            return this.cachedFit
         } else {
            val var36: Double = if (!java.lang.Double.isInfinite(sweep) && !java.lang.Double.isNaN(sweep))
               0.0
               else
               AircraftMountPresentation.speed(vehicle, partial)
            var localBoxes: java.lang.Iterable = this.state.getDefinition().getMounts()
            var transform: java.util.Collection = ArrayList()

            for (Object element$iv$iv : $this$filter$iv) {
               if (bombBayView || !(bayRows as AircraftMountView).getInternal()) {
                  transform.add(bayRows)
               }
            }

            localBoxes = transform as java.util.List
            transform = ArrayList()

            for (Object element$iv$ivx : $this$filter$iv) {
               val var58: AircraftMountView = `element$iv$ivx` as AircraftMountView
               val targetYaw: java.lang.Iterable = CollectionsKt.getIndices((`element$iv$ivx` as AircraftMountView).getPositions()) as java.lang.Iterable
               val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(targetYaw, 10))
               val lift: java.util.Iterator = targetYaw.iterator()

               while (lift.hasNext()) {
                  val `item$iv$ivx`: Int = (lift as IntIterator).nextInt()
                  `destination$iv$ivx`.add(
                     if (!java.lang.Double.isInfinite(sweep) && !java.lang.Double.isNaN(sweep))
                        var58.positionAtFraction(`item$iv$ivx`, sweep)
                        else
                        var58.position(`item$iv$ivx`, var36)
                  )
               }

               CollectionsKt.addAll(transform, `destination$iv$ivx` as java.util.List)
            }

            val mountLocals: java.util.List = transform as java.util.List
            val var10000: AircraftTerrainContact = vehicle.computed().getAircraftTerrainContact()
            var var79: java.util.List = if (var10000 != null) var10000.bodyVolumes() else null
            if (var79 == null) {
               var79 = CollectionsKt.emptyList()
            }

            val var40: java.lang.Iterable = var79
            val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var79, 10))

            for (Object item$iv$iv : var40) {
               `destination$iv$ivx`.add(
                  AircraftLoadoutFraming.LocalBox(
                     (var59 as AircraftTerrainBox).getMinimum(), (var59 as AircraftTerrainBox).getMaximum(), (var59 as AircraftTerrainBox).getWingSide()
                  )
               )
            }

            label119: {
               localBoxes = `destination$iv$ivx` as java.util.List
               val var42: AircraftTerrainContact = vehicle.computed().getAircraftTerrainContact()
               if (var42 != null) {
                  val var45: AircraftTerrainBox = var42.getFuselage()
                  if (var45 != null) {
                     val var49: Vec3 = var45.getMinimum().add(var45.getMaximum()).scale(0.5)
                     if (var49 != null) {
                        var80 = var49
                        break label119
                     }
                  }
               }

               var80 = Vec3(0.0, vehicle.getBbHeight() * 0.5, 0.0)
            }

            val var43: AircraftLoadoutFraming.WingTarget = AircraftLoadoutFraming.INSTANCE
               .wingTarget(AircraftLoadoutFraming.WingView.FULL_AIRCRAFT, mountLocals, localBoxes, var80)
            val var46: Matrix4d = vehicle.getVehicleTransform(partial)
            val var50: Vec3 = AircraftCameraPivot.INSTANCE.center(vehicle, partial)
            val var56: java.lang.Iterable = var43.getLocalPoints()
            val `destination$iv$ivxx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var56, 10))

            for (Object item$iv$iv : $this$map$iv) {
               `destination$iv$ivxx`.add(cameraFit$toWorld(var46, var74 as Vec3))
            }

            val var53: java.util.List = `destination$iv$ivxx` as java.util.List
            val var57: Int = 0
            val var62: AircraftLoadoutScreen.Orbit = this.orbit
            val var68: Float = this.heading
               + (
                  if (this.orbit != null)
                     this.orbit.getYawOffset()
                     else
                     (if (bombBayView) 42.0F else AircraftLoadoutFraming.INSTANCE.viewYawOffset(AircraftLoadoutFraming.WingView.FULL_AIRCRAFT))
               )
            val var81: AircraftLoadoutFraming.Fit
            if (this.orbit != null) {
               var81 = AircraftLoadoutFraming.INSTANCE
                  .fit(var50, var53, var68, this.width, this.height, fov, 0, this.orbit.getPitch(), leftInset, this.orbitZoom)
            } else {
               var var76: AircraftLoadoutFraming.Fit = AircraftLoadoutFraming.INSTANCE
                  .fitFromGround(
                     var50, var53, var68, this.width, this.height, fov, 0, Mth.lerp(partial.toDouble(), vehicle.yo, vehicle.getY()), leftInset, this.orbitZoom
                  )

               for (int lift = 1; lift < 4; lift++) {
                  val var82: java.lang.Double = this.obstructionTop(vehicle, var76.getPosition())
                  if (var82 == null) {
                     break
                  }

                  var76 = AircraftLoadoutFraming.INSTANCE
                     .fitFromGround(var50, var53, var68, this.width, this.height, fov, var57, var82, leftInset, this.orbitZoom)
               }

               var81 = var76
            }

            val var73: AircraftLoadoutFraming.Fit = AircraftLoadoutFraming.INSTANCE.unobstructed(var50, var81, 0.2, AircraftLoadoutScreen::cameraFit$lambda$14)
            this.cachedFit = var73
            this.cachedFitKey = key
            return var73
         }
      } else {
         return null
      }
   }

   private fun blockedDistance(vehicle: VehicleEntity, center: Vec3, eye: Vec3): Double? {
      val level: Level = vehicle.level()
      var nearest: java.lang.Double = null

      for (int corner = 0; corner < 8; corner++) {
         val nudge: Vec3 = Vec3(if ((corner and 1) == 0) -0.1 else 0.1, if ((corner and 2) == 0) -0.1 else 0.1, if ((corner and 4) == 0) -0.1 else 0.1)
         val from: Vec3 = center.add(nudge)
         val hit: BlockHitResult = level.clip(ClipContext(from, eye.add(nudge), Block.VISUAL, Fluid.NONE, vehicle))
         if (hit.getType() != Type.MISS) {
            nearest = Math.min(nearest ?: java.lang.Double.MAX_VALUE, hit.getLocation().distanceTo(from))
         }
      }

      return nearest
   }

   private fun obstructionTop(vehicle: VehicleEntity, eye: Vec3): Double? {
      val level: Level = vehicle.level()
      var pos: BlockPos = BlockPos.containing(eye.x, eye.y, eye.z)
      if (!obstructionTop$solid(level, pos)) {
         return null
      } else {
         for (int climbed = 0; climbed++ < 8; pos = pos.above()) {
            if (!obstructionTop$solid(level, pos)) {
               break
            }
         }

         return pos.getY().toDouble()
      }
   }

   private fun notEditableReason(): String? {
      if (this.pending) {
         return "Still fitting the last change"
      } else {
         val var10000: LocalPlayer = Minecraft.getInstance().player
         val var2: Entity = if (var10000 != null) var10000.getVehicle() else null
         return if ((var2 as? VehicleEntity) != null && AircraftLoadoutAccess.canRefit(var2 as? VehicleEntity))
            null
            else
            "Stop on the ground to change equipment"
      }
   }

   private fun editable(): Boolean {
      return this.notEditableReason() == null
   }

   private fun submit(
      operation: String,
      choices: Map<String, String> = this.state.getSelections(),
      counts: Map<String, Int> = this.state.getCounts(),
      name: String? = null
   ): Boolean {
      val body: java.lang.String = this.notEditableReason()
      if (body != null) {
         this.notify(body, true)
         return false
      } else {
         val sent: JsonObject = JsonObject()
         sent.addProperty("Revision", this.state.getRevision())
         if (name != null) {
            sent.addProperty("Name", name)
         }

         if (operation == "APPLY" || operation == "SAVE_PRESET") {
            var var11: JsonObject = JsonObject()
            var `$this$submit_u24lambda_u2422_u24lambda_u2421`: JsonObject = var11

            for (Entry element$iv : choices.entrySet()) {
               `$this$submit_u24lambda_u2422_u24lambda_u2421`.addProperty(
                  `element$iv`.getKey() as java.lang.String, `element$iv`.getValue() as java.lang.String
               )
            }

            sent.add("Selections", var11 as JsonElement)
            var11 = JsonObject()
            `$this$submit_u24lambda_u2422_u24lambda_u2421` = var11
            val var32: LinkedHashMap = LinkedHashMap()

            for (Entry entry$iv : counts.entrySet()) {
               if (choices.containsKey(`entry$iv`.getKey() as java.lang.String)) {
                  var32.put(`entry$iv`.getKey(), `entry$iv`.getValue())
               }
            }

            for (Entry element$iv : result$iv.entrySet()) {
               `$this$submit_u24lambda_u2422_u24lambda_u2421`.addProperty(var35.getKey() as java.lang.String, (var35.getValue() as java.lang.Number).intValue())
            }

            sent.add("Counts", var11 as JsonElement)
         }

         if (!AircraftArmamentClient.INSTANCE.request(operation, sent)) {
            this.notify("Could not send loadout change to the server", true)
            return false
         } else {
            this.pending = true
            this.pendingTicks = 0
            if (operation == "APPLY") {
               this.pendingPreviewSelections = choices
               this.pendingPreviewCounts = counts
               this.publishHologramState()
            }

            return true
         }
      }
   }

   private fun fits(mount: AircraftMountView, store: AircraftStoreView, count: Int, choices: Map<String, String>, counts: Map<String, Int>): Boolean {
      return 1 <= count && count <= this.state.maxCopies(mount, store) && this.state.loadoutErrors(choices, counts).isEmpty()
   }

   private fun companionLines(mount: AircraftMountView, proposal: StationProposal): List<Component> {
      val var3: java.util.List = CollectionsKt.createListBuilder()
      val `$this$companionLines_u24lambda_u2423`: java.util.List = var3

      for (AircraftMountView station : this.state.getDefinition().getMounts()) {
         if (!(station.getId() == mount.getId()) && !(proposal.getChoices().get(station.getId()) == this.state.getSelections().get(station.getId()))) {
            val fitted: AircraftStoreView = this.state.getStores().get(proposal.getChoices().get(station.getId()))
            val var10001: MutableComponent = Component.literal(
                  if (fitted == null) "Removes ${station.getName()}" else "Also fits ${fitted.getName()} on ${station.getName()}"
               )
               .withStyle(ChatFormatting.AQUA)
            `$this$companionLines_u24lambda_u2423`.add(var10001)
         }
      }

      return CollectionsKt.build(var3)
   }

   private fun ammoOf(storeId: String?): String? {
      val var4: java.lang.String
      if (storeId != null) {
         val var10000: AircraftStoreView = this.state.getStores().get(storeId)
         var4 = if (var10000 != null) var10000.getReleaseAmmoId() else null
      } else {
         var4 = null
      }

      return var4
   }

   private fun performanceLines(store: AircraftStoreView): List<Line> {
      val var10000: AircraftStorePerformance.Stats = store.getPerformanceStats()
      var var6: java.util.List = if (var10000 != null) AircraftStorePerformanceText.INSTANCE.lines(var10000) else null
      if (var6 == null) {
         var6 = CollectionsKt.emptyList()
      }

      return var6
   }

   private fun helmetLines(store: AircraftStoreView): List<Component> {
      val var10000: java.lang.Double = store.getHelmetLimitDegrees()
      if (var10000 != null) {
         val missile: Double = var10000
         val sight: AircraftHelmetSight.Sight = this.state.getHelmetSight()
         return CollectionsKt.listOf(
            new MutableComponent[]{
               Component.literal("Can helmet lock · ±${missile.toInt()}° off boresight").withStyle(ChatFormatting.GREEN),
               if (sight != null)
                  Component.literal("Helmet sight: ${sight.getName()} (±${Math.min.toInt()(missile, sight.getMaxOffBoresightDegrees())}°)")
                     .withStyle(ChatFormatting.GREEN)
                  else
                  Component.literal("This aircraft has no helmet sight").withStyle(ChatFormatting.GRAY)
            }
         )
      } else {
         return CollectionsKt.emptyList()
      }
   }

   private fun ammoItem(ammo: String): Item? {
      val var2: ResourceLocation = ResourceLocation.tryParse(ammo)
      if (var2 != null) {
         val var3: Item = ForgeRegistries.ITEMS.getValue(var2) as Item
         if (var3 != null) {
            return if (!(var3 == Items.AIR)) var3 else null
         }
      }

      return null
   }

   private fun ammoName(ammo: String): String {
      val var10000: Item = this.ammoItem(ammo)
      if (var10000 != null) {
         val var2: Component = var10000.getDescription()
         if (var2 != null) {
            val var3: java.lang.String = var2.getString()
            if (var3 != null) {
               return var3
            }
         }
      }

      return ammo
   }

   private fun owned(ammo: String): Int {
      val `$this$getOrPut$iv`: java.util.Map = this.frameOwned
      val `value$iv`: Any = this.frameOwned.get(ammo)
      var var22: Any
      if (`value$iv` == null) {
         label33: {
            var22 = Minecraft.getInstance().player
            if (var22 != null) {
               val var17: Inventory = var22.getInventory()
               if (var17 != null) {
                  val var19: Item = this.ammoItem(ammo)
                  if (var19 == null) {
                     var18 = 0
                     break label33
                  }

                  val item: Item = var19
                  val var20: NonNullList = var17.items
                  val var21: java.util.Collection = var20 as java.util.Collection
                  val var10001: NonNullList = var17.offhand
                  val var8: java.lang.Iterable = CollectionsKt.plus(var21, var10001 as java.lang.Iterable)
                  var var9: Int = 0

                  for (Object var11 : var8) {
                     var9 += if ((var11 as ItemStack).is(item)) (var11 as ItemStack).getCount() else 0
                  }

                  var18 = var9
                  break label33
               }
            }

            var18 = 0
         }

         val `answer$iv`: Any = var18
         `$this$getOrPut$iv`.put(ammo, `answer$iv`)
         var22 = (LocalPlayer)`answer$iv`
      } else {
         var22 = (LocalPlayer)`value$iv`
      }

      return (var22 as java.lang.Number).intValue()
   }

   private fun ammoExempt(): Boolean {
      val var10000: Boolean
      if (this.frameExempt != null) {
         var10000 = this.frameExempt
      } else {
         val `$this$ammoExempt_u24lambda_u2431`: AircraftLoadoutScreen = this
         val player: LocalPlayer = Minecraft.getInstance().player
         val var4: Boolean = `$this$ammoExempt_u24lambda_u2431`.state.getAmmoExempt()
            || player != null && (player.isCreative() || InventoryTool.hasCreativeAmmoBox(player as Entity))
         `$this$ammoExempt_u24lambda_u2431`.frameExempt = var4
         var10000 = var4
      }

      return var10000
   }

   private fun rack(mount: AircraftMountView, storeId: String?, copies: Int, fired: Int = 0, paid: Int? = null): Rack? {
      val var10000: java.util.Map = this.state.getStores()
      if (storeId == null) {
         return null
      } else {
         val var9: AircraftStoreView = var10000.get(storeId) as AircraftStoreView
         if (var9 == null) {
            return null
         } else {
            val var10: Int = var9.getCapacity()
            val capacity: Int = AircraftLoadoutCost.rounds((var10 ?: 1).toInt(), mount.getPositions().size(), RangesKt.coerceAtLeast(copies, 1))
            val rounds: Int = RangesKt.coerceIn(capacity - fired, 0, capacity)
            return AircraftLoadoutCost.Rack(var9.getId(), this.ammoOf(var9.getId()), rounds, RangesKt.coerceIn(paid ?: rounds, 0, rounds))
         }
      }
   }

   private fun fittedRacks(): Map<String, Rack> {
      var var10000: java.util.Map = this.frameFitted
      if (this.frameFitted == null) {
         val `$this$fittedRacks_u24lambda_u2435`: AircraftLoadoutScreen = this
         val `$this$mapNotNull$iv`: java.lang.Iterable = this.state.getDefinition().getMounts()
         val `destination$iv$iv`: java.util.Collection = ArrayList()

         for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
            val mount: AircraftMountView = `element$iv$iv$iv` as AircraftMountView
            val var10002: java.lang.String = `$this$fittedRacks_u24lambda_u2435`.state.getSelections().get((`element$iv$iv$iv` as AircraftMountView).getId())
            val var10003: Int = `$this$fittedRacks_u24lambda_u2435`.state.getCounts().get((`element$iv$iv$iv` as AircraftMountView).getId())
            val var23: Int = (var10003 ?: 1).toInt()
            val var10004: Int = `$this$fittedRacks_u24lambda_u2435`.state.getFired().get(mount.getId())
            val var24: Int = (var10004 ?: 0).toInt()
            val var10005: Int = `$this$fittedRacks_u24lambda_u2435`.state.getPaid().get(mount.getId())
            val var16: AircraftLoadoutCost.Rack = `$this$fittedRacks_u24lambda_u2435`.rack(mount, var10002, var23, var24, Integer.valueOf((var10005 ?: 0).toInt()))
            val var22: Pair = if (var16 != null) TuplesKt.to(mount.getId(), var16) else null
            if (var22 != null) {
               `destination$iv$iv`.add(var22)
            }
         }

         val var21: java.util.Map = MapsKt.toMap(`destination$iv$iv` as java.util.List)
         `$this$fittedRacks_u24lambda_u2435`.frameFitted = var21
         var10000 = var21
      }

      return var10000
   }

   private fun quote(choices: Map<String, String>, counts: Map<String, Int>): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.Quote {
      val plan: java.lang.Iterable = this.state.getDefinition().getMounts()
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         val mount: AircraftMountView = `element$iv$iv$iv` as AircraftMountView
         val var10002: java.lang.String = choices.get((`element$iv$iv$iv` as AircraftMountView).getId()) as java.lang.String
         val var10003: Int = counts.get((`element$iv$iv$iv` as AircraftMountView).getId()) as Int
         val var10000: AircraftLoadoutCost.Rack = rack$default(this, mount, var10002, (var10003 ?: 1).toInt(), 0, null, 24, null)
         val var22: Pair = if (var10000 != null) TuplesKt.to(mount.getId(), var10000) else null
         if (var22 != null) {
            `destination$iv$iv`.add(var22)
         }
      }

      val var21: AircraftLoadoutCost.Plan = AircraftLoadoutCost.plan(this.fittedRacks(), MapsKt.toMap(`destination$iv$iv` as java.util.List), false)
      return AircraftLoadoutScreen.Quote(var21, AircraftLoadoutCost.shortfalls(var21.getNet(), (Function1<java.lang.String, Integer>(this) {
         {
            super(1, receiver, AircraftLoadoutScreen::class.java, "owned", "owned(Ljava/lang/String;)I", 0)
         }

         public final Integer invoke(java.lang.String p0) {
            return AircraftLoadoutScreen.access$owned(this.receiver as AircraftLoadoutScreen, p0)
         }
      }) as (java.lang.String?) -> Int), this.ammoExempt())
   }

   private fun presetQuote(name: String): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.Quote? {
      val var10000: java.util.Map = this.state.getPresetCosts().get(name)
      return if (var10000 == null)
         null
         else
         AircraftLoadoutScreen.Quote(
            AircraftLoadoutCost.Plan(MapsKt.emptyMap(), var10000),
            AircraftLoadoutCost.shortfalls(var10000, (Function1<java.lang.String, Integer>(this) {
               {
                  super(1, receiver, AircraftLoadoutScreen::class.java, "owned", "owned(Ljava/lang/String;)I", 0)
               }

               public final Integer invoke(java.lang.String p0) {
                  return AircraftLoadoutScreen.access$owned(this.receiver as AircraftLoadoutScreen, p0)
               }
            }) as (java.lang.String?) -> Int),
            this.ammoExempt()
         )
   }

   private fun quoteLines(quote: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.Quote): List<Component> {
      val var10000: java.util.List
      if (quote.getPlan().getNet().isEmpty()) {
         var10000 = CollectionsKt.listOf(Component.literal("No ammunition change").withStyle(ChatFormatting.GRAY))
      } else if (quote.getExempt()) {
         var10000 = CollectionsKt.listOf(Component.literal("Creative supply: no ammunition cost").withStyle(ChatFormatting.AQUA))
      } else {
         val var2: java.util.List = CollectionsKt.createListBuilder()
         var var5: java.util.Map = quote.getPlan().getCharges()
         val var13: java.util.Map = if (!var5.isEmpty()) var5 else null
         if (var13 != null) {
            val var10001: MutableComponent = Component.literal(
                  "Cost: ${AircraftLoadoutCost.list(var13, (Function1<java.lang.String, java.lang.String>(this) {
                     {
                        super(1, receiver, AircraftLoadoutScreen::class.java, "ammoName", "ammoName(Ljava/lang/String;)Ljava/lang/String;", 0)
                     }

                     public final java.lang.String invoke(java.lang.String p0) {
                        return AircraftLoadoutScreen.access$ammoName(this.receiver as AircraftLoadoutScreen, p0)
                     }
                  }) as (java.lang.String?) -> java.lang.String)}"
               )
               .withStyle(ChatFormatting.YELLOW)
            var2.add(var10001)
         }

         var5 = quote.getPlan().getRefunds()
         val var14: java.util.Map = if (!var5.isEmpty()) var5 else null
         if (var14 != null) {
            val var15: MutableComponent = Component.literal(
                  "Refund: ${AircraftLoadoutCost.list(var14, (Function1<java.lang.String, java.lang.String>(this) {
                     {
                        super(1, receiver, AircraftLoadoutScreen::class.java, "ammoName", "ammoName(Ljava/lang/String;)Ljava/lang/String;", 0)
                     }

                     public final java.lang.String invoke(java.lang.String p0) {
                        return AircraftLoadoutScreen.access$ammoName(this.receiver as AircraftLoadoutScreen, p0)
                     }
                  }) as (java.lang.String?) -> java.lang.String)}"
               )
               .withStyle(ChatFormatting.AQUA)
            var2.add(var15)
         }

         if (!quote.getMissing().isEmpty()) {
            val var16: MutableComponent = Component.literal(
                  AircraftLoadoutCost.describe(quote.getMissing(), (Function1<java.lang.String, java.lang.String>(this) {
                     {
                        super(1, receiver, AircraftLoadoutScreen::class.java, "ammoName", "ammoName(Ljava/lang/String;)Ljava/lang/String;", 0)
                     }

                     public final java.lang.String invoke(java.lang.String p0) {
                        return AircraftLoadoutScreen.access$ammoName(this.receiver as AircraftLoadoutScreen, p0)
                     }
                  }) as (java.lang.String?) -> java.lang.String)
               )
               .withStyle(ChatFormatting.RED)
            var2.add(var16)
         }

         var10000 = CollectionsKt.build(var2)
      }

      return var10000
   }

   private fun quoteStatus(quote: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.Quote): String {
      return if (quote.getPlan().getNet().isEmpty())
         "No ammunition change"
         else
         (
            if (quote.getExempt())
               "Creative supply: no ammunition cost"
               else
               (
                  if (!quote.getMissing().isEmpty())
                     AircraftLoadoutCost.describe(quote.getMissing(), (Function1<java.lang.String, java.lang.String>(this) {
                        {
                           super(1, receiver, AircraftLoadoutScreen::class.java, "ammoName", "ammoName(Ljava/lang/String;)Ljava/lang/String;", 0)
                        }

                        public final java.lang.String invoke(java.lang.String p0) {
                           return AircraftLoadoutScreen.access$ammoName(this.receiver as AircraftLoadoutScreen, p0)
                        }
                     }) as (java.lang.String?) -> java.lang.String)
                     else
                     AircraftLoadoutCost.summary(quote.getPlan().getNet(), (Function1<java.lang.String, java.lang.String>(this) {
                        {
                           super(1, receiver, AircraftLoadoutScreen::class.java, "ammoName", "ammoName(Ljava/lang/String;)Ljava/lang/String;", 0)
                        }

                        public final java.lang.String invoke(java.lang.String p0) {
                           return AircraftLoadoutScreen.access$ammoName(this.receiver as AircraftLoadoutScreen, p0)
                        }
                     }) as (java.lang.String?) -> java.lang.String)
               )
         )
   }

   private fun stepRefusalReason(step: SliderStep): String? {
      val q: java.lang.String = CollectionsKt.firstOrNull(this.state.loadoutErrors(step.getChoices(), step.getCounts())) as java.lang.String
      if (q != null) {
         return q
      } else {
         val var5: AircraftLoadoutScreen.Quote = this.quote(step.getChoices(), step.getCounts())
         return if (!var5.getAffordable()) this.quoteStatus(var5) else null
      }
   }

   private fun zoneSliderCap(option: SliderOption): AffordableCap {
      return AircraftLoadoutZonePlanner.INSTANCE
         .findAffordableCap(
            option.getSteps(),
            (
               Function1<AircraftLoadoutZonePlanner.SliderStep, java.lang.String>(this) {
                  {
                     super(
                        1,
                        receiver,
                        AircraftLoadoutScreen::class.java,
                        "stepRefusalReason",
                        "stepRefusalReason(Lcom/atsuishio/superbwarfare/client/aircraft/AircraftLoadoutZonePlanner$SliderStep;)Ljava/lang/String;",
                        0
                     )
                  }

                  public final java.lang.String invoke(AircraftLoadoutZonePlanner.SliderStep p0) {
                     return AircraftLoadoutScreen.access$stepRefusalReason(this.receiver as AircraftLoadoutScreen, p0)
                  }
               }
            ) as (AircraftLoadoutZonePlanner.SliderStep?) -> java.lang.String
         )
   }

   private fun bayCountRefusal(mount: AircraftMountView, store: AircraftStoreView, copies: Int): String? {
      return AircraftLoadoutZonePlanner.INSTANCE.bayCountRefusalReason(this.state, mount, store, copies, AircraftLoadoutScreen::bayCountRefusal$lambda$44)
   }

   private fun baySliderCap(mount: AircraftMountView, store: AircraftStoreView, maxCopies: Int): AffordableCap {
      return AircraftLoadoutZonePlanner.INSTANCE
         .findAffordableCap(
            CollectionsKt.toList((IntRange(1, RangesKt.coerceAtLeast(maxCopies, 1))) as java.lang.Iterable), AircraftLoadoutScreen::baySliderCap$lambda$45
         )
   }

   private fun hover(
      mx: Int,
      my: Int,
      x: Int,
      y: Int,
      w: Int,
      h: Int,
      quote: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.Quote?,
      title: String
   ) {
      if (quote != null && x <= mx && mx < x + w && y <= my && my < y + h) {
         this.hovered = CollectionsKt.plus(CollectionsKt.listOf(Component.literal(title)), this.quoteLines(quote))
         this.nextHoverStatus = this.quoteStatus(quote)
      }
   }

   private fun choose(mount: AircraftMountView, store: AircraftStoreView?) {
      val next: java.lang.String = this.notEditableReason()
      if (next != null) {
         this.notify(next, true)
      } else {
         if (store == null) {
            val var9: java.lang.Iterable = mount.getAllowed()
            var var17: Boolean
            if (var9 is java.util.Collection && (var9 as java.util.Collection).isEmpty()) {
               var17 = false
            } else {
               label78: {
                  for (Object element$iv : $this$any$iv) {
                     val var10000: AircraftStoreView = this.state.getStores().get(it as java.lang.String)
                     if ((if (var10000 != null) var10000.getCategory() else null) == "GUN_TURRET") {
                        var17 = true
                        break label78
                     }
                  }

                  var17 = false
               }
            }

            if (var17) {
               this.notify("The turret always carries one of its fits", true)
               return
            }
         }

         val var11: AircraftLoadoutZonePlanner.StationProposalResult = AircraftLoadoutZonePlanner.planStationEdit$default(
            AircraftLoadoutZonePlanner.INSTANCE, this.state, mount, store, Screen.hasShiftDown(), null, 16, null
         )
         if (var11 is AircraftLoadoutZonePlanner.StationProposalResult.Planned) {
            val var10: AircraftLoadoutZonePlanner.StationProposal = (var11 as AircraftLoadoutZonePlanner.StationProposalResult.Planned).getProposal()
            val var12: java.lang.String = CollectionsKt.firstOrNull(this.state.loadoutErrors(var10.getChoices(), var10.getCounts())) as java.lang.String
            if (var12 != null) {
               this.notify(var12, true)
            } else {
               val var13: AircraftLoadoutScreen.Quote = this.quote(var10.getChoices(), var10.getCounts())
               if (!var13.getAffordable()) {
                  this.notify(this.quoteStatus(var13), true)
               } else if (!(var10.getChoices() == this.state.getSelections()) || !(var10.getCounts() == this.state.getCounts())) {
                  if (submit$default(this, "APPLY", var10.getChoices(), var10.getCounts(), null, 8, null)) {
                     val var14: AircraftLoadoutZonePlanner.MirrorOutcome = var10.getMirrorOutcome()
                     if (var14 is AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced) {
                        this.notify("Fits this side only: ${(var14 as AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced).getReason()}", false)
                     }
                  }
               }
            }
         } else if (var11 is AircraftLoadoutZonePlanner.StationProposalResult.Refused) {
            this.notify((var11 as AircraftLoadoutZonePlanner.StationProposalResult.Refused).getReason(), true)
         } else {
            throw NoWhenBranchMatchedException()
         }
      }
   }

   private fun applySliderStep(step: SliderStep) {
      if (!(step.getChoices() == this.state.getSelections()) || !(step.getCounts() == this.state.getCounts())) {
         var q: java.lang.String = this.notEditableReason()
         if (q != null) {
            this.notify(q, true)
         } else {
            q = CollectionsKt.firstOrNull(this.state.loadoutErrors(step.getChoices(), step.getCounts())) as java.lang.String
            if (q != null) {
               this.notify(q, true)
            } else {
               val var6: AircraftLoadoutScreen.Quote = this.quote(step.getChoices(), step.getCounts())
               if (!var6.getAffordable()) {
                  this.notify(this.quoteStatus(var6), true)
               } else {
                  submit$default(this, "APPLY", step.getChoices(), step.getCounts(), null, 8, null)
               }
            }
         }
      }
   }

   private fun selectionCount(mount: AircraftMountView, store: AircraftStoreView): Int {
      val var10000: Int
      if (!mount.getQuantitySelectable() && this.state.getSelections().get(mount.getId()) == store.getId()) {
         var var4: Int = this.state.getCounts().get(mount.getId())
         if (var4 != null) {
            var10000 = var4
         } else {
            var4 = store.getFixedRackCount()
            var10000 = (var4 ?: 1).toInt()
         }
      } else if (mount.getInternal()) {
         var10000 = 1
      } else {
         val var3: Int = store.getFixedRackCount()
         var10000 = (var3 ?: 1).toInt()
      }

      return var10000
   }

   private fun setBayCount(mount: AircraftMountView, targetCount: Int) {
      if (mount.getInternal() && mount.getQuantitySelectable()) {
         val var10000: AircraftStoreView = this.state.getStores().get(this.state.getSelections().get(mount.getId()))
         if (var10000 == null) {
            this.notify("Select a store for ${mount.getName()} first", true)
         } else {
            val var12: Int = this.state.getCounts().get(mount.getId())
            if (targetCount != (var12 ?: 1)) {
               var counts: java.lang.String = this.notEditableReason()
               if (counts != null) {
                  this.notify(counts, true)
               } else {
                  counts = this.bayCountRefusal(mount, var10000, targetCount)
                  if (counts != null) {
                     this.notify(counts, true)
                  } else {
                     submit$default(
                        this, "APPLY", this.state.getSelections(), MapsKt.plus(this.state.getCounts(), TuplesKt.to(mount.getId(), targetCount)), null, 8, null
                     )
                  }
               }
            }
         }
      } else {
         this.notify("${mount.getName()} does not support quantity adjustments", true)
      }
   }

   private fun changeBayCount(mount: AircraftMountView, delta: Int) {
      val var10002: Int = this.state.getCounts().get(mount.getId())
      this.setBayCount(mount, (var10002 ?: 1) + delta)
   }

   private fun savePrompt() {
      this.presetsOpen = false
      this.selectedMount = null
      this.activeZone = null
      this.activeZoneDrag = null
      this.activeBayDrag = null
      this.publishHologramState()
      if (this.nameInput == null) {
         val `$this$first$iv`: Sequence
         for (Object element$iv : $this$first$iv) {
            if (!this.state.getPresets().containsKey(java.lang.String.valueOf((`element$iv` as java.lang.Number).intValue()))) {
               val next: Int = (`element$iv` as java.lang.Number).intValue()
               val var9: GuiEventListener = this.addRenderableWidget(
                  (EditBox(this.font, this.width / 2 - 80, 64, 160, 20, Component.literal("Preset name") as Component)) as GuiEventListener
               )
               val var10: EditBox = var9 as EditBox
               (var9 as EditBox).setMaxLength(32)
               var10.setValue(java.lang.String.valueOf(next))
               this.setFocused(var10 as GuiEventListener)
               this.nameInput = var9 as EditBox
               return
            }
         }

         throw NoSuchElementException("Sequence contains no element matching the predicate.")
      }
   }

   private fun saveNamed() {
      if (this.nameInput != null) {
         val input: EditBox = this.nameInput
         val var10000: java.lang.String = this.nameInput.getValue()
         val name: java.lang.String = StringsKt.trim(var10000).toString()
         if (StringsKt.isBlank(name)) {
            this.notify("Type a preset name", true)
         } else {
            val var3: java.lang.String = this.notEditableReason()
            if (var3 != null) {
               this.notify(var3, true)
            } else {
               if (submit$default(this, "SAVE_PRESET", null, null, name, 6, null)) {
                  this.removeWidget(input as GuiEventListener)
                  this.nameInput = null
               }
            }
         }
      }
   }

   public open fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
      if (this.nameInput == null && AircraftArmamentKeys.OPEN.matches(keyCode, scanCode)) {
         this.onClose()
         return true
      } else if (keyCode == 256) {
         if (this.nameInput != null) {
            val var10001: EditBox = this.nameInput
            this.removeWidget(var10001 as GuiEventListener)
            this.nameInput = null
         } else if (this.presetsOpen) {
            this.presetsOpen = false
         } else if (this.selectedMount != null) {
            this.selectedMount = null
            this.activeBayDrag = null
            this.cachedFitKey = null
            this.publishHologramState()
         } else if (this.activeZone != null) {
            this.openZone(null)
         } else {
            this.onClose()
         }

         return true
      } else if (this.nameInput == null || keyCode != 257 && keyCode != 335) {
         return super.keyPressed(keyCode, scanCode, modifiers)
      } else {
         this.saveNamed()
         return true
      }
   }

   private fun isInsideUiPanel(x: Double, y: Double): Boolean {
      val `$this$any$iv`: java.lang.Iterable = this.uiPanelBounds
      var var10000: Boolean
      if (this.uiPanelBounds is java.util.Collection && this.uiPanelBounds.isEmpty()) {
         var10000 = false
      } else {
         val var7: java.util.Iterator = `$this$any$iv`.iterator()

         while (true) {
            if (!var7.hasNext()) {
               var10000 = false
               break
            }

            val b: IntArray = var7.next() as IntArray
            if (x >= b[0] && y >= b[1] && x < b[0] + b[2] && y < b[1] + b[3]) {
               var10000 = true
               break
            }
         }
      }

      return var10000
   }

   public open fun mouseClicked(x: Double, y: Double, button: Int): Boolean {
      if (this.notice != null) {
         val it: AircraftLoadoutScreen.Notice = this.notice
         val var10000: AircraftLoadoutScreen.Notice = if (this.notice.getError()) it else null
         if (var10000 != null) {
            if (this.screenTicks >= var10000.getExpiresAtTick()) {
               this.notice = null
            } else {
               var10000.setClickedAfter(true)
            }
         }
      }

      if (button == 1) {
         this.orbitDragButton = button
         return true
      } else if (super.mouseClicked(x, y, button)) {
         return true
      } else if (button != 0) {
         return false
      } else {
         val var6: AircraftLoadoutScreen.BaySliderRegion = this.baySliderRegion
         if (this.baySliderRegion != null) {
            val `$this$firstOrNull$iv`: AircraftLoadoutScreen.BaySliderRegion = if (this.baySliderRegion.contains(x, y)) var6 else null
            if (`$this$firstOrNull$iv` != null) {
               var var47: java.lang.String = this.notEditableReason()
               if (var47 != null) {
                  this.notify(var47, true)
                  return true
               }

               val var42: Int = `$this$firstOrNull$iv`.copiesFor(x)
               val cap: AircraftLoadoutZonePlanner.AffordableCap = this.baySliderCap(
                  `$this$firstOrNull$iv`.getMount(), `$this$firstOrNull$iv`.getStore(), `$this$firstOrNull$iv`.getMaxCopies()
               )
               if (cap.getMaxIndex() < 0) {
                  var var50: java.lang.String = cap.getBlockedReason()
                  if (var50 == null) {
                     var50 = "Cannot adjust ${`$this$firstOrNull$iv`.getMount().getName()}"
                  }

                  this.notify(var50, true)
                  return true
               }

               val var36: Int = cap.getMaxIndex() + 1
               val var40: Int = RangesKt.coerceAtMost(var42, var36)
               if (var42 > var36) {
                  var47 = this.bayCountRefusal(`$this$firstOrNull$iv`.getMount(), `$this$firstOrNull$iv`.getStore(), var42)
                  if (var47 == null) {
                     var47 = cap.getBlockedReason()
                     if (var47 == null) {
                        var47 = "Limit reached on ${`$this$firstOrNull$iv`.getMount().getName()}"
                     }
                  }

                  this.notify(var47, true)
               }

               this.activeBayDrag = AircraftLoadoutScreen.ActiveBayDrag(
                  `$this$firstOrNull$iv`.getMount(),
                  `$this$firstOrNull$iv`.getStore(),
                  `$this$firstOrNull$iv`.getMaxCopies(),
                  `$this$firstOrNull$iv`.getTrackX(),
                  `$this$firstOrNull$iv`.getTrackW(),
                  var40
               )
               this.publishHologramState()
               return true
            }
         }

         var var22: java.util.Iterator = this.sliderRegions.iterator()

         var var43: Any
         while (true) {
            if (var22.hasNext()) {
               val var28: Any = var22.next()
               if (!(var28 as AircraftLoadoutScreen.SliderRegion).contains(x, y)) {
                  continue
               }

               var43 = var28
               break
            }

            var43 = null
            break
         }

         val var16: AircraftLoadoutScreen.SliderRegion = var43 as AircraftLoadoutScreen.SliderRegion
         if (var43 as AircraftLoadoutScreen.SliderRegion != null) {
            var43 = this.notEditableReason()
            if (var43 != null) {
               this.notify((java.lang.String)var43, true)
               return true
            } else if (!var16.getOption().getCanAdjust()) {
               var var49: java.lang.String = var16.getOption().getBlockedReason()
               if (var49 == null) {
                  var49 = "Cannot adjust ${var16.getOption().getStore().getName()}"
               }

               this.notify(var49, true)
               return true
            } else {
               val var39: Int = var16.stepIndexFor(x)
               val capx: AircraftLoadoutZonePlanner.AffordableCap = this.zoneSliderCap(var16.getOption())
               if (capx.getMaxIndex() < 0) {
                  var var10001: java.lang.String = capx.getBlockedReason()
                  if (var10001 == null) {
                     var10001 = "Cannot change ${var16.getOption().getStore().getName()}"
                  }

                  this.notify(var10001, true)
                  return true
               } else {
                  val var30: Int = RangesKt.coerceAtMost(var39, capx.getMaxIndex())
                  if (var39 > capx.getMaxIndex()) {
                     var43 = this.stepRefusalReason(var16.getOption().getSteps().get(var39))
                     if (var43 == null) {
                        var43 = capx.getBlockedReason()
                        if (var43 == null) {
                           var43 = "Cannot fit that many ${var16.getOption().getStore().getName()}"
                        }
                     }

                     this.notify((java.lang.String)var43, true)
                  }

                  this.activeZoneDrag = AircraftLoadoutScreen.ActiveZoneDrag(
                     var16.getStoreId(), var16.getOption(), var16.getTrackX(), var16.getTrackW(), var30
                  )
                  this.publishHologramState()
                  return true
               }
            }
         } else {
            var22 = CollectionsKt.asReversedMutable(this.hits).iterator()

            while (true) {
               if (var22.hasNext()) {
                  val var29: Any = var22.next()
                  if (!(var29 as AircraftLoadoutScreen.Hit).contains(x, y)) {
                     continue
                  }

                  var43 = var29
                  break
               }

               var43 = null
               break
            }

            val var17: AircraftLoadoutScreen.Hit = var43 as AircraftLoadoutScreen.Hit
            if (var43 as AircraftLoadoutScreen.Hit != null) {
               var17.getAction().invoke()
               return true
            } else if (!this.isInsideUiPanel(x, y)) {
               this.orbitDragButton = button
               return true
            } else {
               return false
            }
         }
      }
   }

   public open fun mouseReleased(x: Double, y: Double, button: Int): Boolean {
      if (this.orbitDragButton != null) {
         if (this.orbitDragButton == button) {
            this.orbitDragButton = null
            return true
         }
      }

      if (button == 0) {
         val var6: AircraftLoadoutScreen.ActiveZoneDrag = this.activeZoneDrag
         if (this.activeZoneDrag != null) {
            this.activeZoneDrag = null
            val chosenStep: AircraftLoadoutZonePlanner.SliderStep = var6.getOption()
               .getSteps()
               .get(RangesKt.coerceIn(var6.getStepIndex(), 0, CollectionsKt.getLastIndex(var6.getOption().getSteps())))
            if (!(chosenStep.getChoices() == this.state.getSelections()) || !(chosenStep.getCounts() == this.state.getCounts())) {
               this.applySliderStep(chosenStep)
            }

            this.publishHologramState()
            return true
         }

         val var10: AircraftLoadoutScreen.ActiveBayDrag = this.activeBayDrag
         if (this.activeBayDrag != null) {
            this.activeBayDrag = null
            val var10000: Int = var10.getCopies()
            var var10001: Int = this.state.getCounts().get(var10.getMount().getId())
            if (var10001 == null) {
               var10001 = 1
            }

            label35: {
               if (var10001 is Int) {
                  if (var10000 == var10001.intValue()) {
                     break label35
                  }
               }

               this.setBayCount(var10.getMount(), var10.getCopies())
            }

            this.publishHologramState()
            return true
         }
      }

      return super.mouseReleased(x, y, button)
   }

   public open fun mouseDragged(x: Double, y: Double, button: Int, dx: Double, dy: Double): Boolean {
      if (button == 0) {
         val defaultYaw: AircraftLoadoutScreen.ActiveZoneDrag = this.activeZoneDrag
         if (this.activeZoneDrag != null) {
            val var25: Int = RangesKt.coerceIn(
               MathKt.roundToInt(
                  RangesKt.coerceIn((x - this.activeZoneDrag.getTrackX().toDouble()) / RangesKt.coerceAtLeast.toDouble()(defaultYaw.getTrackW(), 1), 0.0, 1.0)
                     * (double)(defaultYaw.getOption().getSteps().size() - 1)
               ),
               0,
               CollectionsKt.getLastIndex(defaultYaw.getOption().getSteps())
            )
            val var26: AircraftLoadoutZonePlanner.AffordableCap = this.zoneSliderCap(defaultYaw.getOption())
            if (var26.getMaxIndex() < 0) {
               var var31: java.lang.String = var26.getBlockedReason()
               if (var31 == null) {
                  var31 = "Cannot change ${defaultYaw.getOption().getStore().getName()}"
               }

               this.notify(var31, true)
               return true
            }

            val var27: Int = RangesKt.coerceAtMost(var25, var26.getMaxIndex())
            if (var25 > var26.getMaxIndex()) {
               var var30: java.lang.String = this.stepRefusalReason(defaultYaw.getOption().getSteps().get(var25))
               if (var30 == null) {
                  var30 = var26.getBlockedReason()
                  if (var30 == null) {
                     var30 = "Cannot fit that many ${defaultYaw.getOption().getStore().getName()}"
                  }
               }

               this.notify(var30, true)
            }

            if (var27 != defaultYaw.getStepIndex()) {
               defaultYaw.setStepIndex(var27)
               this.publishHologramState()
            }

            return true
         }

         val var21: AircraftLoadoutScreen.ActiveBayDrag = this.activeBayDrag
         if (this.activeBayDrag != null) {
            val requestedCopies: Int = RangesKt.coerceIn(
               1
                  + MathKt.roundToInt(
                     RangesKt.coerceIn((x - this.activeBayDrag.getTrackX().toDouble()) / RangesKt.coerceAtLeast.toDouble()(var21.getTrackW(), 1), 0.0, 1.0)
                        * (double)(var21.getMaxCopies() - 1)
                  ),
               1,
               var21.getMaxCopies()
            )
            val capx: AircraftLoadoutZonePlanner.AffordableCap = this.baySliderCap(var21.getMount(), var21.getStore(), var21.getMaxCopies())
            if (capx.getMaxIndex() < 0) {
               var var10001: java.lang.String = capx.getBlockedReason()
               if (var10001 == null) {
                  var10001 = "Cannot adjust ${var21.getMount().getName()}"
               }

               this.notify(var10001, true)
               return true
            }

            val maxAllowed: Int = capx.getMaxIndex() + 1
            val nextCopies: Int = RangesKt.coerceAtMost(requestedCopies, maxAllowed)
            if (requestedCopies > maxAllowed) {
               var var29: java.lang.String = this.bayCountRefusal(var21.getMount(), var21.getStore(), requestedCopies)
               if (var29 == null) {
                  var29 = capx.getBlockedReason()
                  if (var29 == null) {
                     var29 = "Limit reached on ${var21.getMount().getName()}"
                  }
               }

               this.notify(var29, true)
            }

            if (nextCopies != var21.getCopies()) {
               var21.setCopies(nextCopies)
               this.publishHologramState()
            }

            return true
         }
      }

      if (this.orbitDragButton != null) {
         if (this.orbitDragButton == button) {
            val var22: Float = if (this.isBombBayModeActive())
               42.0F
               else
               AircraftLoadoutFraming.INSTANCE.viewYawOffset(AircraftLoadoutFraming.WingView.FULL_AIRCRAFT)
            var var10000: AircraftLoadoutScreen.Orbit = this.orbit
            if (this.orbit == null) {
               var10000 = AircraftLoadoutScreen.Orbit(var22, if (this.cachedFit != null) this.cachedFit.getPitch() else 12.0F)
            }

            this.orbit = AircraftLoadoutScreen.Orbit(
               Mth.wrapDegrees(var10000.getYawOffset() + dx.toFloat() * 0.5F), RangesKt.coerceIn(var10000.getPitch() + dy.toFloat() * 0.5F, -60.0F, 85.0F)
            )
            return true
         }
      }

      return super.mouseDragged(x, y, button, dx, dy)
   }

   public open fun mouseScrolled(x: Double, y: Double, delta: Double): Boolean {
      if (this.zoneListBounds != null
         && x >= this.zoneListBounds[0]
         && x < this.zoneListBounds[0] + this.zoneListBounds[2]
         && y >= this.zoneListBounds[1]
         && y < this.zoneListBounds[1] + this.zoneListBounds[3]) {
         this.zoneScroll = RangesKt.coerceIn(this.zoneScroll + (if (delta > 0.0) -1 else 1), 0, this.zoneListBounds[4])
         return true
      } else if (!this.isInsideUiPanel(x, y) && delta != 0.0) {
         this.orbitZoom = RangesKt.coerceIn(this.orbitZoom * (if (delta > 0.0) 0.9 else 1.11), 0.45, 1.65)
         this.cachedFitKey = null
         return true
      } else {
         return super.mouseScrolled(x, y, delta)
      }
   }

   public open fun tick() {
      val vehicle: Int = this.screenTicks++
      if (this.notice != null) {
         val n: AircraftLoadoutScreen.Notice = this.notice
         if (this.screenTicks >= this.notice.getExpiresAtTick() && (!n.getError() || n.getClickedAfter())) {
            this.notice = null
         }
      }

      var var10000: LocalPlayer = Minecraft.getInstance().player
      val var2: Entity = if (var10000 != null) var10000.getVehicle() else null
      val var5: VehicleEntity = var2 as? VehicleEntity
      if ((var2 as? VehicleEntity) == null
         || !((var2 as? VehicleEntity).getUUID() == this.state.getVehicle())
         || (var2 as? VehicleEntity).isRemoved()
         || (var2 as? VehicleEntity).isWreck()) {
         this.onClose()
      } else if (AircraftLoadoutAccess.inMotion(var5)) {
         var10000 = Minecraft.getInstance().player
         if (var10000 != null) {
            var10000.displayClientMessage(Component.literal("Pylon menu inaccessible while vehicle is in motion") as Component, true)
         }

         this.onClose()
      } else {
         if (this.pending) {
            val var6: Int = this.pendingTicks++
            if (this.pendingTicks == 100) {
               AircraftArmamentClient.request$default(AircraftArmamentClient.INSTANCE, "OPEN", null, 2, null)
               this.notify("No answer from the server yet, asking again", false)
            } else if (this.pendingTicks >= 200) {
               this.pending = false
               this.pendingTicks = 0
               this.pendingPreviewSelections = null
               this.pendingPreviewCounts = null
               this.publishHologramState()
               this.notify("The server did not answer. The change may not have been applied.", true)
            }
         }

         if (this.nameInput != null) {
            this.nameInput.tick()
         }
      }
   }

   private fun resolveItem(id: ResourceLocation): Item {
      var var10000: Item = ForgeRegistries.ITEMS.getValue(id) as Item
      if (var10000 != null) {
         var10000 = if (!(var10000 == Items.AIR)) var10000 else null
         if (var10000 != null) {
            return var10000
         }
      }

      return Items.PAPER
   }

   private fun button(
      g: GuiGraphics,
      text: String,
      x: Int,
      y: Int,
      w: Int,
      mx: Int,
      my: Int,
      enabled: Boolean = true,
      textColor: Int = BUTTON_TEXT,
      h: Int = 20,
      disabledAction: (() -> Unit)? = null,
      action: () -> Unit
   ) {
      g.fill(x, y, x + w, y + h, if (x <= mx && mx < x + w && y <= my && my < y + h && enabled) -582590866 else -870899413)
      g.drawCenteredString(
         this.font, this.font.plainSubstrByWidth(text, w - 4), x + w / 2, y + (h - this.font.lineHeight + 1) / 2, if (enabled) textColor else -8945269
      )
      if (enabled) {
         this.hits.add(AircraftLoadoutScreen.Hit(x, y, w, h, action))
      } else if (disabledAction != null) {
         this.hits.add(AircraftLoadoutScreen.Hit(x, y, w, h, disabledAction))
      }
   }

   private fun zonePillButton(g: GuiGraphics, zone: LoadoutZone, x: Int, y: Int, w: Int, mx: Int, my: Int, hasMounts: Boolean, loadedCount: Int) {
      val active: Boolean = this.activeZone === zone && this.selectedMount == null && !this.presetsOpen && this.nameInput == null
      val over: Boolean = x <= mx && mx < x + w && y <= my && my < y + 20
      val accent: Int = if (zone === AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY) BOMB_BAY_CYAN else ZONE_AMBER
      val bg: Int = if (!hasMounts)
         -2012145632
         else
         (
            if (active)
               (if (zone === AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY) -435144156 else -432197092)
               else
               (
                  if (over)
                     (if (zone === AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY) -585678294 else -583909555)
                     else
                     (if (zone === AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY) -871486948 else -870899413)
               )
         )
      g.fill(
         x,
         y,
         x + w,
         y + 20,
         if (!hasMounts)
            1429422421
            else
            (if (active) accent else (if (zone === AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY) -1155349154 else (if (over) -863000646 else -2008786838)))
      )
      g.fill(x + 1, y + 1, x + w - 1, y + 19, bg)
      if (active) {
         g.fill(x + 1, y + 17, x + w - 1, y + 19, accent)
      }

      val label: java.lang.String = if (hasMounts && loadedCount > 0) "${zone.getLabel()} ($loadedCount)" else zone.getLabel()
      val textColor: Int = if (!hasMounts)
         -10063750
         else
         (
            if (active)
               (if (zone === AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY) BOMB_BAY_CYAN_BRIGHT else -7000)
               else
               (if (zone === AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY) -4458544 else BUTTON_TEXT)
         )
      g.drawCenteredString(this.font, this.font.plainSubstrByWidth(label, w - 6), x + w / 2, y + (20 - this.font.lineHeight + 1) / 2, textColor)
      if (hasMounts) {
         this.hits.add(AircraftLoadoutScreen.Hit(x, y, w, 20, AircraftLoadoutScreen::zonePillButton$lambda$75))
         if (over) {
            var var10000: java.lang.String
            switch (AircraftLoadoutScreen.WhenMappings.$EnumSwitchMapping$0[zone.ordinal()]) {
               case 1:
                  var10000 = "Open internal Bomb Bay munition sliders + live 3D hologram"
                  break
               case 2:
                  var10000 = "Open Wing pylon munition sliders (loads symmetrically)"
                  break
               case 3:
                  var10000 = "Open Fuselage & centerline munition sliders"
                  break
               default:
                  throw NoWhenBranchMatchedException()
            }

            this.nextHoverStatus = var10000
         }
      } else {
         this.hits.add(AircraftLoadoutScreen.Hit(x, y, w, 20, AircraftLoadoutScreen::zonePillButton$lambda$76))
         if (over) {
            val var18: Array<MutableComponent> = new MutableComponent[]{
               Component.literal("${zone.getLabel()} unavailable").withStyle(ChatFormatting.YELLOW), null
            }
            val var10003: java.lang.String = this.state.getDefinition().getName()
            val var10004: java.lang.String = zone.getLabel().toLowerCase(Locale.ROOT)
            var18[1] = Component.literal("$var10003 has no $var10004 stations.").withStyle(ChatFormatting.GRAY)
            this.hovered = CollectionsKt.listOf(var18)
         }
      }
   }

   private fun drawBorderedBox(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int, fill: Int, border: Int) {
      g.fill(x, y, x + w, y + h, border)
      g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill)
   }

   private fun inventoryPanel(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int) {
      g.fill(x, y, x + w, y + h, -13158601)
      g.fill(x + 1, y + 1, x + w - 1, y + h - 1, -11184811)
      g.fill(x + 1, y + 1, x + w - 2, y + h - 2, -1)
      g.fill(x + 3, y + 3, x + w - 3, y + h - 3, -3750202)
   }

   private fun inventorySlot(g: GuiGraphics, x: Int, y: Int, selected: Boolean) {
      g.fill(x, y, x + 18, y + 18, -1)
      g.fill(x, y, x + 17, y + 17, -13158601)
      g.fill(x + 1, y + 1, x + 17, y + 17, if (selected) -5728156 else -7631989)
   }

   private fun drawSlotOutline(g: GuiGraphics, x: Int, y: Int, size: Int, color: Int) {
      g.fill(RenderType.guiOverlay(), x, y, x + size, y + 1, color)
      g.fill(RenderType.guiOverlay(), x, y + size - 1, x + size, y + size, color)
      g.fill(RenderType.guiOverlay(), x, y, x + 1, y + size, color)
      g.fill(RenderType.guiOverlay(), x + size - 1, y, x + size, y + size, color)
   }

   private fun renderHotbar(g: GuiGraphics, bar: BarLayout, mx: Int, my: Int) {
      this.inventoryPanel(g, bar.getX(), bar.getY(), bar.getWidth(), bar.getHeight())
      var var10000: Int = bar.getDividerX()
      if (var10000 != null) {
         val slot: Int = var10000.intValue()
         g.fill(slot, bar.getY() + 4, slot + 1, bar.getY() + bar.getHeight() - 4, -11184811)
         g.fill(slot + 1, bar.getY() + 4, slot + 2, bar.getY() + bar.getHeight() - 4, -1)
      }

      var10000 = bar.getPrevArrowX()
      if (var10000 != null) {
         button$default(
            this,
            g,
            "<",
            var10000.intValue(),
            bar.getY() + 2,
            14,
            mx,
            my,
            bar.getPage() > 0,
            0,
            bar.getHeight() - 4,
            null,
            AircraftLoadoutScreen::renderHotbar$lambda$79$lambda$78,
            1280,
            null
         )
      }

      var10000 = bar.getNextArrowX()
      if (var10000 != null) {
         button$default(
            this,
            g,
            ">",
            var10000.intValue(),
            bar.getY() + 2,
            14,
            mx,
            my,
            bar.getPage() + 1 < bar.getPageCount(),
            0,
            bar.getHeight() - 4,
            null,
            AircraftLoadoutScreen::renderHotbar$lambda$81$lambda$80,
            1280,
            null
         )
      }

      for (AircraftLoadoutHotbar.PositionedSlot placed : bar.getSlots()) {
         val var17: AircraftLoadoutHotbar.Slot = placed.getSlot()
         val var20: Boolean = this.selectedMount == var17.getMount().getId()
         val inActiveZone: Boolean = this.activeZone != null && AircraftLoadoutZonePlanner.INSTANCE.zoneOf(var17.getMount()) === this.activeZone
         val var28: Boolean = mx < placed.getX() + placed.getSize() && placed.getX() <= mx && my < placed.getY() + placed.getSize() && placed.getY() <= my
         this.inventorySlot(g, placed.getX(), placed.getY(), var20)
         if (var17.getStore() != null && var17.getIconItem() != null) {
            val var23: ItemStack = ItemStack(this.resolveItem(var17.getIconItem()) as ItemLike)
            g.renderItem(var23, placed.getX() + 1, placed.getY() + 1)
            g.renderItemDecorations(this.font, var23, placed.getX() + 1, placed.getY() + 1, var17.getBadgeText())
         } else {
            val var22: java.lang.String = var17.getStation().getBadgeLabel()
            g.drawString(
               this.font,
               var22,
               placed.getX() + (placed.getSize() - this.font.width(var22)) / 2,
               placed.getY() + (placed.getSize() - this.font.lineHeight) / 2 + 1,
               -11250604,
               false
            )
         }

         if (var20) {
            this.drawSlotOutline(g, placed.getX(), placed.getY(), placed.getSize(), -10133)
            this.drawSlotOutline(g, placed.getX() + 1, placed.getY() + 1, placed.getSize() - 2, -1426063361)
         } else if (inActiveZone) {
            val var24: Int = if (this.activeZone === AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY) -1153909256 else -1998408083
            this.drawSlotOutline(g, placed.getX(), placed.getY(), placed.getSize(), var24)
         }

         if (var28) {
            g.fill(
               RenderType.guiOverlay(),
               placed.getX() + 1,
               placed.getY() + 1,
               placed.getX() + placed.getSize() - 1,
               placed.getY() + placed.getSize() - 1,
               1627389951
            )
            val var25: java.lang.String = if (var17.getStation().getInternal())
               "${var17.getMount().getName()} · Internal Bay"
               else
               "Station #${var17.getStation().getNumber()} · ${var17.getMount().getName()}"
            val lines: ArrayList = ArrayList()
            lines.add(Component.literal(var25))
            if (var17.getStore() == null) {
               lines.add(Component.literal("Empty").withStyle(ChatFormatting.GRAY))
            } else {
               lines.add(Component.literal(AircraftLoadoutHotbar.INSTANCE.summaryLine(var17)).withStyle(ChatFormatting.GREEN))
               lines.add(
                  Component.literal(
                        if (var17.getMount().getPositions().size() == 2 && !var17.getStore().getOneSided())
                           "${MathKt.roundToInt(var17.getMassKg())} kg per pylon · ${MathKt.roundToInt(var17.getMassKg() * 2.toDouble())} kg pair"
                           else
                           "${MathKt.roundToInt(var17.getMassKg())} kg"
                     )
                     .withStyle(ChatFormatting.AQUA)
               )
               if (var17.getStore().getCategory() == "GUN_POD") {
                  var10000 = var17.getStore().getCapacity()
                  if ((var10000 ?: 0) > 1) {
                     lines.add(Component.literal("${var17.getStore().getCapacity()} rounds · reloads from aircraft inventory").withStyle(ChatFormatting.GRAY))
                  }
               }

               var10000 = this.state.getFired().get(var17.getMount().getId())
               val expended: Int = (var10000 ?: 0).toInt()
               if (expended > 0) {
                  lines.add(Component.literal("$expended expended · refits full on edit").withStyle(ChatFormatting.YELLOW))
               }
            }

            lines.add(
               Component.literal(
                     if (var17.getSupportsSingleWingShift())
                        "Click to edit this pylon · Shift+Click: single wing"
                        else
                        "Click to edit this station individually"
                  )
                  .withStyle(ChatFormatting.DARK_GRAY)
            )
            this.hovered = lines
            this.nextHoverStatus = if (var17.getStation().getInternal())
               "${var17.getMount().getName()}: ${AircraftLoadoutHotbar.INSTANCE.summaryLine(var17)}"
               else
               "Station #${var17.getStation().getNumber()}: ${AircraftLoadoutHotbar.INSTANCE.summaryLine(var17)}"
         }

         this.hits
            .add(AircraftLoadoutScreen.Hit(placed.getX(), placed.getY(), placed.getSize(), placed.getSize(), AircraftLoadoutScreen::renderHotbar$lambda$82))
      }
   }

   private fun renderZoneDrawer(g: GuiGraphics, zone: LoadoutZone, barLayout: BarLayout?, mx: Int, my: Int): Int {
      val isBay: Boolean = zone === AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY
      val accent: Int = if (zone === AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY) BOMB_BAY_CYAN else ZONE_AMBER
      val drawerX: Int = 8
      val drawerW: Int = RangesKt.coerceAtMost(Math.min(246, Math.max(188, (int)(this.width.toDouble() * 0.44))), this.width - 16)
      val drawerH: Int = RangesKt.coerceAtLeast((if (barLayout != null) barLayout.getY() - 6 else this.height - 18) - 54, 120)
      this.uiPanelBounds.add(new int[]{8, 54, drawerW, drawerH})
      this.drawBorderedBox(g, 8, 54, drawerW, drawerH, -502393311, if (isBay) -870136482 else -1148554680)
      var var66: Int = 54 + 1
      g.fill(8 + 1, 54 + 1, 8 + drawerW - 1, 54 + 1 + 21, if (isBay) -871550178 else -870636496)
      val var71: java.util.List = AircraftLoadoutZonePlanner.INSTANCE.mountsInZone(this.state.getDefinition(), zone)
      val zoneMass: Int = MathKt.roundToInt(AircraftLoadoutZonePlanner.INSTANCE.zoneMassKg(this.state, zone))
      var var10000: java.lang.String
      if (isBay) {
         var10000 = if (var71.size() == 1) "bay" else "bays"
      } else {
         val headerTitle: java.lang.Iterable = var71
         var clearRes: Int = 0

         for (Object clearRefused : headerTitle) {
            clearRes += (clearRefused as AircraftMountView).getPositions().size()
         }

         var10000 = if (clearRes == 1) "station" else "stations"
      }

      val var157: Int
      if (isBay) {
         var157 = var71.size()
      } else {
         val var72: java.lang.Iterable = var71
         var var74: Int = 0

         for (Object var78 : var72) {
            var74 += (var78 as AircraftMountView).getPositions().size()
         }

         var157 = var74
      }

      val var73: java.lang.String = zone.getLabel()
      g.drawString(this.font, var73, 8 + 7, var66 + 6, if (isBay) BOMB_BAY_CYAN_BRIGHT else ZONE_AMBER, true)
      val var75: AircraftLoadoutZonePlanner.ClearZoneResult = AircraftLoadoutZonePlanner.planClearZone$default(
         AircraftLoadoutZonePlanner.INSTANCE, this.state, zone, null, 4, null
      )
      val var77: AircraftLoadoutZonePlanner.ClearZoneResult.Planned = var75 as? AircraftLoadoutZonePlanner.ClearZoneResult.Planned
      val var79: AircraftLoadoutZonePlanner.ClearZoneResult.Refused = var75 as? AircraftLoadoutZonePlanner.ClearZoneResult.Refused
      val var81: AircraftLoadoutScreen.Quote = if (var77 != null) this.quote(var77.getChoices(), var77.getCounts()) else null
      var var159: java.util.List = if (var77 != null) var77.getOutsideChanges() else null
      if (var159 == null) {
         var159 = CollectionsKt.emptyList()
      }

      val clearLabel: java.lang.String = if (!var159.isEmpty()) "Clear +${var159.size()}" else "Clear"
      val var84: java.lang.String = "$var157 $var10000 · $zoneMass kg"
      val clearW: Int = Math.max(36, this.font.width(clearLabel) + 8)
      val closeX: Int = 8 + drawerW - 16 - 4
      val clearX: Int = 8 + drawerW - 16 - 4 - clearW - 3
      val subX: Int = 8 + 11 + this.font.width(var73)
      val subAvail: Int = clearX - subX - 4
      if (clearX - subX - 4 > 24) {
         g.drawString(this.font, this.font.plainSubstrByWidth(var84, subAvail), subX, var66 + 6, -6310968, false)
      }

      button$default(
         this,
         g,
         clearLabel,
         clearX,
         var66 + 3,
         clearW,
         mx,
         my,
         this.editable() && var77 != null && var81 != null && var81.getAffordable(),
         0,
         15,
         AircraftLoadoutScreen::renderZoneDrawer$lambda$88,
         AircraftLoadoutScreen::renderZoneDrawer$lambda$90,
         256,
         null
      )
      if (clearX <= mx && mx < clearX + clearW && my < var66 + 18 && var66 + 3 <= my) {
         if (var77 != null && var81 != null) {
            val var10001: java.util.Collection = CollectionsKt.listOf(Component.literal("Clear all ${zone.getLabel()} munitions"))
            val var86: java.lang.Iterable = var159
            val shownTab: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var159, 10))

            for (Object item$iv$iv : var86) {
               shownTab.add(Component.literal((tabStores as AircraftLoadoutZonePlanner.OutsideChange).describe()).withStyle(ChatFormatting.AQUA))
            }

            this.hovered = CollectionsKt.plus(CollectionsKt.plus(var10001, shownTab as java.util.List), this.quoteLines(var81))
            this.nextHoverStatus = this.quoteStatus(var81)
         } else if (var79 != null) {
            this.hovered = CollectionsKt.listOf(
               new MutableComponent[]{
                  Component.literal("Cannot clear ${zone.getLabel()}").withStyle(ChatFormatting.RED),
                  Component.literal(var79.getReason()).withStyle(ChatFormatting.RED)
               }
            )
            this.nextHoverStatus = var79.getReason()
         } else {
            this.hovered = CollectionsKt.listOf(Component.literal("${zone.getLabel()} already empty").withStyle(ChatFormatting.GRAY))
         }
      }

      button$default(this, g, "×", closeX, var66 + 3, 16, mx, my, true, 0, 15, null, AircraftLoadoutScreen::renderZoneDrawer$lambda$92, 1280, null)
      var66 = var66 + 22
      if (isBay) {
         g.fill(8 + 1, var66, 8 + drawerW - 1, var66 + 13, -1727386085)
         g.drawString(
            this.font, this.font.plainSubstrByWidth("● Green X-Ray Bomb Bay · Drag aircraft · Scroll zoom", drawerW - 12), 8 + 6, var66 + 3, -7934036, false
         )
         var66 += 14
      }

      val var87: java.util.List = this.zoneOptions(zone)
      val loadedStore: java.lang.Iterable = var87
      val var94: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var87, 10))

      for (Object item$iv$iv : $this$map$iv) {
         var94.add((var109 as AircraftLoadoutZonePlanner.SliderOption).getStore())
      }

      val var88: java.util.List = var94 as java.util.List
      val var99: java.util.Iterator = var87.iterator()

      while (true) {
         if (var99.hasNext()) {
            val var104: Any = var99.next()
            if ((var104 as AircraftLoadoutZonePlanner.SliderOption).getCurrentTotal() <= 0) {
               continue
            }

            var10000 = (java.lang.String)var104
            break
         }

         var10000 = null
         break
      }

      val var91: AircraftLoadoutTab = AircraftLoadoutTab.Companion
         .choose(
            var88,
            this.zoneTab,
            if (var10000 as AircraftLoadoutZonePlanner.SliderOption != null) (var10000 as AircraftLoadoutZonePlanner.SliderOption).getStore() else null
         )
      val var93: java.util.List = AircraftLoadoutTab.Companion.present(var88)
      if (!var93.isEmpty()) {
         var66 = var66 + 3
         var var96: Int = 8 + 6
         val var100: Int = 8 + drawerW - 6

         for (AircraftLoadoutTab t : presentTabs) {
            val var115: Int = this.font.width(var111.getLabel()) + 10
            if (var96 + var115 > var100 && var96 > drawerX + 6) {
               var66 += 16
               var96 = drawerX + 6
            }

            val var119: Boolean = var111 === var91
            g.fill(
               var96,
               var66,
               var96 + var115,
               var66 + 14,
               if (var111 === var91)
                  (if (isBay) -300400037 else -298044896)
                  else
                  (if (var96 <= mx && mx < var96 + var115 && var66 <= my && my < var66 + 14) -584632249 else -1156177877)
            )
            if (var119) {
               g.fill(var96, var66 + 14 - 2, var96 + var115, var66 + 14, accent)
            }

            g.drawCenteredString(this.font, var111.getLabel(), var96 + var115 / 2, var66 + 3, if (var119) -1 else -4667692)
            if (!var119) {
               this.hits.add(AircraftLoadoutScreen.Hit(var96, var66, var115, 14, AircraftLoadoutScreen::renderZoneDrawer$lambda$95))
            }

            var96 += var115 + 2
         }

         var66 = var66 + 17
      }

      val var101: java.lang.Iterable = var87
      val `destination$iv$ivx`: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filter$iv) {
         if ((var131 as AircraftLoadoutZonePlanner.SliderOption).getTab() === var91) {
            `destination$iv$ivx`.add(var131)
         }
      }

      val var97: java.util.List = `destination$iv$ivx` as java.util.List
      val `$this$map$ivx`: java.lang.Iterable = `destination$iv$ivx` as java.util.List
      val `destination$iv$ivxx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`destination$iv$ivx` as java.util.List, 10))

      for (Object item$iv$iv : $this$map$ivx) {
         `destination$iv$ivxx`.add((var135 as AircraftLoadoutZonePlanner.SliderOption).getStore())
      }

      val var108: java.util.List = AircraftTargetingSubTab.Companion.present(`destination$iv$ivxx` as MutableList<AircraftStoreView>)
      val var113: AircraftTargetingSubTab = AircraftTargetingSubTab.Companion.choose$default(
         AircraftTargetingSubTab.Companion, `destination$iv$ivxx` as java.util.List, this.zoneSubTab, null, 4, null
      )
      if (!var108.isEmpty()) {
         g.fill(drawerX + 5, var66, drawerX + drawerW - 5, var66 + 1, 1146515589)
         var66 = var66 + 3
         var var117: Int = drawerX + 6
         val var122: Int = drawerX + drawerW - 6

         for (AircraftTargetingSubTab st : presentSubTabs) {
            val var136: Int = this.font.width(var133.getLabel()) + 10
            if (var117 + var136 > var122 && var117 > drawerX + 6) {
               var66 += 15
               var117 = drawerX + 6
            }

            val activex: Boolean = var133 === var113
            this.drawBorderedBox(
               g,
               var117,
               var66,
               var136,
               13,
               if (var133 === var113) -300406728 else (if (var117 <= mx && mx < var117 + var136 && var66 <= my && my < var66 + 13) -870437829 else -1441785564),
               if (var133 === var113)
                  var133.getAccentColor()
                  else
                  (if (var117 <= mx && mx < var117 + var136 && var66 <= my && my < var66 + 13) -1719955292 else 1429949532)
            )
            g.drawCenteredString(this.font, var133.getLabel(), var117 + var136 / 2, var66 + 2, if (activex) var133.getAccentColor() else -3615520)
            if (!activex) {
               this.hits.add(AircraftLoadoutScreen.Hit(var117, var66, var136, 13, AircraftLoadoutScreen::renderZoneDrawer$lambda$98))
            }

            var117 += var136 + 2
         }

         var66 = var66 + 17
      }

      g.fill(drawerX + 4, var66, drawerX + drawerW - 4, var66 + 1, 1432386964)
      var66 = var66 + 4
      val `$this$filter$ivx`: java.lang.Iterable = var97
      val `destination$iv$ivxxx`: java.util.Collection = ArrayList()

      for (Object element$iv$ivx : $this$filter$ivx) {
         if (AircraftTargetingSubTab.Companion.matches((`element$iv$ivx` as AircraftLoadoutZonePlanner.SliderOption).getStore(), var113)) {
            `destination$iv$ivxxx`.add(`element$iv$ivx`)
         }
      }

      val var118: java.util.List = CollectionsKt.sortedWith(
         `destination$iv$ivxxx` as java.util.List,
         new AircraftLoadoutScreen$renderZoneDrawer$$inlined$thenBy$1(new AircraftLoadoutScreen$renderZoneDrawer$$inlined$compareByDescending$1())
      )
      val var125: Int = var66
      val var134: Int = RangesKt.coerceAtLeast(54 + drawerH - 5 - var66, 34)
      val var138: Int = 37
      val var142: Int = RangesKt.coerceAtLeast((var134 + 3) / 37, 1)
      val var145: Int = RangesKt.coerceAtLeast(var118.size() - var142, 0)
      this.zoneScroll = RangesKt.coerceIn(this.zoneScroll, 0, var145)
      this.zoneListBounds = new int[]{drawerX, var66, drawerW, var134, var145}
      val var148: Boolean = var145 > 0
      val var150: Int = drawerW - 12 - (if (var145 > 0) 8 else 0)
      val var151: Int = drawerX + 6
      if (var118.isEmpty()) {
         g.drawCenteredString(this.font, "No munitions in this filter", drawerX + drawerW / 2, var66 + 14, -7562584)
      } else {
         val sbY: java.lang.Iterable = CollectionsKt.take(CollectionsKt.drop(var118, this.zoneScroll), var142)
         var thumbH: Int = 0

         for (Object item$iv : $this$forEachIndexed$iv) {
            val var58: Int = thumbH++
            if (var58 < 0) {
               CollectionsKt.throwIndexOverflow()
            }

            this.renderSliderRow(g, zone, `item$iv` as AircraftLoadoutZonePlanner.SliderOption, var151, var125 + var58 * var138, var150, mx, my)
         }
      }

      if (var148) {
         val var152: Int = drawerX + drawerW - 10
         g.fill(drawerX + drawerW - 10, var125, drawerX + drawerW - 10 + 5, var125 + var134, -2012737512)
         val var153: Int = Math.max(14, MathKt.roundToInt(var134.toDouble() * var142.toDouble() / var118.size().toDouble()))
         val var154: Int = var125 + MathKt.roundToInt((var134 - var153).toDouble() * this.zoneScroll.toDouble() / var145.toDouble())
         g.fill(var152 + 1, var154, var152 + 4, var154 + var153, if (isBay) BOMB_BAY_CYAN else ZONE_AMBER)
      }

      return drawerX + drawerW
   }

   private fun renderSliderRow(g: GuiGraphics, zone: LoadoutZone, option: SliderOption, x: Int, y: Int, w: Int, mx: Int, my: Int) {
      val isBay: Boolean = zone === AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY
      val var10000: AircraftLoadoutScreen.ActiveZoneDrag
      if (this.activeZoneDrag != null) {
         val activeStep: AircraftLoadoutScreen.ActiveZoneDrag = this.activeZoneDrag
         var10000 = if (this.activeZoneDrag.getStoreId() == option.getStore().getId()) activeStep else null
      } else {
         var10000 = null
      }

      val activeIdx: Int = if (var10000 != null) var10000.getStepIndex() else option.getCurrentStepIndex()
      val var52: AircraftLoadoutZonePlanner.SliderStep = option.getSteps().get(RangesKt.coerceIn(activeIdx, 0, CollectionsKt.getLastIndex(option.getSteps())))
      val displayTotal: Int = var52.getTotal()
      val var53: Boolean = x <= mx && mx < x + w && y <= my && my < y + 34
      if (x <= mx && mx < x + w && y <= my && my < y + 34 || var10000 != null) {
         this.hoveredSliderStoreId = option.getStore().getId()
         this.hoveredSliderMounts = var52.getAffectedMounts()
      }

      this.drawBorderedBox(
         g,
         x,
         y,
         w,
         34,
         if (var10000 != null) -585487040 else (if (displayTotal > 0) (if (isBay) -871485923 else -871160288) else (if (var53) -870767309 else -1441719772)),
         if (var10000 != null) -10133 else (if (displayTotal > 0) (if (isBay) -870136482 else -1152721280) else (if (var53) -1434806610 else 1714109002))
      )
      g.renderItem(ItemStack(this.resolveItem(AircraftLoadoutHotbar.INSTANCE.resolveIconItem(option.getStore())) as ItemLike), x + 3, y + 2)
      val countText: java.lang.String = "$displayTotal / ${option.getMaxTotal()}"
      val countW: Int = this.font.width(countText)
      g.drawString(
         this.font,
         countText,
         x + w - countW - 5,
         y + 5,
         if (var10000 != null) -8090 else (if (displayTotal > 0) OCCUPIED_STATION_TEXT else (if (option.getMaxTotal() == 0) -9734267 else -6641482)),
         false
      )
      val schemeLabel: java.lang.String = option.getSubTab().getLabel()
      val schemeW: Int = this.font.width(schemeLabel) + 6
      val schemeX: Int = x + w - countW - schemeW - 9
      val nameX: Int = x + 22
      val nameMaxW: Int = RangesKt.coerceAtLeast(schemeX - (x + 22) - 4, 24)
      if (schemeX > nameX + 28) {
         g.fill(schemeX, y + 3, schemeX + schemeW, y + 14, -1442048736)
         g.drawString(this.font, schemeLabel, schemeX + 3, y + 5, option.getSubTab().getAccentColor(), false)
      }

      g.drawString(
         this.font, this.font.plainSubstrByWidth(option.getStore().getName(), nameMaxW), nameX, y + 5, if (displayTotal <= 0 && !var53) -3089691 else -1, false
      )
      val ctrlY: Int = y + 19
      val minusX: Int = x + 4
      val plusX: Int = x + w - 14 - 4
      val trackX: Int = minusX + 14 + 5
      val trackW: Int = RangesKt.coerceAtLeast(plusX - 5 - (minusX + 14 + 5), 28)
      if (!option.getCanAdjust()) {
         var var80: java.lang.String = option.getBlockedReason()
         if (var80 == null) {
            var80 = "Cannot adjust ${option.getStore().getName()}"
         }

         g.drawCenteredString(this.font, this.font.plainSubstrByWidth(var80, w - 12), x + w / 2, ctrlY + 2, -8681064)
         this.hits.add(AircraftLoadoutScreen.Hit(x, ctrlY, w, 12, AircraftLoadoutScreen::renderSliderRow$lambda$104))
      } else {
         val var54: Int = RangesKt.coerceAtLeast(option.getCurrentStepIndex() - 1, 0)
         val q: Int = RangesKt.coerceAtMost(option.getCurrentStepIndex() + 1, CollectionsKt.getLastIndex(option.getSteps()))
         val ammo: AircraftLoadoutZonePlanner.SliderStep = option.getSteps().get(var54)
         val lines: AircraftLoadoutZonePlanner.SliderStep = option.getSteps().get(q)
         val prevQuote: AircraftLoadoutScreen.Quote = if (var54 != option.getCurrentStepIndex()) this.quote(ammo.getChoices(), ammo.getCounts()) else null
         val `$this$map$iv`: AircraftLoadoutScreen.Quote = if (q != option.getCurrentStepIndex()) this.quote(lines.getChoices(), lines.getCounts()) else null
         val `$i$f$map`: Boolean = this.editable() && option.getCurrentStepIndex() > 0 && prevQuote != null && prevQuote.getAffordable()
         val `$this$mapTo$iv$iv`: Boolean = this.editable()
            && option.getCurrentStepIndex() < CollectionsKt.getLastIndex(option.getSteps())
            && `$this$map$iv` != null
            && `$this$map$iv`.getAffordable()
         button$default(
            this,
            g,
            "−",
            minusX,
            ctrlY,
            14,
            mx,
            my,
            `$i$f$map`,
            0,
            12,
            AircraftLoadoutScreen::renderSliderRow$lambda$106,
            AircraftLoadoutScreen::renderSliderRow$lambda$107,
            256,
            null
         )
         button$default(
            this,
            g,
            "+",
            plusX,
            ctrlY,
            14,
            mx,
            my,
            `$this$mapTo$iv$iv`,
            0,
            12,
            AircraftLoadoutScreen::renderSliderRow$lambda$109,
            AircraftLoadoutScreen::renderSliderRow$lambda$110,
            256,
            null
         )
         val `destination$iv$iv`: AircraftLoadoutZonePlanner.AffordableCap = this.zoneSliderCap(option)
         val `$i$f$mapTo`: Int = RangesKt.coerceAtLeast(`destination$iv$iv`.getMaxIndex(), 0)
         val grooveY: Int = ctrlY + 4
         val `item$iv$iv`: Int = 4
         g.fill(trackX, grooveY, trackX + trackW, grooveY + 4, -16183272)
         if (`destination$iv$iv`.getMaxIndex() < CollectionsKt.getLastIndex(option.getSteps()) && option.getSteps().size() > 1) {
            g.fill(
               if (`destination$iv$iv`.getMaxIndex() < 0)
                  trackX
                  else
                  trackX + MathKt.roundToInt(trackW.toDouble() * (double)`$i$f$mapTo` / CollectionsKt.getLastIndex.toDouble()(option.getSteps())),
               grooveY,
               trackX + trackW,
               grooveY + 4,
               -2006246115
            )
         }

         val fillW: Int = MathKt.roundToInt(
            trackW.toDouble() * (if (option.getSteps().size() <= 1) 0.0 else activeIdx.toDouble() / CollectionsKt.getLastIndex.toDouble()(option.getSteps()))
         )
         if (fillW > 0) {
            g.fill(trackX, grooveY, trackX + fillW, grooveY + 4, if (var10000 != null) -10133 else (if (isBay) -14498466 else -13315175))
         }

         var var73: Int = option.getSteps().size()
         if (3 <= var73 && var73 < 15) {
            var73 = 1

            for (int overTrack = CollectionsKt.getLastIndex(option.getSteps()); i < overTrack; i++) {
               val knobColor: Int = trackX + MathKt.roundToInt(trackW.toDouble() * var73.toDouble() / CollectionsKt.getLastIndex.toDouble()(option.getSteps()))
               g.fill(knobColor, grooveY - 1, knobColor + 1, grooveY + `item$iv$iv` + 1, 1430741109)
            }
         }

         var73 = trackX + fillW
         val var79: Int = if (var10000 != null)
            -1
            else
            (
               if (mx < trackX + trackW + 3 && trackX - 3 <= mx && my < ctrlY + 12 + 2 && ctrlY - 2 <= my)
                  -6769
                  else
                  (if (displayTotal > 0) (if (isBay) BOMB_BAY_CYAN_BRIGHT else -5770288) else -6311228)
            )
         g.fill(var73 - 3, ctrlY + 1, var73 + 3, ctrlY + 12 - 1, -16117221)
         g.fill(var73 - 2, ctrlY + 2, var73 + 2, ctrlY + 12 - 2, var79)
         this.sliderRegions.add(AircraftLoadoutScreen.SliderRegion(option.getStore().getId(), option, trackX, ctrlY, trackW, 12))
         if (minusX <= mx && mx < minusX + 14 && ctrlY <= my && my < ctrlY + 12 && prevQuote != null) {
            this.hovered = CollectionsKt.plus(
               CollectionsKt.listOf(Component.literal("Decrease ${option.getStore().getName()} to ${ammo.getTotal()}")), this.quoteLines(prevQuote)
            )
            this.nextHoverStatus = this.quoteStatus(prevQuote)
            return
         }

         if (plusX <= mx && mx < plusX + 14 && ctrlY <= my && my < ctrlY + 12 && `$this$map$iv` != null) {
            this.hovered = CollectionsKt.plus(
               CollectionsKt.listOf(Component.literal("Increase ${option.getStore().getName()} to ${lines.getTotal()}")), this.quoteLines(`$this$map$iv`)
            )
            this.nextHoverStatus = this.quoteStatus(`$this$map$iv`)
            return
         }
      }

      if (var53) {
         var var82: AircraftLoadoutZonePlanner.SliderStep
         if (var10000 != null) {
            var82 = var52
         } else {
            var82 = CollectionsKt.getOrNull(
               option.getSteps(), RangesKt.coerceAtMost(option.getCurrentStepIndex() + 1, CollectionsKt.getLastIndex(option.getSteps()))
            ) as AircraftLoadoutZonePlanner.SliderStep
            if (var82 == null) {
               var82 = var52
            }
         }

         val var56: AircraftLoadoutScreen.Quote = this.quote(var82.getChoices(), var82.getCounts())
         val var57: java.lang.String = this.ammoOf(option.getStore().getId())
         val var58: ArrayList = ArrayList()
         var58.add(Component.literal(option.getStore().getName()))
         var58.add(Component.literal("${option.getStore().getCategoryLabel()} · ${option.getSubTab().getLabel()}").withStyle(ChatFormatting.GREEN))
         var58.add(Component.literal(AircraftGuidanceLabels.INSTANCE.description(option.getStore().getGuidanceMode())).withStyle(ChatFormatting.GREEN))
         var58.add(
            Component.literal("${MathKt.roundToInt(option.getPerUnitMassKg())} kg each · loaded $displayTotal / ${option.getMaxTotal()} in ${zone.getLabel()}")
               .withStyle(ChatFormatting.AQUA)
         )
         val var83: java.lang.String = option.getBlockedReason()
         if (var83 != null) {
            var58.add(Component.literal(var83).withStyle(ChatFormatting.RED))
         }

         val var85: java.lang.String = option.getLimitReason()
         if (var85 != null) {
            var58.add(Component.literal("Limit: $var85").withStyle(ChatFormatting.YELLOW))
         }

         CollectionsKt.addAll(var58, this.helmetLines(option.getStore()))
         val var59: java.util.Collection = var58
         val var60: java.lang.Iterable = this.performanceLines(option.getStore())
         val var67: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var60, 10))

         for (Object item$iv$ivx : $this$map$iv) {
            var67.add(
               (`item$iv$ivx` as AircraftStorePerformanceText.Line)
                  .component()
                  .copy()
                  .withStyle(if ((`item$iv$ivx` as AircraftStorePerformanceText.Line).getKnown()) ChatFormatting.AQUA else ChatFormatting.GRAY)
            )
         }

         CollectionsKt.addAll(var59, var67 as java.util.List)
         if (var57 != null) {
            var58.add(Component.literal("Inventory: ${this.owned(var57)} × ${this.ammoName(var57)}").withStyle(ChatFormatting.GRAY))
         } else if (option.getStore().getCategory() == "GUN_POD"
            || option.getStore().getCategory() == "ROCKET_POD"
            || option.getStore().getCategory() == "MISSILE_LAUNCHER") {
            var58.add(Component.literal("Pod ammunition reloads from the aircraft inventory").withStyle(ChatFormatting.GRAY))
         }

         if (var10000 != null) {
            CollectionsKt.addAll(var58, this.quoteLines(var56))
            this.nextHoverStatus = "Release to set ${option.getStore().getName()}: $displayTotal · ${this.quoteStatus(var56)}"
         } else {
            if (option.getCanAdjust()) {
               var58.add(Component.literal("Drag slider or click − / + to adjust").withStyle(ChatFormatting.DARK_GRAY))
            }

            this.nextHoverStatus = "${option.getStore().getName()} (${option.getSubTab().getLabel()}): $displayTotal / ${option.getMaxTotal()}"
         }

         this.hovered = var58
      }
   }

   public open fun render(g: GuiGraphics, mx: Int, my: Int, partial: Float) {
      this.hits.clear()
      this.uiPanelBounds.clear()
      this.sliderRegions.clear()
      this.baySliderRegion = null
      this.zoneListBounds = null
      this.hovered = null
      this.hoveredSliderStoreId = null
      this.hoveredSliderMounts = SetsKt.emptySet()
      this.frameFitted = null
      this.frameExempt = null
      this.frameOwned.clear()
      this.hoverStatus = this.nextHoverStatus
      this.nextHoverStatus = null
      val hasFuselage: LocalPlayer = Minecraft.getInstance().player
      val hasWings: Entity = if (hasFuselage != null) hasFuselage.getVehicle() else null
      val wingMass: VehicleEntity = hasWings as? VehicleEntity
      if ((hasWings as? VehicleEntity) != null) {
         val var116: AircraftLoadoutHotbar.WingMass = AircraftLoadoutHotbar.INSTANCE.wingMass(this.state)
         val var117: Boolean = AircraftLoadoutZonePlanner.INSTANCE.hasZone(this.state.getDefinition(), AircraftLoadoutZonePlanner.LoadoutZone.WINGS)
         val var118: Boolean = AircraftLoadoutZonePlanner.INSTANCE.hasZone(this.state.getDefinition(), AircraftLoadoutZonePlanner.LoadoutZone.FUSELAGE)
         val hasBombBay: Boolean = AircraftLoadoutZonePlanner.INSTANCE.hasZone(this.state.getDefinition(), AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY)
         this.uiPanelBounds.add(new int[]{0, 0, this.width, 48})
         g.fill(0, 0, this.width, 48, -1257236189)
         g.fill(0, 47, this.width, 48, 1715164523)
         g.drawString(this.font, this.state.getDefinition().getName(), 10, 7, ZONE_AMBER)
         val var119: Int = 10 + this.font.width(this.state.getDefinition().getName())
         val var120: Double = AircraftArmamentSnapshot.payloadKg$default(this.state, null, null, 3, null)
         val maxPayloadKg: Double = this.state.getDefinition().getMaxPayloadKg()
         val weight: java.lang.String = if (maxPayloadKg > 0.0)
            "Payload: ${MathKt.roundToInt(var120)} / ${MathKt.roundToInt(maxPayloadKg)} kg"
            else
            "Payload: ${MathKt.roundToInt(var120)} kg"
         val overMax: Boolean = maxPayloadKg > 0.0 && var120 > maxPayloadKg + 1.0E-6
         val weightX: Int = this.width - this.font.width(weight) - 10
         g.drawString(this.font, weight, weightX, 7, if (overMax) -43691 else -1)
         val sideStatus: AircraftLoadoutRules.SideMassStatus = AircraftArmamentSnapshot.sideMassStatus$default(this.state, null, null, 3, null)
         if (var116.getShowBalance() || sideStatus != null) {
            val var124: java.lang.String = "L: ${MathKt.roundToInt(if (sideStatus != null) sideStatus.getLeftKg() else var116.getLeftKg())} kg | R: ${MathKt.roundToInt(
               if (sideStatus != null) sideStatus.getRightKg() else var116.getRightKg()
            )} kg"
            val resetW: Int = weightX - this.font.width(var124) - this.font.width("  ·  ")
            if (resetW > var119 + 8) {
               g.drawString(
                  this.font,
                  var124,
                  resetW,
                  7,
                  if (sideStatus != null && !sideStatus.getBalanced())
                     -43691
                     else
                     (
                        if (Math.abs(
                                 (if (sideStatus != null) sideStatus.getLeftKg() else var116.getLeftKg())
                                    - (if (sideStatus != null) sideStatus.getRightKg() else var116.getRightKg())
                              )
                              > 0.5)
                           -13210
                           else
                           -4667180
                     )
               )
               g.drawString(this.font, "  ·  ", resetW + this.font.width(var124), 7, -8943463)
            }
         }

         val var121: Boolean = this.width < 480
         val var123: Int = if (this.width < 480) 42 else 66
         val var125: Int = if (this.width < 480) 42 else 66
         val var126: Int = if (var121) 40 else 48
         val var127: Int = if (var121) 44 else 66
         button$default(
            this,
            g,
            if (var121) "Save" else "Save preset",
            10,
            23,
            var123,
            mx,
            my,
            !this.pending,
            0,
            0,
            AircraftLoadoutScreen::render$lambda$114,
            AircraftLoadoutScreen::render$lambda$115,
            768,
            null
         )
         var var129: Int = 10 + var123 + 4
         button$default(
            this,
            g,
            if (var121) "Load" else "Load preset",
            10 + var123 + 4,
            23,
            var125,
            mx,
            my,
            !this.pending,
            0,
            0,
            AircraftLoadoutScreen::render$lambda$116,
            AircraftLoadoutScreen::render$lambda$117,
            768,
            null
         )
         val var130: Int = var129 + var125 + 6
         g.fill(var129 + var125 + 6, 25, var129 + var125 + 6 + 1, 41, 1716940933)
         var129 = var130 + 6
         val var136: Int = AircraftLoadoutZonePlanner.INSTANCE.zoneLoadedMunitions(this.state, AircraftLoadoutZonePlanner.LoadoutZone.WINGS)
         val fusCount: Int = AircraftLoadoutZonePlanner.INSTANCE.zoneLoadedMunitions(this.state, AircraftLoadoutZonePlanner.LoadoutZone.FUSELAGE)
         val bayCount: Int = AircraftLoadoutZonePlanner.INSTANCE.zoneLoadedMunitions(this.state, AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY)
         val wingW: Int = if (var121) 56 else 74
         val fusW: Int = if (var121) 62 else 80
         val bayW: Int = if (var121) 66 else 86
         this.zonePillButton(g, AircraftLoadoutZonePlanner.LoadoutZone.WINGS, var129, 23, wingW, mx, my, var117, var136)
         val var132: Int = var129 + wingW + 4
         this.zonePillButton(g, AircraftLoadoutZonePlanner.LoadoutZone.FUSELAGE, var129 + wingW + 4, 23, fusW, mx, my, var118, fusCount)
         var129 = var132 + fusW + 4
         if (hasBombBay) {
            this.zonePillButton(g, AircraftLoadoutZonePlanner.LoadoutZone.BOMB_BAY, var129, 23, bayW, mx, my, true, bayCount)
            var129 += bayW + 4
         }

         val closeX: Int = this.width - var126 - 10
         if ((this.orbit != null || Math.abs(this.orbitZoom - 1.0) > 0.001) && var129 + var127 + 4 < this.width - var126 - 10) {
            button$default(
               this,
               g,
               if (var121) "Reset" else "Reset view",
               closeX - var127 - 4,
               23,
               var127,
               mx,
               my,
               false,
               0,
               0,
               null,
               AircraftLoadoutScreen::render$lambda$118,
               1920,
               null
            )
         }

         button$default(this, g, "Close", closeX, 23, var126, mx, my, false, 0, 0, null, AircraftLoadoutScreen::render$lambda$119, 1920, null)
         val topBarHits: Int = this.hits.size()
         val barLayout: AircraftLoadoutHotbar.BarLayout = AircraftLoadoutHotbar.INSTANCE
            .layout(AircraftLoadoutHotbar.INSTANCE.slots(this.state), this.width, this.height, this.hotbarPage)
         this.hotbarPage = if (barLayout != null) barLayout.getPage() else 0
         var var137: Int = 2
         if (this.activeZone != null && this.selectedMount == null && !this.presetsOpen && this.nameInput == null) {
            var137 = this.renderZoneDrawer(g, this.activeZone, barLayout, mx, my) + 8
         }

         val transform: Matrix4d = wingMass.getVehicleTransform(partial)
         val stations: java.util.List = this.stations()
         var pickerBottom: java.lang.Iterable = stations
         val zoneCue: java.util.Collection = ArrayList()

         for (Object element$iv$iv : $this$filter$iv) {
            val it: AircraftLoadoutHotbar.Station = x as AircraftLoadoutHotbar.Station
            val var329: AircraftStoreView = this.state.getStores().get(this.state.getSelections().get((x as AircraftLoadoutHotbar.Station).getMount().getId()))
            if (var329 != null
               && it.getMount().storePositions(var329).contains(it.getPositionIndex())
               && (var329.getNativePayloadModel() || this.state.storePresent(it.getMount(), it.getPositionIndex()))) {
               zoneCue.add(x)
            }
         }

         pickerBottom = zoneCue as java.util.List
         val var142: java.util.Collection = HashSet()

         for (Object item$iv : $this$filter$iv) {
            var142.add(java.lang.String.valueOf((var158 as AircraftLoadoutHotbar.Station).getNumber()))
         }

         val occupiedStations: HashSet = var142 as HashSet
         if (this.selectedMount == null && !this.presetsOpen && this.nameInput == null) {
            val var139: ArrayList = ArrayList()
            val var143: Double = AircraftMountPresentation.sweepFraction(wingMass, partial)
            val var152: Double = if (!java.lang.Double.isInfinite(var143) && !java.lang.Double.isNaN(var143))
               0.0
               else
               AircraftMountPresentation.speed(wingMass, partial)

            for (AircraftLoadoutHotbar.Station station : stations) {
               val var178: AircraftMountView = var173.getMount()
               val var184: Vec3 = if (!java.lang.Double.isInfinite(var143) && !java.lang.Double.isNaN(var143))
                  var178.positionAtFraction(var173.getPositionIndex(), var143)
                  else
                  var178.position(var173.getPositionIndex(), var152)
               val var192: Vector3d = transform.transformPosition(Vector3d(var184.x, var184.y, var184.z))
               val lines: Vec3 = VectorToolKt.worldToScreen(Vec3(var192.x, var192.y, var192.z))
               if (!(lines.z <= 0.0)) {
                  var lineH: Double = lines.x
                  if (!java.lang.Double.isInfinite(lines.x) && !java.lang.Double.isNaN(lineH)) {
                     lineH = lines.y
                     if (!java.lang.Double.isInfinite(lines.y)
                        && !java.lang.Double.isNaN(lineH)
                        && !(lines.x < var137 - 4.0)
                        && !(lines.x > this.width + 12.0)
                        && !(lines.y < 36.0)
                        && !(lines.y > this.height + 12.0)) {
                        var139.add(AircraftLoadoutLayout.Anchor(var178.getId(), java.lang.String.valueOf(var173.getNumber()), lines.x.toInt(), lines.y.toInt()))
                     }
                  }
               }
            }

            for (AircraftLoadoutLayout.Placement placement : AircraftLoadoutLayout.place$default(
               AircraftLoadoutLayout.INSTANCE, anchors, this.width, this.height, 0, 0, leftViewportClearance, 16, null
            )) {
               val var179: AircraftLoadoutLayout.Anchor = var174.getAnchor()
               val var185: Int = var174.getX()
               val var193: Int = var174.getY()
               g.vLine(var179.getX(), Math.min(var179.getY(), var193), Math.max(var179.getY(), var193), -1719749691)
               g.hLine(Math.min(var179.getX(), var185 + 10), Math.max(var179.getX(), var185 + 10), var193, -1719749691)
               button$default(
                  this,
                  g,
                  var179.getName(),
                  var185,
                  var193,
                  20,
                  mx,
                  my,
                  false,
                  if (occupiedStations.contains(var179.getName())) OCCUPIED_STATION_TEXT else BUTTON_TEXT,
                  14,
                  null,
                  AircraftLoadoutScreen::render$lambda$122,
                  1152,
                  null
               )
            }
         }

         if (this.presetsOpen) {
            while (this.hits.size() > topBarHits) {
               this.hits.remove(CollectionsKt.getLastIndex(this.hits))
            }

            val var140: java.util.List = CollectionsKt.sorted(this.state.getPresets().keySet())
            if (var140.isEmpty()) {
               g.drawString(this.font, "No saved presets", 104, 53, -1)
            }

            val var144: Int = RangesKt.coerceAtLeast((this.height - 90) / 21, 1)
            this.page = RangesKt.coerceIn(this.page, 0, RangesKt.coerceAtLeast(var140.size() - 1, 0) / var144)
            val var147: java.lang.Iterable = CollectionsKt.take(CollectionsKt.drop(var140, this.page * var144), var144)
            var var159: Int = 0

            for (Object item$iv : $this$forEachIndexed$iv) {
               val var180: Int = var159++
               if (var180 < 0) {
                  CollectionsKt.throwIndexOverflow()
               }

               val var186: java.lang.String = var175 as java.lang.String
               val var203: Int = RangesKt.coerceAtMost(104, this.width - 160)
               val boxH: Int = 50 + var180 * 21
               val bottomY: AircraftLoadoutScreen.Quote = this.presetQuote(var186)
               button$default(
                  this,
                  g,
                  var186,
                  var203,
                  boxH,
                  150,
                  mx,
                  my,
                  this.editable() && (bottomY == null || bottomY.getAffordable()),
                  0,
                  0,
                  AircraftLoadoutScreen::render$lambda$127$lambda$125,
                  AircraftLoadoutScreen::render$lambda$127$lambda$126,
                  768,
                  null
               )
               this.hover(mx, my, var203, boxH, 150, 20, bottomY, "Preset $var186")
            }

            button$default(
               this,
               g,
               "<",
               RangesKt.coerceAtMost(104, this.width - 160),
               this.height - 35,
               25,
               mx,
               my,
               this.page > 0,
               0,
               0,
               null,
               AircraftLoadoutScreen::render$lambda$128,
               1792,
               null
            )
            button$default(
               this,
               g,
               ">",
               RangesKt.coerceAtMost(134, this.width - 130),
               this.height - 35,
               25,
               mx,
               my,
               (this.page + 1) * var144 < var140.size(),
               0,
               0,
               null,
               AircraftLoadoutScreen::render$lambda$129,
               1792,
               null
            )
         }

         pickerBottom = null
         val var160: java.util.Iterator = this.state.getDefinition().getMounts().iterator()

         var var332: Any
         while (true) {
            if (var160.hasNext()) {
               val var167: Any = var160.next()
               if (!((var167 as AircraftMountView).getId() == this.selectedMount)) {
                  continue
               }

               var332 = (AircraftLoadoutScreen)var167
               break
            }

            var332 = null
            break
         }

         val var145: AircraftMountView = var332 as AircraftMountView
         if (var332 as AircraftMountView != null) {
            val var155: AircraftMountView = var145

            while (this.hits.size() > topBarHits) {
               this.hits.remove(CollectionsKt.getLastIndex(this.hits))
            }

            val var168: Int = Math.min(204, this.width - 16)
            val var177: Int = if (var145.getInternal()) 12 else (this.width - var168) / 2
            val var182: java.lang.Iterable = var145.getAllowed()
            val `destination$iv$ivx`: java.util.Collection = ArrayList()

            for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
               var332 = this.state.getStores().get(widest as java.lang.String)
               if (var332 != null) {
                  `destination$iv$ivx`.add(var332)
               }
            }

            val `$i$f$forEachIndexed`: java.util.List = `destination$iv$ivx` as java.util.List
            val var183: AircraftStoreView = this.state.getStores().get(this.state.getSelections().get(var145.getId()))
            val var188: AircraftLoadoutTab = AircraftLoadoutTab.Companion.choose(`$i$f$forEachIndexed`, this.tab, var183)
            val `$this$filter$ivx`: java.lang.Iterable = `$i$f$forEachIndexed`
            val `destination$iv$ivxx`: java.util.Collection = ArrayList()

            for (Object element$iv$ivx : $this$filter$ivx) {
               if (AircraftLoadoutTab.Companion.of(`element$iv$ivx` as AircraftStoreView) === var188) {
                  `destination$iv$ivxx`.add(`element$iv$ivx`)
               }
            }

            val var194: java.util.List = `destination$iv$ivxx` as java.util.List
            val var200: java.util.List = AircraftTargetingSubTab.Companion.present(`destination$iv$ivxx` as MutableList<AircraftStoreView>)
            val var206: AircraftTargetingSubTab = AircraftTargetingSubTab.Companion
               .choose(`destination$iv$ivxx` as MutableList<AircraftStoreView>, this.subTab, var183)
            val var209: ArrayList = ArrayList()
            var var215: Int = var177
            var var221: Int = 0

            for (AircraftLoadoutTab t : AircraftLoadoutTab.Companion.present(allOptions)) {
               val var231: Int = this.font.width(var227.getLabel()) + 10
               if (var215 + var231 > var177 + var168 && var215 > var177) {
                  var221++
                  var215 = var177
               }

               var209.add(TabPlace(var227, var215, var221, var231))
               var215 += var231 + 2
            }

            val var226: Int = 56
            val var228: Int = 56 + (if (var209.isEmpty()) 0 else (var221 + 1) * 14)
            val var232: ArrayList = ArrayList()
            var var235: Int = var177 + 6
            var var237: Int = 0

            for (AircraftTargetingSubTab st : presentSubTabs) {
               val `index$iv`: Int = this.font.width(var242.getLabel()) + 8
               if (var235 + `index$iv` > var177 + var168 - 6 && var235 > var177 + 6) {
                  var237++
                  var235 = var177 + 6
               }

               var232.add(SubPlace(var242, var235, var237, `index$iv`))
               var235 += `index$iv` + 2
            }

            val var240: Int = if (var232.isEmpty()) 0 else (var237 + 1) * 15 + 3
            val var243: Boolean = var145.getInternal() && var145.getQuantitySelectable()
            val var246: Int = RangesKt.coerceIn((var168 - 14) / 18, 1, 10)
            val footerHeight: Int = 14 + 13 + (if (var243) 14 + 16 + 4 else 0)
            val line: Int = if (barLayout != null) barLayout.getY() - 6 else this.height - 12
            val idx: Int = 19 + var240
            val var69: Int = RangesKt.coerceIn((line - var228 - (19 + var240) - footerHeight) / 18, 1, 6)
            val ly: Int = var246 * var69
            val `$this$filter$ivxx`: java.lang.Iterable = var194
            val `destination$iv$ivxxx`: java.util.Collection = ArrayList()

            for (Object element$iv$ivxx : $this$filter$ivxx) {
               if (AircraftTargetingSubTab.Companion.matches(`element$iv$ivxx` as AircraftStoreView, var206)) {
                  `destination$iv$ivxxx`.add(`element$iv$ivxx`)
               }
            }

            val options: java.util.List = `destination$iv$ivxxx` as java.util.List
            this.page = RangesKt.coerceIn(this.page, 0, RangesKt.coerceAtLeast((`destination$iv$ivxxx` as java.util.List).size() - 1, 0) / ly)
            val var254: Int = var69 * 18 + idx + footerHeight
            pickerBottom = var228 + var69 * 18 + idx + footerHeight
            this.uiPanelBounds.add(new int[]{var177, 56, var168, var228 + var69 * 18 + idx + footerHeight - 56})
            this.inventoryPanel(g, var177, var228, var168, var254)
            var332 = var209.iterator()
            val var257: java.util.Iterator = (java.util.Iterator)var332

            while (var257.hasNext()) {
               var332 = var257.next()
               val var259: TabPlace = var332 as TabPlace
               val var262: Int = var226 + (var332 as TabPlace).getRow() * 14
               val var266: Boolean = (var332 as TabPlace).getTab() === var188
               g.fill(
                  var259.getX(),
                  var262,
                  var259.getX() + var259.getW(),
                  var262 + 14 - 1 + (if (var266 && var259.getRow() == var221) 3 else 0),
                  if (var266)
                     -3750202
                     else
                     (if (mx < var259.getX() + var259.getW() && var259.getX() <= mx && var262 <= my && my < var262 + 14 - 1) -6250336 else -7631989)
               )
               g.drawString(this.font, var259.getTab().getLabel(), var259.getX() + 5, var262 + 3, if (var266) -12566464 else -1513240, false)
               if (!var266) {
                  this.hits.add(AircraftLoadoutScreen.Hit(var259.getX(), var262, var259.getW(), 13, AircraftLoadoutScreen::render$lambda$154$lambda$134))
               }
            }

            if (var145.getInternal()) {
               var332 = "${var145.getName()} · Hologram"
            } else {
               val `$this$filter$ivxxx`: java.lang.Iterable = stations
               val `destination$iv$ivxxxx`: java.util.Collection = ArrayList()

               for (Object element$iv$ivxxx : $this$filter$ivxxx) {
                  if ((`element$iv$ivxxx` as AircraftLoadoutHotbar.Station).getMount().getId() == var155.getId()) {
                     `destination$iv$ivxxxx`.add(`element$iv$ivxxx`)
                  }
               }

               var332 = "${CollectionsKt.joinToString$default(
                  `destination$iv$ivxxxx` as java.util.List, " / ", null, null, 0, null, AircraftLoadoutScreen::render$lambda$154$lambda$136, 30, null
               )}${if (var155.getPositions().size() > 1) " · paired stations" else ""}"
            }

            g.drawString(this.font, this.font.plainSubstrByWidth((java.lang.String)var332, var168 - 12), var177 + 6, var228 + 6, -12566464, false)
            val var261: Int = var228 + 18
            var332 = var232.iterator()
            val var264: java.util.Iterator = (java.util.Iterator)var332

            while (var264.hasNext()) {
               var332 = var264.next()
               val var267: SubPlace = var332 as SubPlace
               val var273: Int = var261 + (var332 as SubPlace).getRow() * 15
               val var278: Boolean = (var332 as SubPlace).getSt() === var206
               this.drawBorderedBox(
                  g,
                  var267.getX(),
                  var273,
                  var267.getW(),
                  13,
                  if (var278)
                     -14734022
                     else
                     (if (mx < var267.getX() + var267.getW() && var267.getX() <= mx && var273 <= my && my < var273 + 13) -8682096 else -10853522),
                  if (var278) var267.getSt().getAccentColor() else -12696243
               )
               g.drawCenteredString(
                  this.font, var267.getSt().getLabel(), var267.getX() + var267.getW() / 2, var273 + 2, if (var278) var267.getSt().getAccentColor() else -985864
               )
               if (!var278) {
                  this.hits.add(AircraftLoadoutScreen.Hit(var267.getX(), var273, var267.getW(), 13, AircraftLoadoutScreen::render$lambda$154$lambda$137))
               }
            }

            val var265: Int = var228 + idx

            for (int var268 = 0; var268 < perPage; var268++) {
               this.inventorySlot(g, var177 + 7 + var268 % var246 * 18, var265 + var268 / var246 * 18, false)
            }

            val var269: java.lang.Iterable = CollectionsKt.take(CollectionsKt.drop(options, this.page * ly), ly)
            var var280: Int = 0

            for (Object item$iv : $this$forEachIndexed$iv) {
               val var291: Int = var280++
               if (var291 < 0) {
                  CollectionsKt.throwIndexOverflow()
               }

               var displayCopies: Int
               var countY: Int
               var cap: Int
               var sliderY: AircraftLoadoutZonePlanner.StationProposal
               var less: java.lang.String
               var var293: AircraftStoreView
               label962: {
                  var293 = var289 as AircraftStoreView
                  displayCopies = var177 + 7 + var291 % var246 * 18
                  countY = var265 + var291 / var246 * 18
                  cap = this.selectionCount(var155, var293)
                  val label: AircraftLoadoutZonePlanner.StationProposalResult = AircraftLoadoutZonePlanner.planStationEdit$default(
                     AircraftLoadoutZonePlanner.INSTANCE, this.state, var155, var293, Screen.hasShiftDown(), null, 16, null
                  )
                  sliderY = if ((label as? AircraftLoadoutZonePlanner.StationProposalResult.Planned) != null)
                     (label as? AircraftLoadoutZonePlanner.StationProposalResult.Planned).getProposal()
                     else
                     null
                  less = if ((label as? AircraftLoadoutZonePlanner.StationProposalResult.Refused) != null)
                     (label as? AircraftLoadoutZonePlanner.StationProposalResult.Refused).getReason()
                     else
                     null
                  if (sliderY != null) {
                     var332 = sliderY.getChoices()
                     if (var332 != null) {
                        break label962
                     }
                  }

                  var332 = MapsKt.plus(this.state.getSelections(), TuplesKt.to(var155.getId(), var293.getId()))
               }

               label967: {
                  if (sliderY != null) {
                     var332 = sliderY.getCounts()
                     if (var332 != null) {
                        break label967
                     }
                  }

                  var332 = MapsKt.plus(this.state.getCounts(), TuplesKt.to(var155.getId(), cap))
               }

               val moreRefusal: Boolean = sliderY != null
                  && this.fits(var155, var293, cap, (java.util.Map<java.lang.String, java.lang.String>)var332, (java.util.Map<java.lang.String, Integer>)var332)
               val trackX: java.lang.String = this.ammoOf(var293.getId())
               val trackW: AircraftLoadoutScreen.Quote = this.quote(
                  (java.util.Map<java.lang.String, java.lang.String>)var332, (java.util.Map<java.lang.String, Integer>)var332
               )
               var332 = var293.getCapacity()
               val grooveY: Int = AircraftLoadoutCost.rounds((var332 ?: 1).toInt(), var155.getPositions().size(), cap)
               this.inventorySlot(g, displayCopies, countY, this.state.getSelections().get(var155.getId()) == var293.getId())
               val bayCap: Item = this.resolveItem(AircraftLoadoutHotbar.INSTANCE.resolveIconItem(var293))
               g.renderItem(ItemStack(bayCap as ItemLike), displayCopies + 1, countY + 1)
               if (!moreRefusal || !trackW.getAffordable()) {
                  g.fill(RenderType.guiOverlay(), displayCopies + 1, countY + 1, displayCopies + 17, countY + 17, -1725947872)
               }

               if (trackX != null) {
                  g.renderItemDecorations(
                     this.font, ItemStack(bayCap as ItemLike), displayCopies + 1, countY + 1, "${if (trackW.getAffordable()) "" else "§c"}$grooveY"
                  )
               }

               if (displayCopies <= mx && mx < displayCopies + 18 && countY <= my && my < countY + 18) {
                  g.fill(RenderType.guiOverlay(), displayCopies + 1, countY + 1, displayCopies + 17, countY + 17, 1627389951)
                  val capX: AircraftLoadoutZonePlanner.MirrorOutcome = if (sliderY != null) sliderY.getMirrorOutcome() else null
                  if (capX is AircraftLoadoutZonePlanner.MirrorOutcome.BothSides) {
                     var332 = CollectionsKt.listOf(Component.literal("Hold Shift to fit this wing only").withStyle(ChatFormatting.GRAY))
                  } else if (capX is AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice) {
                     var332 = if ((capX as AircraftLoadoutZonePlanner.MirrorOutcome.OneSideByChoice).getShiftHeld())
                        CollectionsKt.listOf(Component.literal("Shift held: fitting this wing only").withStyle(ChatFormatting.YELLOW))
                        else
                        CollectionsKt.emptyList()
                  } else if (capX is AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced) {
                     var332 = CollectionsKt.listOf(
                        Component.literal("Fits this side only: ${(capX as AircraftLoadoutZonePlanner.MirrorOutcome.OneSideForced).getReason()}")
                           .withStyle(ChatFormatting.YELLOW)
                     )
                  } else {
                     if (!(capX == AircraftLoadoutZonePlanner.MirrorOutcome.NoMirror.INSTANCE) && capX != null) {
                        throw NoWhenBranchMatchedException()
                     }

                     var332 = CollectionsKt.emptyList()
                  }

                  val var319: java.lang.String = AircraftTargetingSubTab.Companion.of(var293).getLabel()
                  var332 = this
                  val fillW: Array<MutableComponent> = new MutableComponent[]{
                     Component.literal(var293.getName()),
                     Component.literal("${var293.getCategoryLabel()} · $var319").withStyle(ChatFormatting.GREEN),
                     Component.literal(AircraftGuidanceLabels.INSTANCE.description(var293.getGuidanceMode())).withStyle(ChatFormatting.GREEN),
                     null
                  }
                  val var10003: java.lang.Double = var293.getSelectionMassKg()
                  val var370: Double
                  if (var10003 != null) {
                     var370 = var10003
                  } else {
                     val var10004: Int = var293.getCapacity()
                     var370 = var293.getMassKg() * (var10004 ?: 1) * cap + var293.getRackMassKg()
                  }

                  var var360: java.util.Collection
                  var var10002: java.util.List
                  label1251: {
                     fillW[3] = Component.literal("${var370.toInt()} kg${if (cap > 1) " · $cap munitions" else ""}").withStyle(ChatFormatting.GREEN)
                     var360 = CollectionsKt.listOf(fillW)
                     if (sliderY != null) {
                        val var105: java.util.List = this.companionLines(var155, sliderY)
                        var332 = this
                        var10002 = var105
                        if (var105 != null) {
                           break label1251
                        }
                     }

                     var var366: java.lang.String = less
                     if (less == null) {
                        var366 = "Invalid equipment combination"
                     }

                     var10002 = CollectionsKt.listOf(Component.literal(var366).withStyle(ChatFormatting.RED))
                  }

                  var360 = CollectionsKt.plus(CollectionsKt.plus(CollectionsKt.plus(var360, var10002), var332 as java.lang.Iterable), this.helmetLines(var293))
                  val var321: java.lang.Iterable = this.performanceLines(var293)
                  val `destination$iv$ivxxxx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var321, 10))

                  for (Object item$iv$iv : var321) {
                     `destination$iv$ivxxxx`.add(
                        (`item$iv$iv` as AircraftStorePerformanceText.Line)
                           .component()
                           .copy()
                           .withStyle(if ((`item$iv$iv` as AircraftStorePerformanceText.Line).getKnown()) ChatFormatting.AQUA else ChatFormatting.GRAY)
                     )
                  }

                  var360 = CollectionsKt.plus(var360, `destination$iv$ivxxxx` as java.util.List)
                  if (moreRefusal) {
                     var10002 = CollectionsKt.emptyList()
                  } else {
                     var var368: java.lang.String = CollectionsKt.firstOrNull(
                        this.state.loadoutErrors((java.util.Map<java.lang.String, java.lang.String>)var332, (java.util.Map<java.lang.String, Integer>)var332)
                     ) as java.lang.String
                     if (var368 == null) {
                        var368 = less
                        if (less == null) {
                           var368 = "Payload or station limit exceeded"
                        }
                     }

                     var10002 = CollectionsKt.listOf(Component.literal(var368).withStyle(ChatFormatting.RED))
                  }

                  var332.hovered = CollectionsKt.plus(
                     CollectionsKt.plus(
                        CollectionsKt.plus(var360, var10002),
                        if (trackX != null)
                           CollectionsKt.listOf(
                              Component.literal("Munitions: $grooveY × ${this.ammoName(trackX)} · you have ${this.owned(trackX)}")
                                 .withStyle(ChatFormatting.GRAY)
                           )
                           else
                           (
                              if (!(var293.getCategory() == "GUN_POD")
                                    && !(var293.getCategory() == "ROCKET_POD")
                                    && !(var293.getCategory() == "MISSILE_LAUNCHER"))
                                 CollectionsKt.emptyList()
                                 else
                                 CollectionsKt.listOf(Component.literal("Pod ammunition reloads from the aircraft inventory").withStyle(ChatFormatting.GRAY))
                           )
                     ),
                     this.quoteLines(trackW)
                  )
                  this.nextHoverStatus = this.quoteStatus(trackW)
               }

               this.hits.add(AircraftLoadoutScreen.Hit(displayCopies, countY, 18, 18, AircraftLoadoutScreen::render$lambda$154$lambda$142$lambda$141))
            }

            var var285: java.lang.String
            var var363: java.util.Map
            label949: {
               var270 = var265 + 18 * var69 + 6
               val var275: AircraftLoadoutZonePlanner.StationProposalResult = AircraftLoadoutZonePlanner.planStationEdit$default(
                  AircraftLoadoutZonePlanner.INSTANCE, this.state, var155, null, Screen.hasShiftDown(), null, 16, null
               )
               var281 = if ((var275 as? AircraftLoadoutZonePlanner.StationProposalResult.Planned) != null)
                  (var275 as? AircraftLoadoutZonePlanner.StationProposalResult.Planned).getProposal()
                  else
                  null
               var285 = if ((var275 as? AircraftLoadoutZonePlanner.StationProposalResult.Refused) != null)
                  (var275 as? AircraftLoadoutZonePlanner.StationProposalResult.Refused).getReason()
                  else
                  null
               if (var281 != null) {
                  var363 = var281.getChoices()
                  if (var363 != null) {
                     break label949
                  }
               }

               var363 = MapsKt.minus(this.state.getSelections(), var155.getId())
            }

            var var369: java.util.Map
            label944: {
               if (var281 != null) {
                  var369 = var281.getCounts()
                  if (var369 != null) {
                     break label944
                  }
               }

               var369 = MapsKt.minus(this.state.getCounts(), var155.getId())
            }

            val var290: AircraftLoadoutScreen.Quote = this.quote(var363, var369)
            val var294: java.lang.Iterable = var155.getAllowed()
            var var346: Boolean
            if (var294 is java.util.Collection && (var294 as java.util.Collection).isEmpty()) {
               var346 = false
            } else {
               label1358: {
                  for (Object element$iv : $this$any$iv) {
                     val var345: AircraftStoreView = this.state.getStores().get(var300 as java.lang.String)
                     if ((if (var345 != null) var345.getCategory() else null) == "GUN_TURRET") {
                        var346 = true
                        break label1358
                     }
                  }

                  var346 = false
               }
            }

            button$default(
               this,
               g,
               "Empty",
               var177 + 6,
               var270,
               48,
               mx,
               my,
               this.editable()
                  && !var346
                  && var281 != null
                  && this.state.loadoutErrors(var281.getChoices(), var281.getCounts()).isEmpty()
                  && var290.getAffordable(),
               0,
               14,
               AircraftLoadoutScreen::render$lambda$154$lambda$144,
               AircraftLoadoutScreen::render$lambda$154$lambda$145,
               256,
               null
            )
            this.hover(mx, my, var177 + 6, var270, 48, 14, var290, if (var346) "The turret always carries one of its fits" else "Empty this station")
            if (mx < var177 + 54 && var177 + 6 <= mx && var270 <= my && my < var270 + 14) {
               if (var281 != null) {
                  var var364: java.util.List = this.hovered
                  if (this.hovered == null) {
                     var364 = CollectionsKt.emptyList()
                  }

                  this.hovered = CollectionsKt.plus(var364, this.companionLines(var155, var281))
               } else if (var285 != null) {
                  var var365: java.util.List = this.hovered
                  if (this.hovered == null) {
                     var365 = CollectionsKt.emptyList()
                  }

                  this.hovered = CollectionsKt.plus(var365, Component.literal(var285).withStyle(ChatFormatting.RED))
               }
            }

            button$default(
               this, g, "<", var177 + 58, var270, 20, mx, my, this.page > 0, 0, 14, null, AircraftLoadoutScreen::render$lambda$154$lambda$146, 1280, null
            )
            button$default(
               this,
               g,
               ">",
               var177 + 82,
               var270,
               20,
               mx,
               my,
               (this.page + 1) * ly < options.size(),
               0,
               14,
               null,
               AircraftLoadoutScreen::render$lambda$154$lambda$147,
               1280,
               null
            )
            button$default(
               this, g, "Done", var177 + var168 - 48, var270, 42, mx, my, false, 0, 14, null, AircraftLoadoutScreen::render$lambda$154$lambda$148, 1408, null
            )
            if (var243) {
               var var297: Int
               var var299: Int
               label912: {
                  var296 = this.state.getStores().get(this.state.getSelections().get(var155.getId()))
                  val var347: Int = this.state.getCounts().get(var155.getId())
                  var297 = (var347 ?: 1).toInt()
                  var299 = if (var296 != null) this.state.maxCopies(var155, var296) else 1
                  if (this.activeBayDrag != null) {
                     val var306: AircraftLoadoutScreen.ActiveBayDrag = this.activeBayDrag
                     val var348: AircraftLoadoutScreen.ActiveBayDrag = if (this.activeBayDrag.getMount().getId() == var155.getId()) var306 else null
                     if (var348 != null) {
                        var349 = var348.getCopies()
                        break label912
                     }
                  }

                  var349 = var297
               }

               var var303: Int
               label906: {
                  var303 = var270 + 14 + 4
                  if (var296 != null) {
                     val var350: Int = var296.getCapacity()
                     if (var350 != null) {
                        var351 = var350
                        break label906
                     }
                  }

                  var351 = 1
               }

               g.drawString(
                  this.font,
                  if (var296 == null) "Select a store above" else "Bay load: ${var349 * var351} / ${var299 * var351}",
                  var177 + 7,
                  var303 + 2,
                  -13619152,
                  false
               )
               val var308: Int = var303 + 13
               val var310: AircraftLoadoutScreen.Quote = if (var296 != null && var297 > 1)
                  this.quote(this.state.getSelections(), MapsKt.plus(this.state.getCounts(), TuplesKt.to(var155.getId(), var297 - 1)))
                  else
                  null
               val var311: AircraftLoadoutScreen.Quote = if (var296 != null && var297 < var299)
                  this.quote(this.state.getSelections(), MapsKt.plus(this.state.getCounts(), TuplesKt.to(var155.getId(), var297 + 1)))
                  else
                  null
               val var313: java.lang.String = if (var296 != null)
                  this.bayCountRefusal(var155, var296, var297 + 1)
                  else
                  "Select a store for ${var155.getName()} first"
               button$default(
                  this,
                  g,
                  "−",
                  var177 + 6,
                  var308,
                  18,
                  mx,
                  my,
                  this.editable()
                     && (if (var296 != null) this.bayCountRefusal(var155, var296, var297 - 1) else "Select a store for ${var155.getName()} first") == null,
                  0,
                  14,
                  AircraftLoadoutScreen::render$lambda$154$lambda$150,
                  AircraftLoadoutScreen::render$lambda$154$lambda$151,
                  256,
                  null
               )
               this.hover(mx, my, var177 + 6, var308, 18, 14, var310, "One fewer in this bay")
               button$default(
                  this,
                  g,
                  "+",
                  var177 + var168 - 24,
                  var308,
                  18,
                  mx,
                  my,
                  this.editable() && var313 == null,
                  0,
                  14,
                  AircraftLoadoutScreen::render$lambda$154$lambda$152,
                  AircraftLoadoutScreen::render$lambda$154$lambda$153,
                  256,
                  null
               )
               if (var311 != null) {
                  this.hover(mx, my, var177 + var168 - 24, var308, 18, 14, var311, "One more in this bay")
               } else if (var313 != null && mx < var177 + var168 - 6 && var177 + var168 - 24 <= mx && var308 <= my && my < var308 + 14) {
                  this.hovered = CollectionsKt.listOf(Component.literal(var313).withStyle(ChatFormatting.RED))
                  this.nextHoverStatus = var313
               }

               val var315: Int = var177 + 28
               val var316: Int = RangesKt.coerceAtLeast(var168 - 56, 24)
               val var317: Int = var308 + 5
               g.fill(var315, var308 + 5, var315 + var316, var308 + 5 + 4, -13945536)
               if (var296 != null && var299 > 1) {
                  val var318: AircraftLoadoutZonePlanner.AffordableCap = this.baySliderCap(var155, var296, var299)
                  if (var318.getMaxIndex() < var299 - 1) {
                     g.fill(
                        if (var318.getMaxIndex() < 0)
                           var315
                           else
                           var315 + MathKt.roundToInt(var316.toDouble() * var318.getMaxIndex().toDouble() / (var299 - 1).toDouble()),
                        var317,
                        var315 + var316,
                        var317 + 4,
                        -2006246115
                     )
                  }

                  val var322: Int = MathKt.roundToInt(var316.toDouble() * ((var349 - 1).toDouble() / (var299 - 1).toDouble()))
                  if (var322 > 0) {
                     g.fill(var315, var317, var315 + var322, var317 + 4, BOMB_BAY_CYAN)
                  }

                  val knobX: Int = var315 + var322
                  g.fill(var315 + var322 - 3, var308 + 1, var315 + var322 + 3, var308 + 14 - 1, -15195088)
                  g.fill(knobX - 2, var308 + 2, knobX + 2, var308 + 14 - 2, BOMB_BAY_CYAN_BRIGHT)
                  this.baySliderRegion = AircraftLoadoutScreen.BaySliderRegion(var155, var296, var299, var315, var308, var316, 14)
               }
            }
         }

         val var146: Boolean = barLayout != null
            && this.nameInput == null
            && !this.presetsOpen
            && (pickerBottom == null || (pickerBottom as java.lang.Number).intValue() <= barLayout.getY() - 2)
         if (var146) {
            val var149: java.util.Collection = this.uiPanelBounds
            val var156: IntArray = new int[4]
            var156[0] = barLayout.getX()
            var156[1] = barLayout.getY()
            var156[2] = barLayout.getWidth()
            var156[3] = barLayout.getHeight()
            var149.add(var156)
            this.renderHotbar(g, barLayout, mx, my)
         }

         val var150: java.lang.String = if (var116.getHasMirrorMounts()) " · Shift+Click: 1 wing" else ""
         val var157: java.lang.String = if (hasBombBay) "Wings / Fuselage / Bomb Bay" else "Wings / Fuselage"
         val var353: java.lang.String
         if (this.pending) {
            var353 = "Fitting equipment…"
         } else if (!this.editable()) {
            var353 = "Stop on the ground to change equipment"
         } else if (this.hoverStatus != null) {
            var353 = this.hoverStatus
         } else {
            var353 = if (this.ammoExempt())
               "$var157 · Click pylon # · Drag aircraft to orbit · Scroll to zoom$var150 · Creative"
               else
               "$var157 · Click pylon # · Drag aircraft to orbit · Scroll to zoom$var150"
         }

         g.drawCenteredString(this.font, this.font.plainSubstrByWidth(var353, this.width - 16), this.width / 2, this.height - 13, ZONE_AMBER)
         if (this.nameInput != null) {
            this.hits.clear()
            g.fill(this.width / 2 - 88, 51, this.width / 2 + 88, 112, -266656205)
            g.drawString(this.font, "Preset name", this.width / 2 - 80, 53, -1)
            button$default(
               this,
               g,
               "Save",
               this.width / 2 - 30,
               88,
               60,
               mx,
               my,
               this.editable(),
               0,
               0,
               AircraftLoadoutScreen::render$lambda$157$lambda$155,
               AircraftLoadoutScreen::render$lambda$157$lambda$156,
               768,
               null
            )
         }

         val var170: AircraftLoadoutScreen.Notice = this.notice
         if (this.notice != null) {
            val var201: java.util.List = this.font
               .split(Component.literal(this.notice.getText()) as FormattedText, RangesKt.coerceAtLeast(this.width - 28, 80))
            if (!var201.isEmpty()) {
               val var207: java.util.Iterator = var201.iterator()
               if (!var207.hasNext()) {
                  throw NoSuchElementException()
               }

               var var211: Int = this.font.width(var207.next() as FormattedCharSequence)

               while (var207.hasNext()) {
                  val var218: Int = this.font.width(var207.next() as FormattedCharSequence)
                  if (var211 < var218) {
                     var211 = var218
                  }
               }

               val var229: Int = RangesKt.coerceAtMost(var211 + 14, this.width - 12)
               val var208: Int = this.font.lineHeight + 2
               var211 = var201.size() * var208 + 6
               val var355: Int
               if (var146) {
                  var355 = barLayout.getY() - 4
               } else {
                  var355 = this.height - 16
               }

               val var223: Int = RangesKt.coerceAtLeast(var355 - var211, 52)
               val var233: Int = (this.width - var229) / 2
               val var236: Int = if (var170.getError()) -570469035 else -1148410694
               val var238: Int = if (var170.getError()) -299168238 else -300803034
               val var241: Int = if (var170.getError()) -43691 else -1
               this.drawBorderedBox(g, var233, var223, var229, var211, var238, var236)
               val var244: java.lang.Iterable = var201
               var var247: Int = 0

               for (Object item$iv : $this$forEachIndexed$iv) {
                  val var250: Int = var247++
                  if (var250 < 0) {
                     CollectionsKt.throwIndexOverflow()
                  }

                  g.drawString(
                     this.font,
                     var249 as FormattedCharSequence,
                     var233 + (var229 - this.font.width(var249 as FormattedCharSequence)) / 2,
                     var223 + 4 + var250 * var208,
                     var241,
                     true
                  )
               }
            }
         }

         this.publishHologramState()
         super.render(g, mx, my, partial)
         if (this.hovered != null) {
            g.renderComponentTooltip(this.font, this.hovered, mx, my)
         }
      }
   }

   @JvmStatic
   fun `cameraFit$toWorld`(transform: Matrix4d, local: Vec3): Vec3 {
      val it: Vector3d = transform.transformPosition(Vector3d(local.x, local.y, local.z))
      return Vec3(it.x, it.y, it.z)
   }

   @JvmStatic
   fun `cameraFit$lambda$14`(`this$0`: AircraftLoadoutScreen, `$vehicle`: VehicleEntity, `$center`: Vec3, eye: Vec3): java.lang.Double {
      return `this$0`.blockedDistance(`$vehicle`, `$center`, eye)
   }

   @JvmStatic
   fun `obstructionTop$solid`(level: Level, pos: BlockPos): Boolean {
      return !level.getBlockState(pos).getCollisionShape(level as BlockGetter, pos).isEmpty()
   }

   @JvmStatic
   fun `bayCountRefusal$lambda$44`(`this$0`: AircraftLoadoutScreen, choices: java.util.Map, counts: java.util.Map): java.lang.String {
      val q: AircraftLoadoutScreen.Quote = `this$0`.quote(choices, counts)
      return if (q.getAffordable()) null else `this$0`.quoteStatus(q)
   }

   @JvmStatic
   fun `baySliderCap$lambda$45`(`this$0`: AircraftLoadoutScreen, `$mount`: AircraftMountView, `$store`: AircraftStoreView, c: Int): java.lang.String {
      return `this$0`.bayCountRefusal(`$mount`, `$store`, c)
   }

   @JvmStatic
   fun `savePrompt$lambda$54`(it: Int): Int {
      return it + 1
   }

   @JvmStatic
   fun `zonePillButton$lambda$75`(`this$0`: AircraftLoadoutScreen, `$zone`: AircraftLoadoutZonePlanner.LoadoutZone): Unit {
      `this$0`.openZone(`$zone`)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `zonePillButton$lambda$76`(`this$0`: AircraftLoadoutScreen, `$zone`: AircraftLoadoutZonePlanner.LoadoutZone): Unit {
      val var10001: java.lang.String = `this$0`.state.getDefinition().getName()
      val var10002: java.lang.String = `$zone`.getLabel().toLowerCase(Locale.ROOT)
      `this$0`.notify("$var10001 has no $var10002 stations.", true)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderHotbar$lambda$79$lambda$78`(`this$0`: AircraftLoadoutScreen, `$bar`: AircraftLoadoutHotbar.BarLayout): Unit {
      `this$0`.hotbarPage = RangesKt.coerceAtLeast(`$bar`.getPage() - 1, 0)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderHotbar$lambda$81$lambda$80`(`this$0`: AircraftLoadoutScreen, `$bar`: AircraftLoadoutHotbar.BarLayout): Unit {
      `this$0`.hotbarPage = RangesKt.coerceAtMost(`$bar`.getPage() + 1, `$bar`.getPageCount() - 1)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderHotbar$lambda$82`(`this$0`: AircraftLoadoutScreen, `$slot`: AircraftLoadoutHotbar.Slot): Unit {
      `this$0`.selectStation(`$slot`.getMount().getId())
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderZoneDrawer$lambda$88`(
      `this$0`: AircraftLoadoutScreen,
      `$clearRes`: AircraftLoadoutZonePlanner.ClearZoneResult,
      `$zone`: AircraftLoadoutZonePlanner.LoadoutZone,
      `$clearQuote`: AircraftLoadoutScreen.Quote
   ): Unit {
      var var10000: java.lang.String = `this$0`.notEditableReason()
      if (var10000 == null) {
         if (`$clearRes` == AircraftLoadoutZonePlanner.ClearZoneResult.AlreadyEmpty.INSTANCE) {
            var10000 = "${`$zone`.getLabel()} is already empty"
         } else if (`$clearRes` is AircraftLoadoutZonePlanner.ClearZoneResult.Refused) {
            var10000 = (`$clearRes` as AircraftLoadoutZonePlanner.ClearZoneResult.Refused).getReason()
         } else {
            label37: {
               if (`$clearRes` !is AircraftLoadoutZonePlanner.ClearZoneResult.Planned) {
                  throw NoWhenBranchMatchedException()
               }

               if (`$clearQuote` != null) {
                  val var11: AircraftLoadoutScreen.Quote = if (!`$clearQuote`.getAffordable()) `$clearQuote` else null
                  if (var11 != null) {
                     var10000 = `this$0`.quoteStatus(var11)
                     if (var10000 != null) {
                        break label37
                     }
                  }
               }

               var10000 = "Cannot clear ${`$zone`.getLabel()}"
            }
         }
      }

      `this$0`.notify(var10000, true)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderZoneDrawer$lambda$90$lambda$89`(it: AircraftLoadoutZonePlanner.OutsideChange): java.lang.CharSequence {
      return it.describe()
   }

   @JvmStatic
   fun `renderZoneDrawer$lambda$90`(
      `$clearPlanned`: AircraftLoadoutZonePlanner.ClearZoneResult.Planned, `this$0`: AircraftLoadoutScreen, `$outside`: java.util.List
   ): Unit {
      if (`$clearPlanned` != null
         && submit$default(`this$0`, "APPLY", `$clearPlanned`.getChoices(), `$clearPlanned`.getCounts(), null, 8, null)
         && !`$outside`.isEmpty()) {
         `this$0`.notify(
            CollectionsKt.joinToString$default(`$outside`, "; ", null, null, 0, null, AircraftLoadoutScreen::renderZoneDrawer$lambda$90$lambda$89, 30, null),
            false
         )
      }

      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderZoneDrawer$lambda$92`(`this$0`: AircraftLoadoutScreen): Unit {
      `this$0`.openZone(null)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderZoneDrawer$lambda$95`(`this$0`: AircraftLoadoutScreen, `$t`: AircraftLoadoutTab): Unit {
      `this$0`.zoneTab = `$t`
      `this$0`.zoneSubTab = null
      `this$0`.zoneScroll = 0
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderZoneDrawer$lambda$98`(`this$0`: AircraftLoadoutScreen, `$st`: AircraftTargetingSubTab): Unit {
      `this$0`.zoneSubTab = `$st`
      `this$0`.zoneScroll = 0
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderSliderRow$lambda$104`(`this$0`: AircraftLoadoutScreen, `$reason`: java.lang.String): Unit {
      var var10001: java.lang.String = `this$0`.notEditableReason()
      if (var10001 == null) {
         var10001 = `$reason`
      }

      `this$0`.notify(var10001, true)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderSliderRow$lambda$106`(
      `this$0`: AircraftLoadoutScreen, `$option`: AircraftLoadoutZonePlanner.SliderOption, `$prevStep`: AircraftLoadoutZonePlanner.SliderStep
   ): Unit {
      val var10000: java.lang.String = `this$0`.notEditableReason()
      if (var10000 != null) {
         `this$0`.notify(var10000, true)
      } else if (`$option`.getCurrentStepIndex() == 0) {
         `this$0`.notify("Already at 0 for ${`$option`.getStore().getName()}", true)
      } else {
         `this$0`.applySliderStep(`$prevStep`)
      }

      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderSliderRow$lambda$107`(`this$0`: AircraftLoadoutScreen, `$prevStep`: AircraftLoadoutZonePlanner.SliderStep): Unit {
      `this$0`.applySliderStep(`$prevStep`)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderSliderRow$lambda$109`(
      `this$0`: AircraftLoadoutScreen, `$option`: AircraftLoadoutZonePlanner.SliderOption, `$nextStep`: AircraftLoadoutZonePlanner.SliderStep
   ): Unit {
      val var10000: java.lang.String = `this$0`.notEditableReason()
      if (var10000 != null) {
         `this$0`.notify(var10000, true)
      } else if (`$option`.getCurrentStepIndex() >= CollectionsKt.getLastIndex(`$option`.getSteps())) {
         var var10001: java.lang.String = `$option`.getLimitReason()
         if (var10001 == null) {
            var10001 = "Already at maximum (${`$option`.getMaxTotal()}) for ${`$option`.getStore().getName()}"
         }

         `this$0`.notify(var10001, true)
      } else {
         `this$0`.applySliderStep(`$nextStep`)
      }

      return Unit.INSTANCE
   }

   @JvmStatic
   fun `renderSliderRow$lambda$110`(`this$0`: AircraftLoadoutScreen, `$nextStep`: AircraftLoadoutZonePlanner.SliderStep): Unit {
      `this$0`.applySliderStep(`$nextStep`)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$114`(`this$0`: AircraftLoadoutScreen): Unit {
      `this$0`.notify("Still fitting the last change", true)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$115`(`this$0`: AircraftLoadoutScreen): Unit {
      `this$0`.savePrompt()
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$116`(`this$0`: AircraftLoadoutScreen): Unit {
      `this$0`.notify("Still fitting the last change", true)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$117`(`this$0`: AircraftLoadoutScreen): Unit {
      `this$0`.presetsOpen = !`this$0`.presetsOpen
      `this$0`.selectedMount = null
      `this$0`.activeZone = null
      `this$0`.publishHologramState()
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$118`(`this$0`: AircraftLoadoutScreen): Unit {
      `this$0`.resetOrbit()
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$119`(`this$0`: AircraftLoadoutScreen): Unit {
      `this$0`.onClose()
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$122`(`this$0`: AircraftLoadoutScreen, `$anchor`: AircraftLoadoutLayout.Anchor): Unit {
      `this$0`.selectStation(`$anchor`.getId())
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$127$lambda$125`(`this$0`: AircraftLoadoutScreen, `$quote`: AircraftLoadoutScreen.Quote, `$name`: java.lang.String): Unit {
      var var10000: java.lang.String = `this$0`.notEditableReason()
      if (var10000 == null) {
         label26: {
            if (`$quote` != null) {
               val var8: AircraftLoadoutScreen.Quote = if (!`$quote`.getAffordable()) `$quote` else null
               if (var8 != null) {
                  var10000 = `this$0`.quoteStatus(var8)
                  break label26
               }
            }

            var10000 = null
         }

         if (var10000 == null) {
            var10000 = "Cannot load preset $`$name`"
         }
      }

      `this$0`.notify(var10000, true)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$127$lambda$126`(`this$0`: AircraftLoadoutScreen, `$name`: java.lang.String): Unit {
      if (submit$default(`this$0`, "LOAD_PRESET", null, null, `$name`, 6, null)) {
         `this$0`.presetsOpen = false
      }

      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$128`(`this$0`: AircraftLoadoutScreen): Unit {
      `this$0`.page += -1
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$129`(`this$0`: AircraftLoadoutScreen): Unit {
      val var1: Int = `this$0`.page++
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$154$lambda$134`(`this$0`: AircraftLoadoutScreen, `$place`: TabPlace): Unit {
      `this$0`.tab = `$place`.getTab()
      `this$0`.subTab = null
      `this$0`.page = 0
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$154$lambda$136`(it: AircraftLoadoutHotbar.Station): java.lang.CharSequence {
      return java.lang.String.valueOf(it.getNumber())
   }

   @JvmStatic
   fun `render$lambda$154$lambda$137`(`this$0`: AircraftLoadoutScreen, `$sp`: SubPlace): Unit {
      `this$0`.subTab = `$sp`.getSt()
      `this$0`.page = 0
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$154$lambda$142$lambda$141`(`this$0`: AircraftLoadoutScreen, `$mount`: AircraftMountView, `$store`: AircraftStoreView): Unit {
      `this$0`.choose(`$mount`, `$store`)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$154$lambda$144`(`this$0`: AircraftLoadoutScreen, `$mount`: AircraftMountView): Unit {
      `this$0`.choose(`$mount`, null)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$154$lambda$145`(`this$0`: AircraftLoadoutScreen, `$mount`: AircraftMountView): Unit {
      `this$0`.choose(`$mount`, null)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$154$lambda$146`(`this$0`: AircraftLoadoutScreen): Unit {
      `this$0`.page += -1
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$154$lambda$147`(`this$0`: AircraftLoadoutScreen): Unit {
      val var1: Int = `this$0`.page++
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$154$lambda$148`(`this$0`: AircraftLoadoutScreen): Unit {
      `this$0`.selectedMount = null
      `this$0`.activeBayDrag = null
      `this$0`.cachedFitKey = null
      `this$0`.publishHologramState()
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$154$lambda$150`(`this$0`: AircraftLoadoutScreen, `$mount`: AircraftMountView): Unit {
      `this$0`.changeBayCount(`$mount`, -1)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$154$lambda$151`(`this$0`: AircraftLoadoutScreen, `$mount`: AircraftMountView): Unit {
      `this$0`.changeBayCount(`$mount`, -1)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$154$lambda$152`(`this$0`: AircraftLoadoutScreen, `$mount`: AircraftMountView): Unit {
      `this$0`.changeBayCount(`$mount`, 1)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$154$lambda$153`(`this$0`: AircraftLoadoutScreen, `$mount`: AircraftMountView): Unit {
      `this$0`.changeBayCount(`$mount`, 1)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$157$lambda$155`(`this$0`: AircraftLoadoutScreen): Unit {
      `this$0`.saveNamed()
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `render$lambda$157$lambda$156`(`this$0`: AircraftLoadoutScreen): Unit {
      `this$0`.saveNamed()
      return Unit.INSTANCE
   }

   private data class ActiveBayDrag(mount: AircraftMountView, store: AircraftStoreView, maxCopies: Int, trackX: Int, trackW: Int, copies: Int) {
      public final val mount: AircraftMountView
      public final val store: AircraftStoreView
      public final val maxCopies: Int
      public final val trackX: Int
      public final val trackW: Int

      public final var copies: Int
         internal set

      init {
         this.mount = mount
         this.store = store
         this.maxCopies = maxCopies
         this.trackX = trackX
         this.trackW = trackW
         this.copies = copies
      }

      public operator fun component1(): AircraftMountView {
         return this.mount
      }

      public operator fun component2(): AircraftStoreView {
         return this.store
      }

      public operator fun component3(): Int {
         return this.maxCopies
      }

      public operator fun component4(): Int {
         return this.trackX
      }

      public operator fun component5(): Int {
         return this.trackW
      }

      public operator fun component6(): Int {
         return this.copies
      }

      public fun copy(
         mount: AircraftMountView = this.mount,
         store: AircraftStoreView = this.store,
         maxCopies: Int = this.maxCopies,
         trackX: Int = this.trackX,
         trackW: Int = this.trackW,
         copies: Int = this.copies
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.ActiveBayDrag {
         return AircraftLoadoutScreen.ActiveBayDrag(mount, store, maxCopies, trackX, trackW, copies)
      }

      public override fun toString(): String {
         return "ActiveBayDrag(mount=${this.mount}, store=${this.store}, maxCopies=${this.maxCopies}, trackX=${this.trackX}, trackW=${this.trackW}, copies=${this.copies})"
      }

      public override fun hashCode(): Int {
         return (
                  (((this.mount.hashCode() * 31 + this.store.hashCode()) * 31 + Integer.hashCode(this.maxCopies)) * 31 + Integer.hashCode(this.trackX)) * 31
                     + Integer.hashCode(this.trackW)
               )
               * 31
            + Integer.hashCode(this.copies)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutScreen.ActiveBayDrag) {
            return false
         } else {
            val var2: AircraftLoadoutScreen.ActiveBayDrag = other as AircraftLoadoutScreen.ActiveBayDrag
            if (!(this.mount == (other as AircraftLoadoutScreen.ActiveBayDrag).mount)) {
               return false
            } else if (!(this.store == var2.store)) {
               return false
            } else if (this.maxCopies != var2.maxCopies) {
               return false
            } else if (this.trackX != var2.trackX) {
               return false
            } else if (this.trackW != var2.trackW) {
               return false
            } else {
               return this.copies == var2.copies
            }
         }
      }
   }

   private data class ActiveZoneDrag(storeId: String, option: SliderOption, trackX: Int, trackW: Int, stepIndex: Int) {
      public final val storeId: String
      public final val option: SliderOption
      public final val trackX: Int
      public final val trackW: Int

      public final var stepIndex: Int
         internal set

      init {
         this.storeId = storeId
         this.option = option
         this.trackX = trackX
         this.trackW = trackW
         this.stepIndex = stepIndex
      }

      public operator fun component1(): String {
         return this.storeId
      }

      public operator fun component2(): SliderOption {
         return this.option
      }

      public operator fun component3(): Int {
         return this.trackX
      }

      public operator fun component4(): Int {
         return this.trackW
      }

      public operator fun component5(): Int {
         return this.stepIndex
      }

      public fun copy(
         storeId: String = this.storeId,
         option: SliderOption = this.option,
         trackX: Int = this.trackX,
         trackW: Int = this.trackW,
         stepIndex: Int = this.stepIndex
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.ActiveZoneDrag {
         return AircraftLoadoutScreen.ActiveZoneDrag(storeId, option, trackX, trackW, stepIndex)
      }

      public override fun toString(): String {
         return "ActiveZoneDrag(storeId=${this.storeId}, option=${this.option}, trackX=${this.trackX}, trackW=${this.trackW}, stepIndex=${this.stepIndex})"
      }

      public override fun hashCode(): Int {
         return (((this.storeId.hashCode() * 31 + this.option.hashCode()) * 31 + Integer.hashCode(this.trackX)) * 31 + Integer.hashCode(this.trackW)) * 31
            + Integer.hashCode(this.stepIndex)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutScreen.ActiveZoneDrag) {
            return false
         } else {
            val var2: AircraftLoadoutScreen.ActiveZoneDrag = other as AircraftLoadoutScreen.ActiveZoneDrag
            if (!(this.storeId == (other as AircraftLoadoutScreen.ActiveZoneDrag).storeId)) {
               return false
            } else if (!(this.option == var2.option)) {
               return false
            } else if (this.trackX != var2.trackX) {
               return false
            } else if (this.trackW != var2.trackW) {
               return false
            } else {
               return this.stepIndex == var2.stepIndex
            }
         }
      }
   }

   private data class BaySliderRegion(mount: AircraftMountView, store: AircraftStoreView, maxCopies: Int, trackX: Int, trackY: Int, trackW: Int, trackH: Int) {
      public final val mount: AircraftMountView
      public final val store: AircraftStoreView
      public final val maxCopies: Int
      public final val trackX: Int
      public final val trackY: Int
      public final val trackW: Int
      public final val trackH: Int

      init {
         this.mount = mount
         this.store = store
         this.maxCopies = maxCopies
         this.trackX = trackX
         this.trackY = trackY
         this.trackW = trackW
         this.trackH = trackH
      }

      public fun contains(px: Double, py: Double): Boolean {
         return px >= this.trackX - 3 && py >= this.trackY - 3 && px < this.trackX + this.trackW + 3 && py < this.trackY + this.trackH + 3
      }

      public fun copiesFor(px: Double): Int {
         return if (this.maxCopies <= 1)
            1
            else
            RangesKt.coerceIn(
               1
                  + MathKt.roundToInt(
                     RangesKt.coerceIn((px - this.trackX.toDouble()) / RangesKt.coerceAtLeast(this.trackW, 1).toDouble(), 0.0, 1.0) * (this.maxCopies - 1).toDouble()
                  ),
               1,
               this.maxCopies
            )
      }

      public operator fun component1(): AircraftMountView {
         return this.mount
      }

      public operator fun component2(): AircraftStoreView {
         return this.store
      }

      public operator fun component3(): Int {
         return this.maxCopies
      }

      public operator fun component4(): Int {
         return this.trackX
      }

      public operator fun component5(): Int {
         return this.trackY
      }

      public operator fun component6(): Int {
         return this.trackW
      }

      public operator fun component7(): Int {
         return this.trackH
      }

      public fun copy(
         mount: AircraftMountView = this.mount,
         store: AircraftStoreView = this.store,
         maxCopies: Int = this.maxCopies,
         trackX: Int = this.trackX,
         trackY: Int = this.trackY,
         trackW: Int = this.trackW,
         trackH: Int = this.trackH
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.BaySliderRegion {
         return AircraftLoadoutScreen.BaySliderRegion(mount, store, maxCopies, trackX, trackY, trackW, trackH)
      }

      public override fun toString(): String {
         return "BaySliderRegion(mount=${this.mount}, store=${this.store}, maxCopies=${this.maxCopies}, trackX=${this.trackX}, trackY=${this.trackY}, trackW=${this.trackW}, trackH=${this.trackH})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (((this.mount.hashCode() * 31 + this.store.hashCode()) * 31 + Integer.hashCode(this.maxCopies)) * 31 + Integer.hashCode(this.trackX))
                                 * 31
                              + Integer.hashCode(this.trackY)
                        )
                        * 31
                     + Integer.hashCode(this.trackW)
               )
               * 31
            + Integer.hashCode(this.trackH)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutScreen.BaySliderRegion) {
            return false
         } else {
            val var2: AircraftLoadoutScreen.BaySliderRegion = other as AircraftLoadoutScreen.BaySliderRegion
            if (!(this.mount == (other as AircraftLoadoutScreen.BaySliderRegion).mount)) {
               return false
            } else if (!(this.store == var2.store)) {
               return false
            } else if (this.maxCopies != var2.maxCopies) {
               return false
            } else if (this.trackX != var2.trackX) {
               return false
            } else if (this.trackY != var2.trackY) {
               return false
            } else if (this.trackW != var2.trackW) {
               return false
            } else {
               return this.trackH == var2.trackH
            }
         }
      }
   }

   private companion object {
      public const val MAX_TERRAIN_LIFTS: Int
      public const val MAX_TERRAIN_CLIMB_BLOCKS: Int
      public const val EYE_BLOCK_CLEARANCE: Double
      public const val NEAR_PLANE_HALF: Double
      public const val TAB_HEIGHT: Int
      public const val SUB_TAB_HEIGHT: Int
      public const val ORBIT_DEGREES_PER_PIXEL: Float
      public const val BOMB_BAY_DEFAULT_YAW_OFFSET: Float
      public const val SLIDER_ROW_HEIGHT: Int
      public const val SLIDER_ROW_GAP: Int
      public const val INFO_NOTICE_TICKS: Int
      public const val ERROR_NOTICE_TICKS: Int
      public const val PENDING_REASK_TICKS: Int
      public const val PENDING_TIMEOUT_TICKS: Int
      public final val BUTTON_TEXT: Int
      public final val OCCUPIED_STATION_TEXT: Int
      public final val BOMB_BAY_CYAN: Int
      public final val BOMB_BAY_CYAN_BRIGHT: Int
      public final val ZONE_AMBER: Int
   }

   private data class Hit(x: Int, y: Int, w: Int, h: Int, action: () -> Unit) {
      public final val x: Int
      public final val y: Int
      public final val w: Int
      public final val h: Int
      public final val action: () -> Unit

      init {
         this.x = x
         this.y = y
         this.w = w
         this.h = h
         this.action = action
      }

      public fun contains(px: Double, py: Double): Boolean {
         return px >= this.x && py >= this.y && px < this.x + this.w && py < this.y + this.h
      }

      public operator fun component1(): Int {
         return this.x
      }

      public operator fun component2(): Int {
         return this.y
      }

      public operator fun component3(): Int {
         return this.w
      }

      public operator fun component4(): Int {
         return this.h
      }

      public operator fun component5(): () -> Unit {
         return this.action
      }

      public fun copy(x: Int = this.x, y: Int = this.y, w: Int = this.w, h: Int = this.h, action: () -> Unit = this.action): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.Hit {
         return AircraftLoadoutScreen.Hit(x, y, w, h, action)
      }

      public override fun toString(): String {
         return "Hit(x=${this.x}, y=${this.y}, w=${this.w}, h=${this.h}, action=${this.action})"
      }

      public override fun hashCode(): Int {
         return (((Integer.hashCode(this.x) * 31 + Integer.hashCode(this.y)) * 31 + Integer.hashCode(this.w)) * 31 + Integer.hashCode(this.h)) * 31
            + this.action.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutScreen.Hit) {
            return false
         } else {
            val var2: AircraftLoadoutScreen.Hit = other as AircraftLoadoutScreen.Hit
            if (this.x != (other as AircraftLoadoutScreen.Hit).x) {
               return false
            } else if (this.y != var2.y) {
               return false
            } else if (this.w != var2.w) {
               return false
            } else if (this.h != var2.h) {
               return false
            } else {
               return this.action == var2.action
            }
         }
      }
   }

   private data class Notice(text: String, error: Boolean, expiresAtTick: Int, clickedAfter: Boolean = false) {
      public final val text: String
      public final val error: Boolean
      public final val expiresAtTick: Int

      public final var clickedAfter: Boolean
         internal set

      init {
         this.text = text
         this.error = error
         this.expiresAtTick = expiresAtTick
         this.clickedAfter = clickedAfter
      }

      public operator fun component1(): String {
         return this.text
      }

      public operator fun component2(): Boolean {
         return this.error
      }

      public operator fun component3(): Int {
         return this.expiresAtTick
      }

      public operator fun component4(): Boolean {
         return this.clickedAfter
      }

      public fun copy(text: String = this.text, error: Boolean = this.error, expiresAtTick: Int = this.expiresAtTick, clickedAfter: Boolean = this.clickedAfter): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.Notice {
         return AircraftLoadoutScreen.Notice(text, error, expiresAtTick, clickedAfter)
      }

      public override fun toString(): String {
         return "Notice(text=${this.text}, error=${this.error}, expiresAtTick=${this.expiresAtTick}, clickedAfter=${this.clickedAfter})"
      }

      public override fun hashCode(): Int {
         return ((this.text.hashCode() * 31 + java.lang.Boolean.hashCode(this.error)) * 31 + Integer.hashCode(this.expiresAtTick)) * 31
            + java.lang.Boolean.hashCode(this.clickedAfter)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutScreen.Notice) {
            return false
         } else {
            val var2: AircraftLoadoutScreen.Notice = other as AircraftLoadoutScreen.Notice
            if (!(this.text == (other as AircraftLoadoutScreen.Notice).text)) {
               return false
            } else if (this.error != var2.error) {
               return false
            } else if (this.expiresAtTick != var2.expiresAtTick) {
               return false
            } else {
               return this.clickedAfter == var2.clickedAfter
            }
         }
      }
   }

   private data class Orbit(yawOffset: Float, pitch: Float) {
      public final val yawOffset: Float
      public final val pitch: Float

      init {
         this.yawOffset = yawOffset
         this.pitch = pitch
      }

      public operator fun component1(): Float {
         return this.yawOffset
      }

      public operator fun component2(): Float {
         return this.pitch
      }

      public fun copy(yawOffset: Float = this.yawOffset, pitch: Float = this.pitch): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.Orbit {
         return AircraftLoadoutScreen.Orbit(yawOffset, pitch)
      }

      public override fun toString(): String {
         return "Orbit(yawOffset=${this.yawOffset}, pitch=${this.pitch})"
      }

      public override fun hashCode(): Int {
         return java.lang.Float.hashCode(this.yawOffset) * 31 + java.lang.Float.hashCode(this.pitch)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutScreen.Orbit) {
            return false
         } else {
            val var2: AircraftLoadoutScreen.Orbit = other as AircraftLoadoutScreen.Orbit
            if (java.lang.Float.compare(this.yawOffset, (other as AircraftLoadoutScreen.Orbit).yawOffset) != 0) {
               return false
            } else {
               return java.lang.Float.compare(this.pitch, var2.pitch) == 0
            }
         }
      }
   }

   private data class Quote(plan: Plan, missing: List<Shortfall>, exempt: Boolean) {
      public final val plan: Plan
      public final val missing: List<Shortfall>
      public final val exempt: Boolean

      public final val affordable: Boolean
         public final get() {
            return this.exempt || this.missing.isEmpty()
         }


      init {
         this.plan = plan
         this.missing = missing
         this.exempt = exempt
      }

      public operator fun component1(): Plan {
         return this.plan
      }

      public operator fun component2(): List<Shortfall> {
         return this.missing
      }

      public operator fun component3(): Boolean {
         return this.exempt
      }

      public fun copy(plan: Plan = this.plan, missing: List<Shortfall> = this.missing, exempt: Boolean = this.exempt): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.Quote {
         return AircraftLoadoutScreen.Quote(plan, missing, exempt)
      }

      public override fun toString(): String {
         return "Quote(plan=${this.plan}, missing=${this.missing}, exempt=${this.exempt})"
      }

      public override fun hashCode(): Int {
         return (this.plan.hashCode() * 31 + this.missing.hashCode()) * 31 + java.lang.Boolean.hashCode(this.exempt)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutScreen.Quote) {
            return false
         } else {
            val var2: AircraftLoadoutScreen.Quote = other as AircraftLoadoutScreen.Quote
            if (!(this.plan == (other as AircraftLoadoutScreen.Quote).plan)) {
               return false
            } else if (!(this.missing == var2.missing)) {
               return false
            } else {
               return this.exempt == var2.exempt
            }
         }
      }
   }

   private data class SliderRegion(storeId: String, option: SliderOption, trackX: Int, trackY: Int, trackW: Int, trackH: Int) {
      public final val storeId: String
      public final val option: SliderOption
      public final val trackX: Int
      public final val trackY: Int
      public final val trackW: Int
      public final val trackH: Int

      init {
         this.storeId = storeId
         this.option = option
         this.trackX = trackX
         this.trackY = trackY
         this.trackW = trackW
         this.trackH = trackH
      }

      public fun contains(px: Double, py: Double): Boolean {
         return px >= this.trackX - 3 && py >= this.trackY - 3 && px < this.trackX + this.trackW + 3 && py < this.trackY + this.trackH + 3
      }

      public fun stepIndexFor(px: Double): Int {
         return if (this.option.getSteps().size() <= 1)
            0
            else
            RangesKt.coerceIn(
               MathKt.roundToInt(
                  RangesKt.coerceIn((px - this.trackX.toDouble()) / RangesKt.coerceAtLeast(this.trackW, 1).toDouble(), 0.0, 1.0)
                     * (double)(this.option.getSteps().size() - 1)
               ),
               0,
               CollectionsKt.getLastIndex(this.option.getSteps())
            )
      }

      public operator fun component1(): String {
         return this.storeId
      }

      public operator fun component2(): SliderOption {
         return this.option
      }

      public operator fun component3(): Int {
         return this.trackX
      }

      public operator fun component4(): Int {
         return this.trackY
      }

      public operator fun component5(): Int {
         return this.trackW
      }

      public operator fun component6(): Int {
         return this.trackH
      }

      public fun copy(
         storeId: String = this.storeId,
         option: SliderOption = this.option,
         trackX: Int = this.trackX,
         trackY: Int = this.trackY,
         trackW: Int = this.trackW,
         trackH: Int = this.trackH
      ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutScreen.SliderRegion {
         return AircraftLoadoutScreen.SliderRegion(storeId, option, trackX, trackY, trackW, trackH)
      }

      public override fun toString(): String {
         return "SliderRegion(storeId=${this.storeId}, option=${this.option}, trackX=${this.trackX}, trackY=${this.trackY}, trackW=${this.trackW}, trackH=${this.trackH})"
      }

      public override fun hashCode(): Int {
         return (
                  (((this.storeId.hashCode() * 31 + this.option.hashCode()) * 31 + Integer.hashCode(this.trackX)) * 31 + Integer.hashCode(this.trackY)) * 31
                     + Integer.hashCode(this.trackW)
               )
               * 31
            + Integer.hashCode(this.trackH)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutScreen.SliderRegion) {
            return false
         } else {
            val var2: AircraftLoadoutScreen.SliderRegion = other as AircraftLoadoutScreen.SliderRegion
            if (!(this.storeId == (other as AircraftLoadoutScreen.SliderRegion).storeId)) {
               return false
            } else if (!(this.option == var2.option)) {
               return false
            } else if (this.trackX != var2.trackX) {
               return false
            } else if (this.trackY != var2.trackY) {
               return false
            } else if (this.trackW != var2.trackW) {
               return false
            } else {
               return this.trackH == var2.trackH
            }
         }
      }
   }
}
