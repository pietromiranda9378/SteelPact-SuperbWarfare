package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterJoystickEnvelope
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtAim
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtFaults
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuites
import com.atsuishio.superbwarfare.client.FixedWingPilotIntentClient
import com.atsuishio.superbwarfare.client.MouseMovementHandler
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.camera.FixedWingDynamicCamera
import com.atsuishio.superbwarfare.client.camera.PilotNoseCamera
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.event.ClientMouseHandler
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentClientStream
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentClientStream.View
import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.InputConstants.Key
import com.mojang.blaze3d.platform.InputConstants.Type
import kotlin.jvm.functions.Function1
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.client.event.InputEvent.MouseButton.Pre
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage
import net.minecraftforge.client.event.ScreenEvent.Opening
import net.minecraftforge.client.settings.KeyModifier
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.RenderTickEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.joml.Vector3d

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object FixedWingMouseAimInput {
   private final val held: FixedWingHeldControls<com.atsuishio.superbwarfare.client.input.FixedWingMouseAimInput.Press> = FixedWingHeldControls()
   private final val sampling: FixedWingMouseAimState = FixedWingMouseAimState()
   private final var owner: Player?
   private final var vehicle: VehicleEntity?
   private final var epoch: Long
   private final var cameraType: CameraType?
   private final var frame: Long
   private final var frameNanos: Long
   private final var sampledFrame: Long = java.lang.Long.MIN_VALUE
   private final var presentedSuiteAim: FixedWingPilotIntent?

   private fun mappings(): Array<VehicleKeyMapping> {
      return new VehicleKeyMapping[]{
         ModKeyMappings.FIXED_WING_PITCH_DOWN, ModKeyMappings.FIXED_WING_PITCH_UP, ModKeyMappings.FIXED_WING_ROLL_LEFT, ModKeyMappings.FIXED_WING_ROLL_RIGHT
      }
   }

   private fun eligible(player: Player?, candidate: VehicleEntity?): Boolean {
      return player != null
         && candidate != null
         && player === Minecraft.getInstance().player
         && (player as LocalPlayer).isAlive()
         && !(player as LocalPlayer).isSpectator()
         && !candidate.isRemoved()
         && !candidate.isWreck()
         && (player as LocalPlayer).getVehicle() === candidate
         && candidate.level() === (player as LocalPlayer).level()
         && candidate.usesPilotIntentSteering()
         && candidate.getNthEntity(0) === player
         && candidate.getSeatIndex(player as Entity) == 0
   }

   private fun paused(player: Player): Boolean {
      val minecraft: Minecraft = Minecraft.getInstance()
      if (minecraft.screen == null && minecraft.isWindowActive() && minecraft.mouseHandler.isMouseGrabbed()) {
         val var3: Entity = player.getVehicle()
         if (!VehicleFreeCameraController.hasPresentation(player, var3 as? VehicleEntity) && !ClientMouseHandler.isLinkedDroneView(player)) {
            return false
         }
      }

      return true
   }

   private fun boundSuite(aim: FixedWingPilotIntent): FixedWingPilotIntent {
      val var10000: HelicopterWtAim.Direction = HelicopterWtAim.clamp(aim.getDirectionX(), aim.getDirectionY(), aim.getDirectionZ())
      return if (var10000 == null)
         aim
         else
         FixedWingPilotIntent.copy$default(aim, var10000.getX(), var10000.getY(), var10000.getZ(), 0, null, false, false, 120, null)
   }

   private fun checkedSuite(candidate: VehicleEntity, stage: String, aim: FixedWingPilotIntent?, x: Double, y: Double, z: Double): FixedWingPilotIntent? {
      val direction: HelicopterWtAim.Direction = if (aim != null)
         HelicopterWtAim.clamp(aim.getDirectionX(), aim.getDirectionY(), aim.getDirectionZ())
         else
         null
      if (aim != null && direction != null) {
         return FixedWingPilotIntent.copy$default(aim, direction.getX(), direction.getY(), direction.getZ(), 0, null, false, false, 120, null)
      } else {
         HelicopterWtFaults.report(
            candidate,
            "aim:$stage",
            "the mouse aim $stage is not a direction ($x, $y, $z)",
            "The aim is not moved or sent this frame; the helicopter holds the aim it had"
         )
         return null
      }
   }

   private fun suite(candidate: VehicleEntity): Boolean {
      return HelicopterWtSuites.active(candidate)
   }

   private fun boundHelicopter(candidate: VehicleEntity, aim: FixedWingPilotIntent, partial: Float): FixedWingPilotIntent {
      if (candidate.getVehicleType() != VehicleType.HELICOPTER) {
         return aim
      } else {
         label13:
         if (this.suite(candidate)) {
            return this.boundSuite(aim)
         } else {
            val var10000: HelicopterJoystickEnvelope.Direction = HelicopterJoystickEnvelope.constrain(
               aim.getDirectionX(),
               aim.getDirectionY(),
               aim.getDirectionZ(),
               candidate.getResolvedChassisYaw(partial),
               candidate.getPitch(partial),
               candidate.getRoll(partial)
            )
            return if (var10000 == null)
               aim
               else
               FixedWingPilotIntent.copy$default(aim, var10000.getX(), var10000.getY(), var10000.getZ(), 0, null, false, false, 120, null)
         }
      }
   }

   public fun clear(player: Player? = null) {
      held.clear()
      FixedWingDynamicCamera.INSTANCE.reset()
      sampling.reset()
      presentedSuiteAim = null
      owner = null
      vehicle = null
      epoch = 0L
      cameraType = null
      if (player != null) {
         FixedWingPilotIntentClient.releaseManual(player)
      }
   }

   private fun bind(player: Player, candidate: VehicleEntity, controlEpoch: Long): Boolean {
      val type: CameraType = Minecraft.getInstance().options.getCameraType()
      var guidanceReset: Boolean = false
      if (owner != player || vehicle != candidate || epoch != controlEpoch) {
         held.clear()
         sampling.reset()
         presentedSuiteAim = null
         FixedWingDynamicCamera.INSTANCE.reset()
         owner = player
         vehicle = candidate
         epoch = controlEpoch
         guidanceReset = true
      }

      if (cameraType != type) {
         sampling.reset()
         FixedWingDynamicCamera.INSTANCE.reset()
         cameraType = type
         guidanceReset = true
      }

      if (guidanceReset) {
         FixedWingPilotIntentClient.clearScreenGuidance(player)
      }

      return guidanceReset
   }

   public fun tick(player: Player, candidate: VehicleEntity) {
      if (this.eligible(player, candidate) && !this.paused(player)) {
         val var10000: FixedWingPilotIntentClientStream.View = FixedWingPilotIntentClient.activeView(player)
         if (var10000 == null) {
            this.clear(player)
         } else {
            val guidanceReset: Boolean = this.bind(player, candidate, var10000.getControlEpoch())
            val mask: Array<VehicleKeyMapping> = this.mappings()
            var keepGuidance: Int = 0

            for (int bounded = mask.length; keepGuidance < bounded; keepGuidance++) {
               val it: VehicleKeyMapping = mask[keepGuidance]
               val var27: FixedWingHeldControls = held
               val var10004: Key = it.getKey()
               val var10005: KeyModifier = it.getKeyModifier()
               var27.retain(keepGuidance, FixedWingMouseAimInput.Press(var10004, var10005))
            }

            val var21: Int = held.mask()
            val var22: Boolean = !guidanceReset && var21 == 0 && !AircraftArmamentClient.sensorView(candidate)
            if (!var22) {
               sampling.clearInversionRequest()
            }

            val var29: FixedWingPilotIntent
            if (candidate.getVehicleType() === VehicleType.HELICOPTER) {
               val var28: FixedWingPilotIntent = FixedWingPilotIntent.Companion.normalized$default(
                  FixedWingPilotIntent.Companion,
                  var10000.getDirectionX(),
                  var10000.getDirectionY(),
                  var10000.getDirectionZ(),
                  var21,
                  null,
                  false,
                  false,
                  112,
                  null
               )
               if (var28 == null) {
                  return
               }

               var29 = this.boundHelicopter(candidate, var28, 1.0F)
            } else {
               var29 = null
            }

            FixedWingPilotIntentClient.offer(
               player,
               if (var29 != null) var29.getDirectionX() else var10000.getDirectionX(),
               if (var29 != null) var29.getDirectionY() else var10000.getDirectionY(),
               if (var29 != null) var29.getDirectionZ() else var10000.getDirectionZ(),
               var21,
               false,
               if (var22) var10000.getScreenRollInput() else null,
               var22 && var10000.getInversionRequested()
            )
         }
      } else {
         this.clear(player)
      }
   }

   @SubscribeEvent
   public fun frame(event: RenderTickEvent) {
      if (event.phase === Phase.START) {
         val player: Int = frame++
         frameNanos = System.nanoTime()
         val var4: LocalPlayer = Minecraft.getInstance().player
         if (var4 != null) {
            val var10001: Player = var4 as Player
            val var3: Entity = var4.getVehicle()
            if (this.eligible(var10001, var3 as? VehicleEntity) && !this.paused(var4 as Player)) {
               return
            }
         }

         this.clear(var4 as Player)
      }
   }

   @SubscribeEvent
   public fun rendered(event: RenderLevelStageEvent) {
      if (event.getStage() == Stage.AFTER_LEVEL) {
         if (sampledFrame != frame) {
            sampledFrame = frame
            val minecraft: Minecraft = Minecraft.getInstance()
            if (minecraft.player != null) {
               val player: LocalPlayer = minecraft.player
               val matrix: Entity = minecraft.player.getVehicle()
               val var10000: VehicleEntity = matrix as? VehicleEntity
               if ((matrix as? VehicleEntity) != null) {
                  if (this.eligible(player as Player, var10000) && !this.paused(player as Player) && event.getCamera().getEntity() === player) {
                     val var41: FixedWingPilotIntentClientStream.View = FixedWingPilotIntentClient.activeView(player as Player)
                     if (var41 != null) {
                        this.bind(player as Player, var10000, var41.getControlEpoch())
                        if (this.suite(var10000)) {
                           this.renderedSuite(player as Player, var10000, var41, event.getPartialTick())
                        } else if (AircraftArmamentClient.sensorView(var10000)) {
                           sampling.reset()
                           FixedWingDynamicCamera.INSTANCE.reset()
                           FixedWingPilotIntentClient.clearScreenGuidance(player as Player)
                        } else {
                           val var35: Matrix4f = ClientEventHandler.modelViewMatrix
                           val projection: Matrix4f = ClientEventHandler.projectionMatrix
                           if (ClientEventHandler.modelViewMatrix != null && ClientEventHandler.projectionMatrix != null) {
                              val basis: FixedWingMouseAimMath.Basis = FixedWingMouseAimMath.INSTANCE
                                 .cameraBasis(ClientEventHandler.modelViewMatrix as Matrix4fc)
                              if (!FixedWingMouseAimMath.INSTANCE.validBasis(basis)) {
                                 sampling.reset()
                                 FixedWingPilotIntentClient.clearScreenGuidance(player as Player)
                              } else {
                                 val mask: Int = held.mask()
                                 val var42: FixedWingPilotIntent = FixedWingPilotIntent.Companion.normalized$default(
                                    FixedWingPilotIntent.Companion,
                                    var41.getDirectionX(),
                                    var41.getDirectionY(),
                                    var41.getDirectionZ(),
                                    mask,
                                    null,
                                    false,
                                    false,
                                    112,
                                    null
                                 )
                                 if (var42 == null) {
                                    val var36: FixedWingMouseAimInput = this
                                    sampling.clearInversionRequest()
                                    FixedWingPilotIntentClient.clearScreenGuidance(player as Player)
                                 } else {
                                    val constrain: Function1 = FixedWingMouseAimInput::rendered$lambda$4
                                    val initial: FixedWingPilotIntent = constrain.invoke(var42) as FixedWingPilotIntent
                                    if (var10000.getVehicleType() === VehicleType.HELICOPTER) {
                                       sampling.constrainTargets(constrain)
                                    }

                                    val cursor: Vec2 = MouseMovementHandler.INSTANCE.getMousePos()
                                    val nose: Vec3 = Vec3.directionFromRotation(
                                       var10000.getPitch(event.getPartialTick()), var10000.getResolvedChassisYaw(event.getPartialTick())
                                    )
                                    val sensitivity: Double = var10000.getMouseSensitivity() * FixedWingJoystickSensitivity.get()
                                    val sampled: FixedWingPilotIntent = if (var10000.getVehicleType() === VehicleType.HELICOPTER)
                                       sampling.sampleHelicopter(
                                          frame,
                                          frameNanos,
                                          initial,
                                          basis,
                                          FixedWingMouseAimMath.INSTANCE
                                             .aircraftBasis(
                                                var10000.getResolvedChassisYaw(event.getPartialTick()),
                                                var10000.getPitch(event.getPartialTick()),
                                                var10000.getRoll(event.getPartialTick())
                                             ),
                                          cursor.x.toDouble(),
                                          cursor.y.toDouble(),
                                          sensitivity,
                                          FixedWingPitchControl.isInverted(),
                                          var41.getCenteringPending(),
                                          constrain
                                       )
                                       else
                                       sampling.sample(
                                          frame,
                                          frameNanos,
                                          initial,
                                          basis,
                                          cursor.x.toDouble(),
                                          cursor.y.toDouble(),
                                          sensitivity,
                                          FixedWingPitchControl.isInverted(),
                                          var41.getCenteringPending(),
                                          constrain
                                       )
                                    if (sampled != null) {
                                       val var43: FixedWingPilotIntent = constrain.invoke(sampled) as FixedWingPilotIntent
                                       if (var43 != null) {
                                          if (var10000.getVehicleType() === VehicleType.HELICOPTER) {
                                             sampling.constrainTargets(constrain)
                                          }

                                          val screenRoll: java.lang.Float = if (var41.getCenteringPending())
                                             null
                                             else
                                             FixedWingMouseAimMath.INSTANCE
                                                .screenRollError(var43, nose.x, nose.y, nose.z, var35 as Matrix4fc, projection as Matrix4fc)
                                          val validGuidance: Boolean = screenRoll != null
                                          val var44: Boolean
                                          if (screenRoll != null) {
                                             var44 = sampling.inversionRequested(var35 as Matrix4fc, projection as Matrix4fc, nose.x, nose.y, nose.z)
                                          } else {
                                             sampling.clearInversionRequest()
                                             var44 = false
                                          }

                                          FixedWingPilotIntentClient.offer(
                                             player as Player,
                                             var43.getDirectionX(),
                                             var43.getDirectionY(),
                                             var43.getDirectionZ(),
                                             mask,
                                             false,
                                             if (validGuidance) screenRoll else null,
                                             var44
                                          )
                                          if (validGuidance && sampling.consumedMouseGesture(frame)) {
                                             FixedWingDynamicCamera.rearmFromMouseGesture(var10000, frame, frameNanos)
                                          }

                                          FixedWingDynamicCamera.INSTANCE
                                             .observe(
                                                var10000,
                                                frame,
                                                frameNanos,
                                                event.getPartialTick(),
                                                if (!var41.getCenteringPending()) var43 else null,
                                                mask != 0
                                             )
                                          return
                                       }
                                    }

                                    val inversionRequested: FixedWingMouseAimInput = this
                                    FixedWingPilotIntentClient.clearScreenGuidance(player as Player)
                                 }
                              }
                           } else {
                              sampling.clearInversionRequest()
                              FixedWingPilotIntentClient.clearScreenGuidance(player as Player)
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private fun renderedSuite(player: Player, candidate: VehicleEntity, view: View, partial: Float) {
      if (AircraftArmamentClient.sensorView(candidate)) {
         sampling.reset()
      } else {
         val mask: Int = held.mask()
         var var10000: FixedWingPilotIntent = this.checkedSuite(
            candidate,
            "before this frame",
            FixedWingPilotIntent.Companion.normalized$default(
               FixedWingPilotIntent.Companion, view.getDirectionX(), view.getDirectionY(), view.getDirectionZ(), mask, null, false, false, 112, null
            ),
            view.getDirectionX(),
            view.getDirectionY(),
            view.getDirectionZ()
         )
         if (var10000 != null) {
            val basis: FixedWingMouseAimMath.Basis = FixedWingMouseAimMath.Basis(
               HelicopterWtAim.rightOf(
                  if (presentedSuiteAim != null) presentedSuiteAim.getDirectionX() else var10000.getDirectionX(),
                  if (presentedSuiteAim != null) presentedSuiteAim.getDirectionZ() else var10000.getDirectionZ()
               ),
               Vector3d(0.0, 1.0, 0.0)
            )
            val cursor: Vec2 = MouseMovementHandler.INSTANCE.getMousePos()
            val sensitivity: Double = 0.6 * FixedWingJoystickSensitivity.get()
            val bound: Function1 = FixedWingMouseAimInput::renderedSuite$lambda$8
            var10000 = sampling.sample(
               frame,
               frameNanos,
               var10000,
               basis,
               cursor.x.toDouble(),
               cursor.y.toDouble() * 1.5,
               sensitivity,
               FixedWingPitchControl.isInverted(),
               view.getCenteringPending(),
               bound
            )
            if (var10000 != null) {
               var10000 = this.checkedSuite(
                  candidate,
                  "after this frame's mouse travel",
                  bound.invoke(var10000) as FixedWingPilotIntent,
                  var10000.getDirectionX(),
                  var10000.getDirectionY(),
                  var10000.getDirectionZ()
               )
               if (var10000 != null) {
                  presentedSuiteAim = var10000
                  FixedWingPilotIntentClient.offer$default(
                     player, var10000.getDirectionX(), var10000.getDirectionY(), var10000.getDirectionZ(), mask, false, null, false, 192, null
                  )
               }
            }
         }
      }
   }

   @JvmStatic
   public fun suiteAim(player: Player?, candidate: VehicleEntity?): FixedWingPilotIntent? {
      return if (player != null && candidate != null && owner === player && vehicle === candidate) presentedSuiteAim else null
   }

   private fun input(key: Key, action: Int) {
      if (action != 0) {
         if (action == 1) {
            val var10000: LocalPlayer = Minecraft.getInstance().player
            if (var10000 != null) {
               val forward: Entity = var10000.getVehicle()
               val var15: VehicleEntity = forward as? VehicleEntity
               if ((forward as? VehicleEntity) != null) {
                  if (ModKeyMappings.FREE_CAMERA.isActiveAndMatches(key)) {
                     this.clear(var10000 as Player)
                  } else if (this.eligible(var10000 as Player, var15) && !this.paused(var10000 as Player)) {
                     val var16: FixedWingPilotIntentClientStream.View = FixedWingPilotIntentClient.activeView(var10000 as Player)
                     if (var16 != null) {
                        this.bind(var10000 as Player, var15, var16.getControlEpoch())
                        if (ModKeyMappings.FLIGHT_RECENTER.isActiveAndMatches(key)) {
                           sampling.reset()
                           FixedWingDynamicCamera.onFreeCameraReleased(var15)
                           val var14: Vec3 = Vec3.directionFromRotation(var15.getXRot(), var15.getResolvedChassisYaw(1.0F))
                           FixedWingPilotIntentClient.offer$default(var10000 as Player, var14.x, var14.y, var14.z, held.mask(), true, null, false, 192, null)
                        } else {
                           val var13: Array<VehicleKeyMapping> = this.mappings()
                           var var7: Int = 0

                           for (int var8 = var13.length; var7 < var8; var7++) {
                              val mapping: VehicleKeyMapping = var13[var7]
                              if (var13[var7].isActiveAndMatches(key)) {
                                 val var17: FixedWingHeldControls = held
                                 val var10005: KeyModifier = mapping.getKeyModifier()
                                 var17.press(var7, FixedWingMouseAimInput.Press(key, var10005))
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         for (KeyModifier modifier : FixedWingMouseAimInput.EntriesMappings.entries$0) {
            held.release(FixedWingMouseAimInput.Press(key, candidate))
         }
      }
   }

   @SubscribeEvent
   public fun key(event: net.minecraftforge.client.event.InputEvent.Key) {
      val var10001: Key = InputConstants.getKey(event.getKey(), event.getScanCode())
      this.input(var10001, event.getAction())
   }

   @SubscribeEvent(priority = EventPriority.HIGH, receiveCanceled = true)
   public fun mouse(event: Pre) {
      val var10001: Key = Type.MOUSE.getOrCreate(event.getButton())
      this.input(var10001, event.getAction())
   }

   @SubscribeEvent
   public fun screen(event: Opening) {
      if (event.getNewScreen() != null) {
         this.clear(Minecraft.getInstance().player as Player)
      }
   }

   @JvmStatic
   fun `rendered$lambda$4`(`$player`: LocalPlayer, `$candidate`: VehicleEntity, `$event`: RenderLevelStageEvent, it: FixedWingPilotIntent): FixedWingPilotIntent {
      return PilotNoseCamera.boundAim(
         `$player` as Player, `$candidate`, INSTANCE.boundHelicopter(`$candidate`, it, `$event`.getPartialTick()), `$event`.getPartialTick()
      )
   }

   @JvmStatic
   fun `renderedSuite$lambda$8`(`$player`: Player, `$candidate`: VehicleEntity, `$partial`: Float, it: FixedWingPilotIntent): FixedWingPilotIntent {
      return INSTANCE.boundSuite(PilotNoseCamera.boundAim(`$player`, `$candidate`, INSTANCE.boundSuite(it), `$partial`))
   }

   private data class Press(key: Key, modifier: KeyModifier) {
      public final val key: Key
      public final val modifier: KeyModifier

      init {
         this.key = key
         this.modifier = modifier
      }

      public operator fun component1(): Key {
         return this.key
      }

      public operator fun component2(): KeyModifier {
         return this.modifier
      }

      public fun copy(key: Key = this.key, modifier: KeyModifier = this.modifier): com.atsuishio.superbwarfare.client.input.FixedWingMouseAimInput.Press {
         return FixedWingMouseAimInput.Press(key, modifier)
      }

      public override fun toString(): String {
         return "Press(key=${this.key}, modifier=${this.modifier})"
      }

      public override fun hashCode(): Int {
         return this.key.hashCode() * 31 + this.modifier.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FixedWingMouseAimInput.Press) {
            return false
         } else {
            val var2: FixedWingMouseAimInput.Press = other as FixedWingMouseAimInput.Press
            if (!(this.key == (other as FixedWingMouseAimInput.Press).key)) {
               return false
            } else {
               return this.modifier === var2.modifier
            }
         }
      }
   }
}
