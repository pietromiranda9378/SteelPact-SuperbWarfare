package com.atsuishio.superbwarfare.client.aircraft

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry
import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures
import com.atsuishio.superbwarfare.api.aircraft.AircraftMissileLaunchers
import com.atsuishio.superbwarfare.api.aircraft.AircraftSightPolicy
import com.atsuishio.superbwarfare.client.VehicleActionInputClient
import com.atsuishio.superbwarfare.client.camera.FixedWingDynamicCamera
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController
import com.atsuishio.superbwarfare.client.flightdisplay.AircraftSensorDisplay
import com.atsuishio.superbwarfare.client.flightdisplay.RwrDisplayState
import com.atsuishio.superbwarfare.client.input.VehicleKeyMapping
import com.atsuishio.superbwarfare.client.renderer.FriendlyVehicleMarker
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.InputConstants.Key
import com.mojang.blaze3d.platform.InputConstants.Type
import java.util.ArrayList
import java.util.Arrays
import java.util.HashMap
import java.util.Locale
import java.util.UUID
import net.minecraft.client.Camera
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut
import net.minecraftforge.client.event.InputEvent.MouseScrollingEvent
import net.minecraftforge.client.event.InputEvent.MouseButton.Pre
import net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles
import net.minecraftforge.client.settings.KeyModifier
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.RenderTickEvent
import net.minecraftforge.event.level.LevelEvent.Unload
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix4d
import org.joml.Vector3d
import org.joml.Vector3f
import org.joml.Vector4d

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object AircraftArmamentClient {
   private final val cache: AircraftArmamentStateCache = AircraftArmamentStateCache()
   private final var level: Any?
   private final var podVehicle: VehicleEntity?
   private final var previousView: CameraType?
   private final var exitPending: UUID?
   private final val monitorView: AircraftPodViewState = AircraftPodViewState()
   private final val aim: AircraftPodStabilizer = AircraftPodStabilizer()
   private final var podZoom: Double = 1.0
   private final var podStabilized: Boolean
   private final var stabilizePending: Boolean
   private final var stillFrames: Int
   private final var lastDesignateMs: Long
   private final var holdId: Long
   private final var holdStartNanos: Long
   private final var holdVehicle: UUID?
   private const val HOLD_NANOS: Long = 250000000L
   private final var podMark: Int
   private final var stabilizeRequest: Long
   private final var lockTargetEntity: Entity?
   private final var selectedPair: String?
   private final var selectedOwner: UUID?
   private const val REJECT_LOG_INTERVAL_NANOS: Long = 5000000000L
   private final val lastRejectLogNanos: HashMap<String, Long> = HashMap()
   private final var sightZoom: Double = 4.0
   private final var sightWasActive: Boolean
   private final var sightVehicle: VehicleEntity?
   private final var sightExitTick: Long = -4611686018427387904L
   private final var commandWasActive: Boolean
   private const val STABILIZE_SETTLE_FRAMES: Int = 6
   private const val STABILIZE_MIN_INTERVAL_MS: Long = 100L
   private final var lastStabilizeMs: Long
   private final var podSlewedSinceDesignate: Boolean

   private fun pilot(): VehicleEntity? {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.player == null) {
         return null
      } else {
         val player: LocalPlayer = mc.player
         val it: Entity = mc.player.getVehicle()
         val var10000: VehicleEntity = it as? VehicleEntity
         if ((it as? VehicleEntity) == null) {
            return null
         } else {
            if (player.isAlive() && !player.isSpectator() && !var10000.isRemoved() && !var10000.isWreck() && var10000.level() === mc.level) {
               run label73@{
                  val seat: Int = var10000.getSeatIndex(player as Entity)
                  label50@
                  if (seat != 0 || var10000.getNthEntity(0) != player) {
                     if (seat > 0) {
                        val var9: UUID = var10000.getUUID()
                        val var10: JsonObject = getState(var9)
                        if (AircraftMissileLaunchers.isWeaponSeat(if (var10 != null) var10.getAsJsonObject("Definition") else null, seat)
                           || seat == var10000.sightSeatIndex()) {
                           break@label50
                        }
                     }

                     var11 = false
                     return@label73
                  }

                  var11 = true
               }

               if (var11) {
                  return if (true) var10000 else null
               }
            }

            return if (false) var10000 else null
         }
      }
   }

   internal fun operatedVehicle(): VehicleEntity? {
      return this.pilot()
   }

   private fun seatedPilot(vehicle: VehicleEntity): Boolean {
      val var10000: LocalPlayer = Minecraft.getInstance().player
      return var10000 != null && vehicle.getSeatIndex(var10000 as Entity) == 0
   }

   public fun controlsActive(): Boolean {
      if (Minecraft.getInstance().screen == null && Minecraft.getInstance().isWindowActive()) {
         val var10000: VehicleEntity = this.pilot()
         if (var10000 != null && getVehicleSnapshot(var10000) != null) {
            return true
         }
      }

      return false
   }

   public fun legacyStoreControlsActive(): Boolean {
      if (this.controlsActive()) {
         val var10000: VehicleEntity = this.pilot()
         if (var10000 != null && !var10000.usesGroundVehicleWeaponScheme()) {
            return true
         }
      }

      return false
   }

   public fun rearmControlsActive(): Boolean {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.screen == null && mc.isWindowActive()) {
         val var10000: VehicleEntity = this.pilot()
         if (var10000 == null) {
            return false
         } else {
            return this.seatedPilot(var10000) && AircraftCountermeasures.Companion.isAircraft(var10000)
         }
      } else {
         return false
      }
   }

   private fun sightServerOn(vehicle: VehicleEntity): Boolean {
      val var10000: UUID = vehicle.getUUID()
      val var4: JsonObject = getState(var10000)
      if (var4 != null) {
         val var5: JsonElement = var4.get("SightActive")
         if (var5 != null) {
            return var5.isJsonPrimitive() && var5.getAsJsonPrimitive().isBoolean() && var5.getAsBoolean()
         }
      }

      return false
   }

   @JvmStatic
   public fun isSightActive(vehicle: VehicleEntity?): Boolean {
      if (vehicle != null && INSTANCE.pilot() === vehicle && vehicle.sightSeatIndex() >= 0 && INSTANCE.sightServerOn(vehicle)) {
         val mc: Minecraft = Minecraft.getInstance()
         return mc.options.getCameraType() === CameraType.FIRST_PERSON
            && mc.screen !is AircraftLoadoutScreen
            && !VehicleFreeCameraController.hasPresentation(mc.player as Player, vehicle)
            && !AircraftTvClient.activeFor(vehicle)
      } else {
         return false
      }
   }

   @JvmStatic
   public fun sightMagnification(vehicle: VehicleEntity): Double? {
      return if (isSightActive(vehicle))
         RangesKt.coerceIn(sightZoom, 2.0, RangesKt.coerceAtLeast(AircraftSightPolicy.zoomLimit(vehicle.sightMaxZoom()), 2.0))
         else
         null
   }

   private fun sightTick(vehicle: VehicleEntity?) {
      val mc: Minecraft = Minecraft.getInstance()
      if (sightVehicle != null) {
         val var5: VehicleEntity = sightVehicle
         val var10000: VehicleEntity = if (sightVehicle != vehicle) sightVehicle else null
         if ((if (sightVehicle != vehicle) sightVehicle else null) != null) {
            var10000.clientSightSeat = -1
         }
      }

      sightVehicle = vehicle
      val active: Boolean = isSightActive(vehicle)
      if (vehicle != null) {
         vehicle.clientSightSeat = if (active) vehicle.sightSeatIndex() else -1
      }

      if (active && !sightWasActive) {
         if (mc.player != null) {
            if (vehicle != null) {
               vehicle.alignRiderLookToHull(mc.player as Entity)
            }
         }
      }

      sightWasActive = active
      if (vehicle != null && !active && this.sightServerOn(vehicle) && mc.screen == null) {
         val now: Long = vehicle.level().getGameTime()
         if (now - sightExitTick >= 10L) {
            sightExitTick = now
            val var12: JsonObject = JsonObject()
            var12.addProperty("Active", false)
            this.request("SIGHT", var12)
         }
      }
   }

   @JvmStatic
   public fun getState(id: UUID): JsonObject? {
      val var10000: AircraftArmamentStateCache.Entry = cache.get(id)
      return if (var10000 != null) var10000.getJson() else null
   }

   @JvmStatic
   public fun getSnapshot(id: UUID): AircraftArmamentSnapshot? {
      val var10000: AircraftArmamentStateCache.Entry = cache.get(id)
      return if (var10000 != null) var10000.getSnapshot() else null
   }

   @JvmStatic
   public fun getVehicleSnapshot(vehicle: VehicleEntity): AircraftArmamentSnapshot? {
      val var10000: AircraftArmamentStateCache = cache
      val var10001: UUID = vehicle.getUUID()
      val var4: AircraftArmamentStateCache.Entry = var10000.get(var10001)
      if (var4 != null) {
         val var5: AircraftArmamentSnapshot = var4.getSnapshot()
         if (var5 != null) {
            return if (level === vehicle.level() && var5.getEntityId() == vehicle.getId()) var5 else null
         }
      }

      return null
   }

   @JvmStatic
   public fun getAllStoreBones(id: UUID): Set<String> {
      val var10000: AircraftArmamentStateCache.Entry = cache.get(id)
      if (var10000 != null) {
         val var1: java.util.Set = var10000.getAllBones()
         if (var1 != null) {
            return var1
         }
      }

      return SetsKt.emptySet()
   }

   @JvmStatic
   public fun getVisibleStoreBones(id: UUID): Set<String> {
      val var10000: AircraftArmamentStateCache.Entry = cache.get(id)
      if (var10000 != null) {
         val var1: java.util.Set = var10000.getVisibleBones()
         if (var1 != null) {
            return var1
         }
      }

      return SetsKt.emptySet()
   }

   @JvmStatic
   public fun getCatalogueRevision(id: UUID): Long {
      val var10000: AircraftArmamentStateCache.Entry = cache.get(id)
      return if (var10000 != null) var10000.getCatalogueRevision() else -1L
   }

   @JvmStatic
   public fun receive(json: JsonObject) {
      val mc: Minecraft = Minecraft.getInstance()
      if (!mc.isSameThread()) {
         mc.execute(AircraftArmamentClient::receive$lambda$9)
      } else if (mc.level != null) {
         INSTANCE.syncLevel()
         AircraftTargetReach.install()
         if (json.has("RwrThreats")) {
            val var32: Entity = if (mc.player != null) mc.player.getVehicle() else null
            val var99: VehicleEntity = var32 as? VehicleEntity
            if ((var32 as? VehicleEntity) != null) {
               val var100: JsonElement = json.get("Vehicle")
               if ((if (var100 != null) var100.getAsString() else null) == var99.getUUID().toString()) {
                  val var101: JsonElement = json.get("EntityId")
                  if (var101 != null && var101.getAsInt() == var99.getId()) {
                     RwrDisplayState.Companion.receiveServerThreats(var99, json)
                     return
                  }
               }
            }
         } else if (json.has("Rearm")) {
            val var31: Entity = if (mc.player != null) mc.player.getVehicle() else null
            val var96: VehicleEntity = var31 as? VehicleEntity
            if ((var31 as? VehicleEntity) != null) {
               val var97: JsonElement = json.get("Vehicle")
               if ((if (var97 != null) var97.getAsString() else null) == var96.getUUID().toString()) {
                  val var98: JsonElement = json.get("EntityId")
                  if (var98 != null && var98.getAsInt() == var96.getId()) {
                     AircraftRearmClient.receive(json)
                     return
                  }
               }
            }
         } else if (json.has("SensorFeed")) {
            val var93: VehicleEntity = INSTANCE.pilot()
            if (var93 != null) {
               val var94: JsonElement = json.get("Vehicle")
               if ((if (var94 != null) var94.getAsString() else null) == var93.getUUID().toString()) {
                  val var95: JsonElement = json.get("EntityId")
                  if (var95 != null && var95.getAsInt() == var93.getId()) {
                     AircraftSensorDisplay.INSTANCE.receive(json, var93)
                     return
                  }
               }
            }
         } else if (json.has("StabilizePoint")) {
            val var88: VehicleEntity = INSTANCE.pilot()
            if (var88 != null) {
               if (isPodActive(var88)) {
                  val var89: JsonElement = json.get("Vehicle")
                  if ((if (var89 != null) var89.getAsString() else null) == var88.getUUID().toString()) {
                     val var90: JsonElement = json.get("EntityId")
                     if (var90 != null && var90.getAsInt() == var88.getId()) {
                        val var91: JsonElement = json.get("StabilizeRequest")
                        if (var91 != null && var91.getAsLong() == stabilizeRequest) {
                           val var92: Vec3 = AircraftArmamentRegistry.INSTANCE.vector(json.get("StabilizePoint"))
                           if (var92 == null) {
                              return
                           }

                           aim.designate(var92)
                           podStabilized = true
                           return
                        }
                     }
                  }
               }
            }
         } else if (json.has("TvMunition")) {
            val var85: VehicleEntity = INSTANCE.pilot()
            if (var85 != null) {
               val var86: JsonElement = json.get("Vehicle")
               if ((if (var86 != null) var86.getAsString() else null) == var85.getUUID().toString()) {
                  val var87: JsonElement = json.get("EntityId")
                  if (var87 != null && var87.getAsInt() == var85.getId()) {
                     monitorView.exit()
                     INSTANCE.leavePod()
                     AircraftTvClient.INSTANCE.begin(json, var85)
                     return
                  }
               }
            }
         } else {
            var previousEntry: Boolean
            try {
               val var63: JsonElement = json.get("Open")
               val var64: Boolean
               if (var63 == null) {
                  var64 = false
               } else {
                  if (!var63.isJsonPrimitive() || !var63.getAsJsonPrimitive().isBoolean()) {
                     throw IllegalArgumentException("Failed requirement.".toString())
                  }

                  var64 = var63.getAsBoolean()
               }

               previousEntry = var64
            } catch (var22: RuntimeException) {
               val var10000: AircraftArmamentClient = INSTANCE
               var var10002: java.lang.String = var22.getMessage()
               if (var10002 == null) {
                  var10002 = var22.getClass().getSimpleName()
               }

               var10002 = "invalid Open flag: $var10002"
               var10000.logRejectedReply(null, var10002, mc)
               return
            }

            var var65: VehicleEntity = INSTANCE.pilot()
            val var67: AircraftArmamentStateCache.Entry
            if (var65 != null) {
               val var66: AircraftArmamentStateCache = cache
               val var10001: UUID = var65.getUUID()
               var67 = var66.get(var10001)
            } else {
               var67 = null
            }

            var previousPointRevision: Long
            run label443@{
               previousPointRevision = if (var67 != null) var67.getPointRevision() else -1L
               if (var67 != null) {
                  val var68: AircraftArmamentSnapshot = var67.getSnapshot()
                  if (var68 != null) {
                     var69 = var68.getDesignationMarks()
                     return@label443
                  }
               }

               var69 = null
            }

            if (var69 == null) {
               var69 = CollectionsKt.emptyList()
            }

            val var37: AircraftArmamentStateCache.ReceiveResult = cache.receiveResult(json)
            if (var37 is AircraftArmamentStateCache.ReceiveResult.Accepted) {
               val var36: AircraftArmamentStateCache.Entry = (var37 as AircraftArmamentStateCache.ReceiveResult.Accepted).getEntry()
               val var38: AircraftArmamentSnapshot = var36.getSnapshot()
               var65 = INSTANCE.pilot()
               if (var65 != null) {
                  if (var65.getUUID() == var38.getVehicle() && var65.getId() == var38.getEntityId()) {
                     val seek: AircraftSeekView = var38.getSeek()
                     if (!((if (lockTargetEntity != null) lockTargetEntity.getUUID() else null) == (if (seek != null) seek.getTarget() else null))
                        || lockTargetEntity != null && lockTargetEntity.isRemoved()) {
                        run label424@{
                           if (seek != null) {
                              val var72: UUID = seek.getTarget()
                              if (var72 != null) {
                                 val designate: UUID = var72
                                 if (mc.level != null) {
                                    val var74: java.lang.Iterable = mc.level.entitiesForRendering()
                                    if (var74 != null) {
                                       val `element$iv`: java.util.Iterator = var74.iterator()

                                       while (true) {
                                          if (`element$iv`.hasNext()) {
                                             val it: Any = `element$iv`.next()
                                             if (!((it as Entity).getUUID() == designate)) {
                                                continue
                                             }

                                             var75 = it
                                             break
                                          }

                                          var75 = null
                                          break
                                       }

                                       var73 = var75 as Entity
                                       return@label424
                                    }
                                 }

                                 var73 = null
                                 return@label424
                              }
                           }

                           var73 = null
                        }

                        lockTargetEntity = var73
                     }

                     val var76: JsonElement = json.get("Track")
                     val var77: Boolean = var76 != null && var76.isJsonPrimitive() && var76.getAsJsonPrimitive().isBoolean() && var76.getAsBoolean()
                     val marks: java.util.List = var38.getDesignationMarks()
                     var var39: Any = null
                     if (var36.getPointRevision() > previousPointRevision) {
                        if (!var77) {
                           val var78: Int = AircraftDesignationMark.Companion.designated(var69, marks)
                           if (var78 != null) {
                              val var48: Int = var78.toInt()
                              podSlewedSinceDesignate = false
                              podMark = var48
                              var39 = var48
                           }
                        }

                        podMark = RangesKt.coerceIn(podMark, 0, RangesKt.coerceAtLeast(marks.size() - 1, 0))
                        if (var77 && !podSlewedSinceDesignate) {
                           val var79: AircraftDesignationMark = CollectionsKt.getOrNull(marks, podMark) as AircraftDesignationMark
                           if (var79 != null && !INSTANCE.followedLocally(var79)) {
                              var39 = podMark
                           }
                        }
                     }

                     if (var39 != null) {
                        val var81: AircraftDesignationMark = CollectionsKt.getOrNull(marks, (var39 as java.lang.Number).toInt()) as AircraftDesignationMark
                        if (var81 != null) {
                           val var82: AircraftDesignationMark = if (isPodActive(var65)) var81 else null
                           if (var82 != null) {
                              aim.designate(var82.getPosition())
                              podStabilized = true
                              val var62: Int = stabilizeRequest++
                           }
                        }
                     }

                     if (!(selectedOwner == var38.getVehicle())) {
                        selectedOwner = var38.getVehicle()
                        selectedPair = null
                     }

                     val var41: java.lang.Iterable = var38.getDefinition().getMounts()
                     var var83: Boolean
                     if (var41 is java.util.Collection && (var41 as java.util.Collection).isEmpty()) {
                        var83 = true
                     } else {
                        val var50: java.util.Iterator = var41.iterator()

                        while (true) {
                           if (!var50.hasNext()) {
                              var83 = true
                              break
                           }

                           if ((var50.next() as AircraftMountView).getId() == selectedPair) {
                              var83 = false
                              break
                           }
                        }
                     }

                     if (var83) {
                        val var84: AircraftMountView = CollectionsKt.firstOrNull(var38.getDefinition().getMounts()) as AircraftMountView
                        selectedPair = if (var84 != null) var84.getId() else null
                     }

                     if (!var38.getPodActive()) {
                        if (exitPending == var38.getVehicle()) {
                           exitPending = null
                        }

                        monitorView.exit()
                        INSTANCE.leavePod()
                     }

                     val var42: AircraftLoadoutScreen = mc.screen as? AircraftLoadoutScreen
                     if (json.has("Definition")) {
                        if (var42 != null) {
                           var42.accept(var38)
                        }
                     }

                     if (previousEntry) {
                        if (var42 == null) {
                           monitorView.exit()
                           INSTANCE.leavePod()
                           val var47: AircraftLoadoutScreen = AircraftLoadoutScreen(var38)
                           mc.setScreen(var47)
                           if (!StringsKt.isBlank(var38.getMessage())) {
                              var47.notify(var38.getMessage(), var38.getMessageError())
                           }
                        } else if (!StringsKt.isBlank(var38.getMessage())) {
                           var42.notify(var38.getMessage(), var38.getMessageError())
                        }
                     } else if (!StringsKt.isBlank(var38.getMessage()) && json.has("Definition")) {
                        if (var42 != null) {
                           var42.notify(var38.getMessage(), var38.getMessageError())
                        } else if (mc.player != null) {
                           mc.player.displayClientMessage(Component.literal(var38.getMessage()) as Component, true)
                        }
                     }
                  }
               }
            } else if (var37 is AircraftArmamentStateCache.ReceiveResult.Stale) {
               Mod.LOGGER
                  .debug(
                     "Ignored stale aircraft armament snapshot for {}: {}",
                     (var37 as AircraftArmamentStateCache.ReceiveResult.Stale).getVehicle(),
                     (var37 as AircraftArmamentStateCache.ReceiveResult.Stale).getReason()
                  )
            } else if (var37 is AircraftArmamentStateCache.ReceiveResult.Rejected) {
               val var70: AircraftArmamentClient = INSTANCE
               val var102: UUID = (var37 as AircraftArmamentStateCache.ReceiveResult.Rejected).getVehicle()
               val var104: java.lang.String = (var37 as AircraftArmamentStateCache.ReceiveResult.Rejected).getReason()
               var70.logRejectedReply(var102, var104, mc)
            } else {
               throw NoWhenBranchMatchedException()
            }
         }
      }
   }

   private fun logRejectedReply(vehicleId: UUID?, reason: String, mc: Minecraft) {
      val now: Long = System.nanoTime()
      val last: java.lang.Long = lastRejectLogNanos.get(reason)
      if (last == null || now - last >= 5000000000L) {
         lastRejectLogNanos.put(reason, now)
         var var10002: Any = vehicleId
         if (vehicleId == null) {
            var10002 = "unknown"
         }

         Mod.LOGGER.error("Rejected aircraft armament snapshot for {}: {}", var10002, reason)
      }

      val var9: Screen = mc.screen
      val var10000: AircraftLoadoutScreen = mc.screen as? AircraftLoadoutScreen
      if ((mc.screen as? AircraftLoadoutScreen) != null) {
         if (vehicleId == null || var10000.getVehicleId() == vehicleId) {
            var10000.notify("Server reply rejected: $reason. Loadout may be out of sync, reopen the menu.", true)
         }
      }
   }

   private fun followedLocally(mark: AircraftDesignationMark): Boolean {
      val var10000: Int = mark.getEntityId()
      val var5: Entity
      if (var10000 != null) {
         val it: Int = var10000.toInt()
         val var4: ClientLevel = Minecraft.getInstance().level
         var5 = if (var4 != null) var4.getEntity(it) else null
      } else {
         var5 = null
      }

      return var5 != null
   }

   private fun commitHold(add: Boolean) {
      if (holdVehicle != null) {
         val var2: JsonObject = JsonObject()
         var2.addProperty("Hold", holdId)
         var2.addProperty("Mode", if (add) "Add" else "Primary")
         this.request("DESIGNATE_COMMIT", var2)
         holdVehicle = null
      }
   }

   private fun updateHold() {
      if (holdVehicle != null) {
         val id: UUID = holdVehicle
         val var10000: VehicleEntity = this.pilot()
         if (!((if (var10000 != null) var10000.getUUID() else null) == id)) {
            holdVehicle = null
         } else {
            if (System.nanoTime() - holdStartNanos >= 250000000L) {
               this.commitHold(true)
            } else if (!this.controlsActive()) {
               this.commitHold(false)
            }
         }
      }
   }

   private fun release(key: Key) {
      if (holdVehicle != null && AircraftArmamentKeys.DESIGNATE.getKey() == key) {
         this.commitHold(System.nanoTime() - holdStartNanos >= 250000000L)
      }
   }

   public fun request(operation: String, payload: JsonObject = JsonObject()): Boolean {
      val var10000: VehicleEntity = this.pilot()
      if (var10000 == null) {
         return false
      } else if (payload.toString().length() > 16384) {
         val var4: LocalPlayer = Minecraft.getInstance().player
         if (var4 != null) {
            var4.displayClientMessage(Component.literal("Aircraft request exceeds its safe size limit") as Component, true)
         }

         return false
      } else {
         val var10001: UUID = var10000.getUUID()
         return AircraftArmamentNetwork.request(operation, var10001, payload)
      }
   }

   public fun podManualMask(): Int {
      if (this.controlsActive() && Minecraft.getInstance().mouseHandler.isMouseGrabbed()) {
         var mask: Int = 0
         var index: Int = 0

         for (int var3 = AircraftArmamentKeys.flightMappings.length; index < var3; index++) {
            val mapping: VehicleKeyMapping = AircraftArmamentKeys.flightMappings[index]
            if (AircraftArmamentKeys.flightMappings[index].isDown() && mapping.isConflictContextAndModifierActive()) {
               mask |= 1 shl index
            }
         }

         return mask
      } else {
         return 0
      }
   }

   public fun legacyPodAxes(vehicle: VehicleEntity): Vec2 {
      return AircraftPodAim.Companion.legacyAxes(this.podManualMask(), vehicle.getMouseSensitivity())
   }

   @JvmStatic
   public fun isPodActive(vehicle: VehicleEntity?): Boolean {
      if (vehicle != null
         && podVehicle === vehicle
         && INSTANCE.pilot() === vehicle
         && !(exitPending == vehicle.getUUID())
         && Minecraft.getInstance().options.getCameraType() === CameraType.FIRST_PERSON
         && !VehicleFreeCameraController.hasPresentation(Minecraft.getInstance().player as Player, vehicle)) {
         val var10000: AircraftArmamentSnapshot = getVehicleSnapshot(vehicle)
         if (var10000 != null && var10000.getPodActive() && var10000.getDefinition().getPod() != null) {
            return true
         }
      }

      return false
   }

   private fun leavePod() {
      val mc: Minecraft = Minecraft.getInstance()
      if (podVehicle != null) {
         val vehicle: VehicleEntity = podVehicle
         val var10000: AircraftArmamentSnapshot = getVehicleSnapshot(podVehicle)
         if (var10000 != null) {
            val var13: AircraftDefinitionView = var10000.getDefinition()
            if (var13 != null) {
               val var14: AircraftPodView = var13.getPod()
               if (var14 != null) {
                  val var15: Vec3 = INSTANCE.podOrigin(vehicle, mc.getFrameTime())
                  if (var15 != null) {
                     AircraftSensorDisplay.INSTANCE
                        .rememberPodLine(vehicle, aim.direction(var14, vehicle.getVehicleTransform(mc.getFrameTime()), var15), mc.getFrameTime())
                  }
               }
            }
         }
      }

      val leavingActivePod: Boolean = podVehicle != null
      if (podVehicle != null && mc.options.getCameraType() === CameraType.FIRST_PERSON) {
         if (previousView != null) {
            mc.options.setCameraType(previousView)
         }
      }

      podVehicle = null
      previousView = null
      aim.reset()
      podZoom = 1.0
      podStabilized = false
      val var3: Int = stabilizeRequest++
      stabilizePending = false
      if (leavingActivePod) {
         FixedWingDynamicCamera.INSTANCE.reset()
      }
   }

   private fun syncLevel() {
      val current: ClientLevel = Minecraft.getInstance().level
      if (level != current) {
         FriendlyVehicleMarker.INSTANCE.clear()
         AircraftLoadoutHologramState.clear()
         this.leavePod()
         cache.clear()
         level = current
         monitorView.sync(null)
         selectedOwner = null
         selectedPair = null
         exitPending = null
         lastRejectLogNanos.clear()
         AircraftSeekerHud.INSTANCE.reset()
         lockTargetEntity = null
         AircraftRearmClient.clear()
      }
   }

   private fun manualCommand(vehicle: VehicleEntity?, state: AircraftArmamentSnapshot?) {
      if (vehicle != null && state != null && this.controlsActive() && !Minecraft.getInstance().isPaused()) {
         val yaw: java.lang.Iterable = state.getSelections().values()
         var var17: Boolean
         if (yaw is java.util.Collection && (yaw as java.util.Collection).isEmpty()) {
            var17 = true
         } else {
            run label69@{
               for (Object element$iv : $this$none$iv) {
                  val var10000: AircraftStoreView = state.getStores().get(`$this$manualCommand_u24lambda_u2428` as java.lang.String)
                  if ((if (var10000 != null) var10000.getGuidanceMode() else null) == "MCLOS") {
                     var17 = false
                     return@label69
                  }
               }

               var17 = true
            }
         }

         if (!var17) {
            if (vehicle.level().getGameTime() % 2L != 0L) {
               return
            }

            val var13: Int = manualCommand$held(AircraftArmamentKeys.COMMAND_RIGHT) - manualCommand$held(AircraftArmamentKeys.COMMAND_LEFT)
            val var14: Int = manualCommand$held(AircraftArmamentKeys.COMMAND_UP) - manualCommand$held(AircraftArmamentKeys.COMMAND_DOWN)
            if (var13 != 0 || var14 != 0 || commandWasActive) {
               val var15: JsonObject = JsonObject()
               var15.addProperty("Yaw", var13)
               var15.addProperty("Pitch", var14)
               this.request("COMMAND", var15)
            }

            commandWasActive = var13 != 0 || var14 != 0
            return
         }
      }

      commandWasActive = false
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         this.syncLevel()
         val mc: Minecraft = Minecraft.getInstance()
         this.updateHold()
         val vehicle: VehicleEntity = this.pilot()
         val state: AircraftArmamentSnapshot = if (vehicle != null) getVehicleSnapshot(vehicle) else null
         this.sightTick(vehicle)
         this.manualCommand(vehicle, state)
         val jettisonAction: ResourceLocation = ResourceLocation("superbwarfare:jettison_stores")
         if (vehicle != null && this.seatedPilot(vehicle) && mc.screen == null && mc.isWindowActive()) {
            VehicleActionInputClient.sync$default(
               vehicle,
               jettisonAction,
               ModKeyMappings.AIRCRAFT_JETTISON_STORES.isDown() && ModKeyMappings.AIRCRAFT_JETTISON_STORES.isConflictContextAndModifierActive(),
               null,
               8,
               null
            )
         } else {
            VehicleActionInputClient.clear(jettisonAction)
         }

         if (vehicle == null) {
            lockTargetEntity = null
         }

         AircraftSeekerSounds.INSTANCE
            .update(if (vehicle != null && mc.screen == null && mc.isWindowActive()) (if (state != null) state.getSeek() else null) else null)
         val var15: Boolean = vehicle != null && AircraftSensorDisplay.has(vehicle)
         var var26: AircraftPodViewState = monitorView
         val var10001: VehicleEntity
         if (vehicle != null) {
            run label134@{
               if (var15) {
                  run label131@{
                     if (state != null) {
                        val var27: AircraftDefinitionView = state.getDefinition()
                        if (var27 != null) {
                           var28 = var27.getPod()
                           return@label131
                        }
                     }

                     var28 = null
                  }

                  if (var28 != null) {
                     var29 = true
                     return@label134
                  }
               }

               var29 = false
            }

            var26 = monitorView
            var10001 = if (var29) vehicle else null
         } else {
            var10001 = null
         }

         var26.sync(var10001)
         if (!var15 || monitorView.getRequested() && !AircraftTvClient.activeFor(vehicle)) {
            if (vehicle != null
               && state != null
               && state.getPodActive()
               && !(exitPending == vehicle.getUUID())
               && VehicleFreeCameraController.hasPresentation(mc.player as Player, vehicle)) {
               exitPending = vehicle.getUUID()
               this.leavePod()
               if (var15) {
                  monitorView.exit()
                  exitPending = null
               } else {
                  val var18: JsonObject = JsonObject()
                  var18.addProperty("Active", false)
                  this.request("POD", var18)
               }
            } else if (vehicle != null
               && state != null
               && state.getPodActive()
               && state.getDefinition().getPod() != null
               && !(exitPending == vehicle.getUUID())) {
               if (podVehicle != null && podVehicle != vehicle) {
                  this.leavePod()
               }

               if (podVehicle == null) {
                  previousView = mc.options.getCameraType()
                  podVehicle = vehicle
                  mc.options.setCameraType(CameraType.FIRST_PERSON)
                  val var16: AircraftPodView = state.getDefinition().getPod()
                  var var30: Vec3 = cameraPosition(vehicle, 1.0F)
                  if (var30 == null) {
                     var30 = vehicle.position()
                  }

                  val var31: AircraftPodStabilizer = aim
                  val var10002: Matrix4d = vehicle.getVehicleTransform(1.0F)
                  var31.begin(var16, var10002, var30)
                  podMark = 0
                  podSlewedSinceDesignate = false
                  val var32: Vec3 = state.getPoint()
                  if (var32 != null) {
                     aim.designate(var32)
                     podStabilized = true
                  } else {
                     val var21: AircraftArmamentClient = this
                     stabilizePending = true
                     stillFrames = 0
                  }
               } else if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
                  exitPending = vehicle.getUUID()
                  this.leavePod()
                  if (var15) {
                     monitorView.exit()
                     exitPending = null
                  } else {
                     val var17: JsonObject = JsonObject()
                     var17.addProperty("Active", false)
                     this.request("POD", var17)
                  }
               }
            } else {
               this.leavePod()
            }
         } else {
            this.leavePod()
         }
      }
   }

   @SubscribeEvent
   public fun renderTick(event: RenderTickEvent) {
      if (event.phase === Phase.START) {
         if (podVehicle != null) {
            val vehicle: VehicleEntity = podVehicle
            if (isPodActive(podVehicle)) {
               val mc: Minecraft = Minecraft.getInstance()
               if (mc.screen == null && mc.isWindowActive() && mc.mouseHandler.isMouseGrabbed()) {
                  val var10000: AircraftArmamentSnapshot = getVehicleSnapshot(vehicle)
                  if (var10000 != null) {
                     val var12: AircraftPodView = var10000.getDefinition().getPod()
                     if (var12 != null) {
                        val var13: Vec3 = cameraPosition(vehicle, event.renderTickTime)
                        if (var13 != null) {
                           if (!podSlewedSinceDesignate) {
                              val var14: AircraftDesignationMark = CollectionsKt.getOrNull(var10000.getDesignationMarks(), podMark) as AircraftDesignationMark
                              if (var14 != null) {
                                 val var15: AircraftDesignationMark = if (this.followedLocally(var14)) var14 else null
                                 if (var15 != null) {
                                    aim.designate(var15.display(mc.level as Level, event.renderTickTime))
                                 }
                              }
                           }

                           if (aim.sample(
                              mc.mouseHandler.xpos(),
                              mc.mouseHandler.ypos(),
                              RangesKt.coerceIn(vehicle.getMouseSensitivity(), 0.01, 2.0),
                              podZoom,
                              var12,
                              vehicle.getVehicleTransform(event.renderTickTime),
                              var13
                           )) {
                              stabilizePending = true
                              stillFrames = 0
                              podSlewedSinceDesignate = true
                           } else if (stabilizePending) {
                              stillFrames++
                              if (stillFrames >= 6
                                 && System.currentTimeMillis() - lastDesignateMs > 400L
                                 && System.currentTimeMillis() - lastStabilizeMs >= 100L) {
                                 stabilizePending = false
                                 lastStabilizeMs = System.currentTimeMillis()
                                 this.requestStabilize(vehicle, event.renderTickTime)
                              }
                           }
                        }
                     }
                  }
               } else {
                  aim.resetCursor()
               }
            }
         }
      }
   }

   private fun requestStabilize(vehicle: VehicleEntity, partial: Float) {
      val var3: Int = stabilizeRequest++
      val var17: JsonObject = JsonObject()
      var17.addProperty("Pod", true)
      var17.addProperty("StabilizeRequest", stabilizeRequest)
      var var10000: Vec3 = INSTANCE.podDirection(vehicle, partial)
      if (var10000 != null) {
         val var8: JsonArray = JsonArray()
         var8.add(var10000.x)
         var8.add(var10000.y)
         var8.add(var10000.z)
         var17.add("Direction", var8 as JsonElement)
      }

      var10000 = cameraPosition(vehicle, partial)
      if (var10000 != null) {
         val var20: JsonArray = JsonArray()
         var20.add(var10000.x)
         var20.add(var10000.y)
         var20.add(var10000.z)
         var17.add("Origin", var20 as JsonElement)
      }

      this.request("STABILIZE", var17)
   }

   private fun boundKeyMatches(mapping: VehicleKeyMapping, key: Key): Boolean {
      return !(key == InputConstants.UNKNOWN)
         && mapping.getKey() == key
         && (mapping.getKeyModifier() === KeyModifier.NONE || mapping.getKeyModifier().isActive(null))
   }

   private fun press(key: Key, action: Int) {
      if (action == 1) {
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.screen == null && mc.isWindowActive()) {
            val player: LocalPlayer = mc.player
            val vehicle: Entity = if (mc.player != null) mc.player.getVehicle() else null
            val ridden: VehicleEntity = vehicle as? VehicleEntity
            if ((vehicle as? VehicleEntity) != null
               && mc.player.isAlive()
               && !player.isSpectator()
               && !(vehicle as? VehicleEntity).isRemoved()
               && !(vehicle as? VehicleEntity).isWreck()
               && (vehicle as? VehicleEntity).level() === mc.level
               && !this.seatedPilot(vehicle as? VehicleEntity)) {
               if (this.boundKeyMatches(AircraftArmamentKeys.OPEN, key) && getVehicleSnapshot(ridden) != null) {
                  player.displayClientMessage(Component.literal("Only the pilot can change the loadout") as Component, true)
                  return
               }

               if (this.boundKeyMatches(AircraftArmamentKeys.REARM, key)
                  && (getVehicleSnapshot(ridden) != null || AircraftCountermeasures.Companion.isAircraft(ridden))) {
                  player.displayClientMessage(Component.literal("Only the pilot can re-arm") as Component, true)
                  return
               }
            }

            val var10000: VehicleEntity = this.pilot()
            if (var10000 != null) {
               if (AircraftArmamentKeys.REARM.isActiveAndMatches(key)) {
                  if (this.seatedPilot(var10000)) {
                     val pairs: JsonObject = JsonObject()
                     var var78: JsonObject = pairs
                     var var10001: java.lang.String = "KeyLabel"
                     val var10: java.lang.CharSequence = AircraftArmamentKeys.REARM.getTranslatedKeyMessage().getString()
                     val var10002: Any
                     if (StringsKt.isBlank(var10)) {
                        var78 = pairs
                        var10001 = "KeyLabel"
                        var10002 = "F"
                     } else {
                        var10002 = var10
                     }

                     var78.addProperty(var10001, var10002 as java.lang.String)
                     this.request("REARM", pairs)
                  }
               } else if (AircraftArmamentKeys.OPEN.isActiveAndMatches(key)) {
                  if (this.seatedPilot(var10000)) {
                     request$default(this, "OPEN", null, 2, null)
                  }
               } else if (AircraftArmamentKeys.POD.isActiveAndMatches(key) && AircraftTvClient.activeFor(var10000)) {
                  AircraftTvClient.INSTANCE.end()
               } else if (!AircraftTvClient.activeFor(var10000)) {
                  if (AircraftArmamentKeys.POD.isActiveAndMatches(key) && var10000.sightSeatIndex() >= 0) {
                     run label253@{
                        val var79: AircraftArmamentSnapshot = getVehicleSnapshot(var10000)
                        if (var79 != null) {
                           val var80: AircraftDefinitionView = var79.getDefinition()
                           if (var80 != null) {
                              var81 = var80.getPod()
                              return@label253
                           }
                        }

                        var81 = null
                     }

                     if (var81 == null) {
                        val var35: JsonObject = JsonObject()
                        var35.addProperty("Active", !INSTANCE.sightServerOn(var10000))
                        this.request("SIGHT", var35)
                        return
                     }
                  }

                  if (AircraftArmamentKeys.POD.isActiveAndMatches(key)) {
                     if (AircraftSensorDisplay.has(var10000)) {
                        monitorView.sync(var10000)
                        if (monitorView.getRequested()) {
                           monitorView.exit()
                           this.leavePod()
                        } else {
                           monitorView.enter()
                           exitPending = null
                           val var30: JsonObject = JsonObject()
                           var30.addProperty("Active", true)
                           this.request("POD", var30)
                        }
                     } else {
                        val var31: Boolean = isPodActive(var10000)
                        if (var31) {
                           exitPending = var10000.getUUID()
                           this.leavePod()
                        }

                        val `$this$indexOfFirst$iv`: JsonObject = JsonObject()
                        `$this$indexOfFirst$iv`.addProperty("Active", !var31)
                        this.request("POD", `$this$indexOfFirst$iv`)
                     }
                  } else if (AircraftArmamentKeys.DESIGNATE.isActiveAndMatches(key)) {
                     lastDesignateMs = System.currentTimeMillis()
                     this.commitHold(false)
                     val var32: Int = holdId++
                     val var36: JsonObject = JsonObject()
                     var36.addProperty("Hold", holdId)
                     val var45: AircraftSensorDisplay.View = if (isPodActive(var10000))
                        null
                        else
                        AircraftSensorDisplay.INSTANCE.podView(var10000, mc.getFrameTime())
                     val `$this$press_u24lambda_u2457_u24lambda_u2456`: Boolean = isPodActive(var10000) || var45 != null
                     var36.addProperty("Pod", `$this$press_u24lambda_u2457_u24lambda_u2456`)
                     if (`$this$press_u24lambda_u2457_u24lambda_u2456`) {
                        run label209@{
                           if (var45 != null) {
                              var82 = var45.getLook()
                              if (var82 != null) {
                                 return@label209
                              }
                           }

                           var82 = INSTANCE.podDirection(var10000, mc.getFrameTime())
                        }

                        if (var82 != null) {
                           val var15: JsonArray = JsonArray()
                           var15.add(var82.x)
                           var15.add(var82.y)
                           var15.add(var82.z)
                           var36.add("Direction", var15 as JsonElement)
                        }
                     }

                     if (`$this$press_u24lambda_u2457_u24lambda_u2456`) {
                        run label200@{
                           if (var45 != null) {
                              var83 = var45.getEye()
                              if (var83 != null) {
                                 return@label200
                              }
                           }

                           var83 = cameraPosition(var10000, mc.getFrameTime())
                        }

                        if (var83 != null) {
                           val var60: JsonArray = JsonArray()
                           var60.add(var83.x)
                           var60.add(var83.y)
                           var60.add(var83.z)
                           var36.add("Origin", var60 as JsonElement)
                        }
                     }

                     if (!`$this$press_u24lambda_u2457_u24lambda_u2456`) {
                        val firstPerson: Boolean = mc.options.getCameraType() === CameraType.FIRST_PERSON
                        val var85: Vec3
                        if (firstPerson) {
                           val var84: Pair = INSTANCE.presentedView()
                           var85 = if (var84 != null) var84.getFirst() as Vec3 else null
                        } else {
                           var85 = INSTANCE.laserNose(var10000, mc.getFrameTime())
                        }

                        var var87: Vec3
                        if (isSightActive(var10000)) {
                           val var86: Pair = INSTANCE.presentedView()
                           var87 = if (var86 != null) var86.getSecond() as Vec3 else null
                        } else {
                           var87 = null
                        }

                        if (var87 == null) {
                           var87 = if (var85 != null) FixedWingGunSight.INSTANCE.laserRay(var10000, var85) else null
                           if (var87 == null) {
                              if (firstPerson) {
                                 val var88: Pair = INSTANCE.presentedView()
                                 var87 = if (var88 != null) var88.getSecond() as Vec3 else null
                              } else {
                                 var87 = null
                              }
                           }
                        }

                        if (var85 != null && var87 != null) {
                           var36.addProperty("Camera", true)
                           var var56: JsonArray = JsonArray()
                           var56.add(var85.x)
                           var56.add(var85.y)
                           var56.add(var85.z)
                           var36.add("Origin", var56 as JsonElement)
                           var56 = JsonArray()
                           var56.add(var87.x)
                           var56.add(var87.y)
                           var56.add(var87.z)
                           var36.add("Direction", var56 as JsonElement)
                        }
                     }

                     if (this.request("DESIGNATE", var36)) {
                        holdVehicle = var10000.getUUID()
                        holdStartNanos = System.nanoTime()
                     }
                  } else if (AircraftArmamentKeys.STABILIZE.isActiveAndMatches(key) && isPodActive(var10000)) {
                     stabilizePending = false
                     this.requestStabilize(var10000, mc.getFrameTime())
                  } else if (AircraftArmamentKeys.CLEAR.isActiveAndMatches(key)) {
                     request$default(this, "CLEAR_POINT", null, 2, null)
                  } else if (AircraftArmamentKeys.CLEAR_EXTRA.isActiveAndMatches(key)) {
                     request$default(this, "CLEAR_EXTRA_POINTS", null, 2, null)
                  } else if (!var10000.usesGroundVehicleWeaponScheme() && AircraftArmamentKeys.CYCLE.isActiveAndMatches(key)) {
                     run label234@{
                        val var90: AircraftArmamentSnapshot = getVehicleSnapshot(var10000)
                        if (var90 != null) {
                           val var91: AircraftDefinitionView = var90.getDefinition()
                           if (var91 != null) {
                              var92 = var91.getMounts()
                              return@label234
                           }
                        }

                        var92 = null
                     }

                     if (var92 == null) {
                        var92 = CollectionsKt.emptyList()
                     }

                     if (!var92.isEmpty()) {
                        var var44: Int = 0
                        val var47: java.util.Iterator = var92.iterator()

                        while (true) {
                           if (!var47.hasNext()) {
                              var93 = -1
                              break
                           }

                           if ((var47.next() as AircraftMountView).getId() == selectedPair) {
                              var93 = var44
                              break
                           }

                           var44++
                        }

                        selectedPair = (var92.get((var93 + 1) % var92.size()) as AircraftMountView).getId()
                     }
                  } else if (!var10000.usesGroundVehicleWeaponScheme() && AircraftArmamentKeys.FIRE.isActiveAndMatches(key)) {
                     if (selectedPair != null) {
                        val var38: java.lang.String = selectedPair
                        val var89: AircraftArmamentClient = INSTANCE
                        val var46: JsonObject = JsonObject()
                        var46.addProperty("Pair", var38)
                        var89.request("FIRE", var46)
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun key(event: net.minecraftforge.client.event.InputEvent.Key) {
      val key: Key = InputConstants.getKey(event.getKey(), event.getScanCode())
      if (event.getAction() == 0) {
         this.release(key)
      } else {
         this.press(key, event.getAction())
      }
   }

   @SubscribeEvent
   public fun mouse(event: Pre) {
      val button: Key = Type.MOUSE.getOrCreate(event.getButton())
      if (event.getAction() == 0) {
         this.release(button)
      } else {
         this.press(button, event.getAction())
      }

      if (this.controlsActive()) {
         val var10000: VehicleKeyMapping = AircraftArmamentKeys.DESIGNATE
         val var10001: Key = Type.MOUSE.getOrCreate(event.getButton())
         if (var10000.isActiveAndMatches(var10001)) {
            event.setCanceled(true)
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public fun scroll(event: MouseScrollingEvent) {
      if (this.controlsActive() && AircraftTvClient.INSTANCE.scroll(event.getScrollDelta())) {
         event.setCanceled(true)
      } else {
         var var10000: VehicleEntity = this.pilot()
         var10000 = if (var10000 != null) (if (isSightActive(var10000)) var10000 else null) else null
         if (var10000 != null && this.controlsActive()) {
            sightZoom = RangesKt.coerceIn(
               sightZoom * Math.pow(1.25, event.getScrollDelta()), 2.0, RangesKt.coerceAtLeast(AircraftSightPolicy.zoomLimit(var10000.sightMaxZoom()), 2.0)
            )
            event.setCanceled(true)
         } else if (podVehicle != null) {
            val vehicle: VehicleEntity = podVehicle
            if (isPodActive(podVehicle) && this.controlsActive()) {
               val var10: AircraftArmamentSnapshot = getVehicleSnapshot(vehicle)
               if (var10 != null) {
                  val var11: AircraftDefinitionView = var10.getDefinition()
                  if (var11 != null) {
                     val var12: AircraftPodView = var11.getPod()
                     if (var12 != null) {
                        podZoom = RangesKt.coerceIn(podZoom * Math.pow(1.25, event.getScrollDelta()), 1.0, var12.getMaxZoom())
                        event.setCanceled(true)
                        return
                     }
                  }
               }
            }
         }
      }
   }

   private fun laserNose(vehicle: VehicleEntity, partial: Float): Vec3? {
      if (java.lang.Float.isInfinite(partial) || java.lang.Float.isNaN(partial)) {
         return null
      } else {
         val p: Vector3d = vehicle.getVehicleTransform(partial).transformPosition(Vector3d(0.0, vehicle.getBbHeight().toDouble() * 0.5, 1.0))
         val var4: Vec3 = Vec3(p.x, p.y, p.z)
         var var7: Double = var4.x
         if (!java.lang.Double.isInfinite(var4.x) && !java.lang.Double.isNaN(var7)) {
            var7 = var4.y
            if (!java.lang.Double.isInfinite(var4.y) && !java.lang.Double.isNaN(var7)) {
               var7 = var4.z
               if (!java.lang.Double.isInfinite(var4.z) && !java.lang.Double.isNaN(var7)) {
                  return if (true) var4 else null
               }
            }
         }

         return if (false) var4 else null
      }
   }

   private fun presentedView(): Pair<Vec3, Vec3>? {
      val camera: Camera = Minecraft.getInstance().gameRenderer.getMainCamera()
      if (!camera.isInitialized()) {
         return null
      } else {
         val origin: Vec3 = camera.getPosition()
         val it: Vector3f = camera.getLookVector()
         val look: Vec3 = Vec3(it.x(), it.y(), it.z())
         val length: Double = look.length()
         var var8: Double = origin.x
         if (!java.lang.Double.isInfinite(origin.x) && !java.lang.Double.isNaN(var8)) {
            var8 = origin.y
            if (!java.lang.Double.isInfinite(origin.y) && !java.lang.Double.isNaN(var8)) {
               var8 = origin.z
               if (!java.lang.Double.isInfinite(origin.z)
                  && !java.lang.Double.isNaN(var8)
                  && !java.lang.Double.isInfinite(length)
                  && !java.lang.Double.isNaN(length)
                  && !(length < 1.0E-6)) {
                  return TuplesKt.to(origin, look.scale(1.0 / length))
               }
            }
         }

         return null
      }
   }

   @JvmStatic
   public fun podMagnification(vehicle: VehicleEntity): Double? {
      return if (AircraftTvClient.activeFor(vehicle))
         AircraftTvClient.magnification()
         else
         (if (isPodActive(vehicle)) podZoom else sightMagnification(vehicle))
   }

   @JvmStatic
   public fun sensorView(vehicle: VehicleEntity?): Boolean {
      return isPodActive(vehicle) || AircraftTvClient.activeFor(vehicle) || isSightActive(vehicle)
   }

   @JvmStatic
   public fun cameraPosition(vehicle: VehicleEntity, partial: Float): Vec3? {
      val var3: Screen = Minecraft.getInstance().screen
      val var2: AircraftLoadoutScreen = var3 as? AircraftLoadoutScreen
      if ((var3 as? AircraftLoadoutScreen) != null) {
         val var9: Vec3 = var2.cameraPosition(vehicle, partial)
         if (var9 != null) {
            return var9
         }
      }

      val var7: Vec3 = AircraftTvClient.cameraPosition(vehicle, partial)
      if (var7 != null) {
         return var7
      } else {
         if (!java.lang.Float.isInfinite(partial) && !java.lang.Float.isNaN(partial) && isSightActive(vehicle)) {
            val var8: Vec3 = vehicle.sightEyePosition(partial)
            if (var8 != null) {
               return var8
            }
         }

         return if (isPodActive(vehicle) && !java.lang.Float.isInfinite(partial) && !java.lang.Float.isNaN(partial))
            INSTANCE.podOrigin(vehicle, partial)
            else
            null
      }
   }

   public fun podOrigin(vehicle: VehicleEntity, partial: Float): Vec3? {
      if (java.lang.Float.isInfinite(partial) || java.lang.Float.isNaN(partial)) {
         return null
      } else {
         val var10000: AircraftArmamentSnapshot = getVehicleSnapshot(vehicle)
         if (var10000 == null) {
            return null
         } else {
            val var14: AircraftPodView = var10000.getDefinition().getPod()
            if (var14 == null) {
               return null
            } else {
               val point: Vec3 = this.podPoint(vehicle, var10000, var14, partial)
               val position: Vector4d = vehicle.transformPosition(vehicle.getVehicleTransform(partial), point.x, point.y, point.z)
               val var7: Vec3 = Vec3(position.x, position.y, position.z)
               var var10: Double = var7.x
               if (!java.lang.Double.isInfinite(var7.x) && !java.lang.Double.isNaN(var10)) {
                  var10 = var7.y
                  if (!java.lang.Double.isInfinite(var7.y) && !java.lang.Double.isNaN(var10)) {
                     var10 = var7.z
                     if (!java.lang.Double.isInfinite(var7.z) && !java.lang.Double.isNaN(var10)) {
                        return if (true) var7 else null
                     }
                  }
               }

               return if (false) var7 else null
            }
         }
      }
   }

   private fun podPoint(vehicle: VehicleEntity, snapshot: AircraftArmamentSnapshot, pod: AircraftPodView, partial: Float): Vec3 {
      var var10000: java.lang.String = pod.getMount()
      if (var10000 != null) {
         val swept: java.lang.String = var10000
         val var13: java.util.Iterator = snapshot.getDefinition().getMounts().iterator()

         while (true) {
            if (!var13.hasNext()) {
               var10000 = null
               break
            }

            val `element$iv`: Any = var13.next()
            if ((`element$iv` as AircraftMountView).getId() == swept) {
               var10000 = (java.lang.String)`element$iv`
               break
            }
         }

         val var21: AircraftMountView = var10000 as AircraftMountView
         if (var10000 as AircraftMountView != null) {
            if (!var21.getSweepFrames().isEmpty()) {
               var index: Int = var21.getPositions().size()
               val sweep: Int = pod.getMountPosition()
               if (0 <= sweep && sweep < index) {
                  index = pod.getMountPosition()
                  val var18: Double = AircraftMountPresentation.sweepFraction(vehicle, partial)
                  val var22: Vec3 = pod.getPosition()
                     .add(
                        (if (!java.lang.Double.isInfinite(var18) && !java.lang.Double.isNaN(var18))
                              var21.positionAtFraction(index, var18)
                              else
                              var21.position(index, AircraftMountPresentation.speed(vehicle, partial)))
                           .subtract(var21.getPositions().get(index))
                     )
                  return var22
               }
            }

            return pod.getPosition()
         }
      }

      return pod.getPosition()
   }

   @JvmStatic
   public fun cameraRotation(vehicle: VehicleEntity, partial: Float): Vec2? {
      val var3: Screen = Minecraft.getInstance().screen
      val direction: AircraftLoadoutScreen = var3 as? AircraftLoadoutScreen
      if ((var3 as? AircraftLoadoutScreen) != null) {
         val var10: Vec2 = direction.cameraRotation(vehicle, partial)
         if (var10 != null) {
            return var10
         }
      }

      val var7: Vec2 = AircraftTvClient.cameraRotation(vehicle)
      if (var7 != null) {
         return var7
      } else {
         run label45@{
            if (!java.lang.Float.isInfinite(partial) && !java.lang.Float.isNaN(partial) && isSightActive(vehicle)) {
               val var8: LocalPlayer = Minecraft.getInstance().player
               if (var8 != null) {
                  return Vec2(var8.getViewYRot(partial), var8.getViewXRot(partial))
               }
            }

            val var10000: Vec3 = INSTANCE.podDirection(vehicle, partial)
            return if (var10000 == null)
               null
               else
               Vec2(
                  Math.toDegrees.toFloat()(Math.atan2(-var10000.x, var10000.z)),
                  Math.toDegrees.toFloat()(Math.atan2(-var10000.y, Math.hypot(var10000.x, var10000.z)))
               )
         }
      }
   }

   private fun podDirection(vehicle: VehicleEntity, partial: Float): Vec3? {
      if (isPodActive(vehicle) && !java.lang.Float.isInfinite(partial) && !java.lang.Float.isNaN(partial)) {
         val var10000: AircraftArmamentSnapshot = getVehicleSnapshot(vehicle)
         if (var10000 != null) {
            val var4: AircraftDefinitionView = var10000.getDefinition()
            if (var4 != null) {
               val var5: AircraftPodView = var4.getPod()
               if (var5 != null) {
                  val var6: AircraftPodStabilizer = aim
                  val var10002: Matrix4d = vehicle.getVehicleTransform(partial)
                  val var10003: Vec3 = cameraPosition(vehicle, partial)
                  if (var10003 == null) {
                     return null
                  }

                  return var6.direction(var5, var10002, var10003)
               }
            }
         }

         return null
      } else {
         return null
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public fun cameraRoll(event: ComputeCameraAngles) {
      if (isPodActive(podVehicle) || AircraftTvClient.active() || isSightActive(this.pilot()) || Minecraft.getInstance().screen is AircraftLoadoutScreen) {
         event.setRoll(0.0F)
      }
   }

   public fun renderHud(graphics: GuiGraphics, partial: Float, width: Int, height: Int) {
      val mc: Minecraft = Minecraft.getInstance()
      if (!mc.options.hideGui && mc.screen == null && !java.lang.Float.isInfinite(partial) && !java.lang.Float.isNaN(partial)) {
         val var10000: VehicleEntity = this.pilot()
         if (var10000 != null) {
            AircraftRearmClient.renderHud(graphics, var10000, width, height)
            val var35: AircraftArmamentSnapshot = getVehicleSnapshot(var10000)
            if (var35 != null) {
               val var36: AircraftDesignationHud = AircraftDesignationHud.INSTANCE
               val helmet: java.lang.Iterable = var35.getDesignationMarks()
               val seek: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(helmet, 10))

               for (Object item$iv$iv : helmet) {
                  seek.add((it as AircraftDesignationMark).display(mc.level as Level, partial))
               }

               var36.render(graphics, seek as MutableList<Vec3>, width, height)
               if (AircraftTvClient.activeFor(var10000)) {
                  AircraftTvClient.INSTANCE.renderHud(graphics, width, height)
               } else {
                  if (isPodActive(var10000)) {
                     val `$this$mapTo$iv$iv`: Locale = Locale.ROOT
                     val var29: Array<Any> = new Object[]{podZoom}
                     val var37: java.lang.String = java.lang.String.format(`$this$mapTo$iv$iv`, "%.1fx", Arrays.copyOf(var29, var29.length))
                     graphics.drawCenteredString(
                        mc.font,
                        "TARGETING POD  $var37  |  [${AircraftArmamentKeys.DESIGNATE.getTranslatedKeyMessage().getString()}] Designate, hold: add point",
                        width / 2,
                        24,
                        -14995
                     )
                     graphics.drawCenteredString(
                        mc.font, "STAB  [${AircraftArmamentKeys.STABILIZE.getTranslatedKeyMessage().getString()}] Re-measure", width / 2, 36, -14995
                     )
                     graphics.fill(width / 2 - 5, height / 2, width / 2 + 6, height / 2 + 1, -14995)
                     graphics.fill(width / 2, height / 2 - 5, width / 2 + 1, height / 2 + 6, -14995)
                  }

                  if (isSightActive(var10000)) {
                     val var25: Locale = Locale.ROOT
                     val var30: Array<Any> = new Object[1]
                     val var10002: java.lang.Double = sightMagnification(var10000)
                     var30[0] = var10002 ?: 1.0
                     val var38: java.lang.String = java.lang.String.format(var25, "%.1fx", Arrays.copyOf(var30, var30.length))
                     graphics.drawCenteredString(
                        mc.font,
                        "TARGETING SIGHT  $var38  |  [${AircraftArmamentKeys.DESIGNATE.getTranslatedKeyMessage().getString()}] Designate, hold: add point  |  [${AircraftArmamentKeys.POD
                           .getTranslatedKeyMessage()
                           .getString()}] Leave",
                        width / 2,
                        24,
                        -14995
                     )
                  }

                  val var24: AircraftSeekerHud.Search = AircraftHelmetSightClient.INSTANCE.render(graphics, var10000, var35.getSeek(), partial, width, height)
                  val var39: AircraftSeekView = var35.getSeek()
                  if (var39 != null) {
                     val var40: Entity
                     if (lockTargetEntity == null) {
                        var40 = null
                     } else {
                        val var32: Entity = lockTargetEntity
                        var40 = if (!lockTargetEntity.isRemoved() && var32.getUUID() == var39.getTarget()) var32 else null
                     }

                     run label58@{
                        if (var40 != null) {
                           val var41: Vec3 = var40.getPosition(partial)
                           if (var41 != null) {
                              var42 = var41.add(0.0, var40.getBbHeight().toDouble() * 0.5, 0.0)
                              if (var42 != null) {
                                 return@label58
                              }
                           }
                        }

                        var42 = var39.getPosition()
                     }

                     AircraftSeekerHud.INSTANCE.render(graphics, var10000, var39, var42, partial, width, height, var24)
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun unload(event: Unload) {
      if (event.getLevel() === level) {
         this.reset()
      }
   }

   @SubscribeEvent
   public fun logout(event: LoggingOut) {
      this.reset()
      AircraftArmamentNetwork.resetClient()
   }

   private fun reset() {
      FriendlyVehicleMarker.INSTANCE.clear()
      AircraftLoadoutHologramState.clear()
      AircraftSeekerHud.INSTANCE.reset()
      AircraftRearmClient.clear()
      this.leavePod()
      AircraftTvClient.INSTANCE.end()
      cache.clear()
      level = null
      selectedOwner = null
      selectedPair = null
      exitPending = null
      lastRejectLogNanos.clear()
   }

   @JvmStatic
   fun `receive$lambda$9`(`$copied`: JsonObject) {
      receive(`$copied`)
   }

   @JvmStatic
   fun `manualCommand$held`(key: VehicleKeyMapping): Int {
      return if (key.isDown() && key.isConflictContextAndModifierActive()) 1 else 0
   }
}
