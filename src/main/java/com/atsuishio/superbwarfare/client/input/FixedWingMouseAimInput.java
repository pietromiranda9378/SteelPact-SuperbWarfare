package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterJoystickEnvelope;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtAim;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtFaults;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuites;
import com.atsuishio.superbwarfare.client.FixedWingPilotIntentClient;
import com.atsuishio.superbwarfare.client.MouseMovementHandler;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.camera.FixedWingDynamicCamera;
import com.atsuishio.superbwarfare.client.camera.PilotNoseCamera;
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.event.ClientMouseHandler;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentClientStream;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.InputEvent.MouseButton.Pre;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.client.event.ScreenEvent.Opening;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3d;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class FixedWingMouseAimInput {
   @NotNull
   public static final FixedWingMouseAimInput INSTANCE = new FixedWingMouseAimInput();
   @NotNull
   private static final FixedWingHeldControls<FixedWingMouseAimInput.Press> held = new FixedWingHeldControls<>();
   @NotNull
   private static final FixedWingMouseAimState sampling = new FixedWingMouseAimState();
   @Nullable
   private static Player owner;
   @Nullable
   private static VehicleEntity vehicle;
   private static long epoch;
   @Nullable
   private static CameraType cameraType;
   private static long frame;
   private static long frameNanos;
   private static long sampledFrame = Long.MIN_VALUE;
   @Nullable
   private static FixedWingPilotIntent presentedSuiteAim;

   private FixedWingMouseAimInput() {
   }

   private final VehicleKeyMapping[] mappings() {
      return new VehicleKeyMapping[]{
         ModKeyMappings.FIXED_WING_PITCH_DOWN, ModKeyMappings.FIXED_WING_PITCH_UP, ModKeyMappings.FIXED_WING_ROLL_LEFT, ModKeyMappings.FIXED_WING_ROLL_RIGHT
      };
   }

   private final boolean eligible(Player player, VehicleEntity candidate) {
      return player != null
         && candidate != null
         && player == Minecraft.getInstance().player
         && ((LocalPlayer)player).isAlive()
         && !((LocalPlayer)player).isSpectator()
         && !candidate.isRemoved()
         && !candidate.isWreck()
         && ((LocalPlayer)player).getVehicle() == candidate
         && candidate.level() == ((LocalPlayer)player).level()
         && candidate.usesPilotIntentSteering()
         && candidate.getNthEntity(0) == player
         && candidate.getSeatIndex((Entity)player) == 0;
   }

   private final boolean paused(Player player) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.screen == null && minecraft.isWindowActive() && minecraft.mouseHandler.isMouseGrabbed()) {
         Entity var3 = player.getVehicle();
         if (!VehicleFreeCameraController.hasPresentation(player, var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null)
            && !ClientMouseHandler.isLinkedDroneView(player)) {
            return false;
         }
      }

      return true;
   }

   private final FixedWingPilotIntent boundSuite(FixedWingPilotIntent aim) {
      HelicopterWtAim.Direction var10000 = HelicopterWtAim.clamp(aim.getDirectionX(), aim.getDirectionY(), aim.getDirectionZ());
      if (var10000 == null) {
         return aim;
      } else {
         HelicopterWtAim.Direction direction = var10000;
         return (aim).copy(direction.getX(), direction.getY(), direction.getZ(), aim.getManualMask(), aim.getScreenRollInput(), aim.getFirstPerson(), aim.getInversionRequested());
      }
   }

   private final FixedWingPilotIntent checkedSuite(VehicleEntity candidate, String stage, FixedWingPilotIntent aim, double x, double y, double z) {
      HelicopterWtAim.Direction var10000;
      if (aim != null) {
         int $i$a$_let_FixedWingMouseAimInput$checkedSuite$direction$1 = 0;
         var10000 = HelicopterWtAim.clamp(aim.getDirectionX(), aim.getDirectionY(), aim.getDirectionZ());
      } else {
         var10000 = null;
      }

      HelicopterWtAim.Direction direction = var10000;
      if (aim != null && direction != null) {
         return (aim).copy(direction.getX(), direction.getY(), direction.getZ(), aim.getManualMask(), aim.getScreenRollInput(), aim.getFirstPerson(), aim.getInversionRequested());
      } else {
         HelicopterWtFaults.report(
            candidate,
            "aim:" + stage,
            "the mouse aim " + stage + " is not a direction (" + x + ", " + y + ", " + z + ")",
            "The aim is not moved or sent this frame; the helicopter holds the aim it had"
         );
         return null;
      }
   }

   private final boolean suite(VehicleEntity candidate) {
      return HelicopterWtSuites.active(candidate);
   }

   private final FixedWingPilotIntent boundHelicopter(VehicleEntity candidate, FixedWingPilotIntent aim, float partial) {
      if (candidate.getVehicleType() != VehicleType.HELICOPTER) {
         return aim;
      } else if (this.suite(candidate)) {
         return this.boundSuite(aim);
      } else {
         HelicopterJoystickEnvelope.Direction var10000 = HelicopterJoystickEnvelope.constrain(
            aim.getDirectionX(),
            aim.getDirectionY(),
            aim.getDirectionZ(),
            candidate.getResolvedChassisYaw(partial),
            candidate.getPitch(partial),
            candidate.getRoll(partial)
         );
         if (var10000 == null) {
            return aim;
         } else {
            HelicopterJoystickEnvelope.Direction direction = var10000;
            return (aim).copy(direction.getX(), direction.getY(), direction.getZ(), aim.getManualMask(), aim.getScreenRollInput(), aim.getFirstPerson(), aim.getInversionRequested());
         }
      }
   }

   public final void clear(@Nullable Player player) {
      held.clear();
      FixedWingDynamicCamera.INSTANCE.reset();
      sampling.reset();
      presentedSuiteAim = null;
      owner = null;
      vehicle = null;
      epoch = 0L;
      cameraType = null;
      if (player != null) {
         FixedWingPilotIntentClient.releaseManual(player);
      }
   }

   // $VF: synthetic method
   public static void clear$default(FixedWingMouseAimInput var0, Player var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = null;
      }

      var0.clear(var1);
   }

   private final boolean bind(Player player, VehicleEntity candidate, long controlEpoch) {
      CameraType type = Minecraft.getInstance().options.getCameraType();
      boolean guidanceReset = false;
      if (owner != player || vehicle != candidate || epoch != controlEpoch) {
         held.clear();
         sampling.reset();
         presentedSuiteAim = null;
         FixedWingDynamicCamera.INSTANCE.reset();
         owner = player;
         vehicle = candidate;
         epoch = controlEpoch;
         guidanceReset = true;
      }

      if (cameraType != type) {
         sampling.reset();
         FixedWingDynamicCamera.INSTANCE.reset();
         cameraType = type;
         guidanceReset = true;
      }

      if (guidanceReset) {
         FixedWingPilotIntentClient.clearScreenGuidance(player);
      }

      return guidanceReset;
   }

   public final void tick(@NotNull Player player, @NotNull VehicleEntity candidate) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(candidate, "candidate");
      if (this.eligible(player, candidate) && !this.paused(player)) {
         FixedWingPilotIntentClientStream.View var10000 = FixedWingPilotIntentClient.activeView(player);
         if (var10000 == null) {
            FixedWingMouseAimInput $this$tick_u24lambda_u241 = this;
            int $i$a$_run_FixedWingMouseAimInput$tick$view$1 = 0;
            $this$tick_u24lambda_u241.clear(player);
         } else {
            FixedWingPilotIntentClientStream.View view = var10000;
            boolean guidanceReset = this.bind(player, candidate, view.getControlEpoch());
            VehicleKeyMapping[] mask = this.mappings();
            int keepGuidance = 0;

            for (int bounded = mask.length; keepGuidance < bounded; keepGuidance++) {
               VehicleKeyMapping mapping = mask[keepGuidance];
               FixedWingHeldControls var27 = held;
               Key var10004 = mapping.getKey();
               Intrinsics.checkNotNullExpressionValue(var10004, "getKey(...)");
               KeyModifier var10005 = mapping.getKeyModifier();
               Intrinsics.checkNotNullExpressionValue(var10005, "getKeyModifier(...)");
               var27.retain(keepGuidance, new FixedWingMouseAimInput.Press(var10004, var10005));
            }

            int maskx = held.mask();
            boolean keepGuidancex = !guidanceReset && maskx == 0 && !AircraftArmamentClient.sensorView(candidate);
            if (!keepGuidancex) {
               sampling.clearInversionRequest();
            }

            FixedWingPilotIntent var29;
            if (candidate.getVehicleType() == VehicleType.HELICOPTER) {
               FixedWingPilotIntent var28 = FixedWingPilotIntent.Companion.normalized(view.getDirectionX(), view.getDirectionY(), view.getDirectionZ(), maskx, null, false, false);
               if (var28 == null) {
                  return;
               }

               FixedWingPilotIntent initial = var28;
               var29 = this.boundHelicopter(candidate, initial, 1.0F);
            } else {
               var29 = null;
            }

            FixedWingPilotIntent bounded = var29;
            double var10001 = bounded != null ? bounded.getDirectionX() : view.getDirectionX();
            double var10002 = bounded != null ? bounded.getDirectionY() : view.getDirectionY();
            double var10003 = bounded != null ? bounded.getDirectionZ() : view.getDirectionZ();
            Float var26 = view.getScreenRollInput();
            boolean var19 = false;
            double var16 = var10003;
            double var14 = var10002;
            double var12 = var10001;
            int $i$a$_takeIf_FixedWingMouseAimInput$tick$1 = 0;
            FixedWingPilotIntentClient.offer(
               player, var12, var14, var16, maskx, var19, keepGuidancex ? var26 : null, keepGuidancex && view.getInversionRequested()
            );
         }
      } else {
         this.clear(player);
      }
   }

   @SubscribeEvent
   public static void __sub_frame_1(@NotNull RenderTickEvent event) {
      INSTANCE.frame(event);
   }

   public final void frame(@NotNull RenderTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.START) {
         int player = (int)(frame++);
         frameNanos = System.nanoTime();
         LocalPlayer playerx = Minecraft.getInstance().player;
         if (playerx != null) {
            Player var10001 = (Player)playerx;
            Entity var3 = playerx.getVehicle();
            if (this.eligible(var10001, var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null) && !this.paused((Player)playerx)) {
               return;
            }
         }

         this.clear((Player)playerx);
      }
   }

   @SubscribeEvent
   public static void __sub_rendered_2(@NotNull RenderLevelStageEvent event) {
      INSTANCE.rendered(event);
   }

   public final void rendered(@NotNull RenderLevelStageEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (Intrinsics.areEqual(event.getStage(), Stage.AFTER_LEVEL)) {
         if (sampledFrame != frame) {
            sampledFrame = frame;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null) {
               LocalPlayer player = minecraft.player;
               Entity matrix = player.getVehicle();
               VehicleEntity var10000 = matrix instanceof VehicleEntity ? (VehicleEntity)matrix : null;
               if ((matrix instanceof VehicleEntity ? (VehicleEntity)matrix : null) != null) {
                  VehicleEntity candidate = var10000;
                  if (this.eligible((Player)player, candidate) && !this.paused((Player)player) && event.getCamera().getEntity() == player) {
                     FixedWingPilotIntentClientStream.View var41 = FixedWingPilotIntentClient.activeView((Player)player);
                     if (var41 != null) {
                        FixedWingPilotIntentClientStream.View view = var41;
                        this.bind((Player)player, candidate, view.getControlEpoch());
                        if (this.suite(candidate)) {
                           this.renderedSuite((Player)player, candidate, view, event.getPartialTick());
                        } else if (AircraftArmamentClient.sensorView(candidate)) {
                           sampling.reset();
                           FixedWingDynamicCamera.INSTANCE.reset();
                           FixedWingPilotIntentClient.clearScreenGuidance((Player)player);
                        } else {
                           Matrix4f matrixx = ClientEventHandler.modelViewMatrix;
                           Matrix4f projection = ClientEventHandler.projectionMatrix;
                           if (matrixx != null && projection != null) {
                              FixedWingMouseAimMath.Basis basis = FixedWingMouseAimMath.INSTANCE.cameraBasis((Matrix4fc)matrixx);
                              if (!FixedWingMouseAimMath.INSTANCE.validBasis(basis)) {
                                 sampling.reset();
                                 FixedWingPilotIntentClient.clearScreenGuidance((Player)player);
                              } else {
                                 int mask = held.mask();
                                 FixedWingPilotIntent var42 = FixedWingPilotIntent.Companion.normalized(view.getDirectionX(), view.getDirectionY(), view.getDirectionZ(), mask, null, false, false);
                                 if (var42 == null) {
                                    FixedWingMouseAimInput $this$rendered_u24lambda_u243 = this;
                                    int $i$a$_run_FixedWingMouseAimInput$rendered$source$1 = 0;
                                    sampling.clearInversionRequest();
                                    FixedWingPilotIntentClient.clearScreenGuidance((Player)player);
                                 } else {
                                    FixedWingPilotIntent source = var42;
                                    Function1 constrain = _a0 -> FixedWingMouseAimInput.rendered$lambda$4(player, candidate, event, ((FixedWingPilotIntent)_a0));
                                    FixedWingPilotIntent initial = (FixedWingPilotIntent)constrain.invoke(source);
                                    if (candidate.getVehicleType() == VehicleType.HELICOPTER) {
                                       sampling.constrainTargets(constrain);
                                    }

                                    Vec2 cursor = MouseMovementHandler.INSTANCE.getMousePos();
                                    Vec3 nose = Vec3.directionFromRotation(
                                       candidate.getPitch(event.getPartialTick()), candidate.getResolvedChassisYaw(event.getPartialTick())
                                    );
                                    double sensitivity = candidate.getMouseSensitivity() * FixedWingJoystickSensitivity.get();
                                    FixedWingPilotIntent sampled = candidate.getVehicleType() == VehicleType.HELICOPTER
                                       ? sampling.sampleHelicopter(
                                          frame,
                                          frameNanos,
                                          initial,
                                          basis,
                                          FixedWingMouseAimMath.INSTANCE
                                             .aircraftBasis(
                                                candidate.getResolvedChassisYaw(event.getPartialTick()),
                                                candidate.getPitch(event.getPartialTick()),
                                                candidate.getRoll(event.getPartialTick())
                                             ),
                                          cursor.x,
                                          cursor.y,
                                          sensitivity,
                                          FixedWingPitchControl.isInverted(),
                                          view.getCenteringPending(),
                                          constrain
                                       )
                                       : sampling.sample(
                                          frame,
                                          frameNanos,
                                          initial,
                                          basis,
                                          cursor.x,
                                          cursor.y,
                                          sensitivity,
                                          FixedWingPitchControl.isInverted(),
                                          view.getCenteringPending(),
                                          constrain
                                       );
                                    if (sampled != null) {
                                       FixedWingPilotIntent var43 = (FixedWingPilotIntent)constrain.invoke(sampled);
                                       if (var43 != null) {
                                          FixedWingPilotIntent next = var43;
                                          if (candidate.getVehicleType() == VehicleType.HELICOPTER) {
                                             sampling.constrainTargets(constrain);
                                          }

                                          Float screenRoll = view.getCenteringPending()
                                             ? null
                                             : FixedWingMouseAimMath.INSTANCE
                                                .screenRollError(next, nose.x, nose.y, nose.z, (Matrix4fc)matrixx, (Matrix4fc)projection);
                                          boolean validGuidance = screenRoll != null;
                                          boolean var44;
                                          if (validGuidance) {
                                             var44 = sampling.inversionRequested((Matrix4fc)matrixx, (Matrix4fc)projection, nose.x, nose.y, nose.z);
                                          } else {
                                             sampling.clearInversionRequest();
                                             var44 = false;
                                          }

                                          boolean inversionRequested = var44;
                                          Player var45 = (Player)player;
                                          double var10001 = next.getDirectionX();
                                          double var10002 = next.getDirectionY();
                                          double var10003 = next.getDirectionZ();
                                          boolean var33 = false;
                                          double var30 = var10003;
                                          double var28 = var10002;
                                          double var26 = var10001;
                                          Player var25 = var45;
                                          int $i$a$_takeIf_FixedWingMouseAimInput$rendered$1 = 0;
                                          FixedWingPilotIntentClient.offer(
                                             var25, var26, var28, var30, mask, var33, validGuidance ? screenRoll : null, inversionRequested
                                          );
                                          if (validGuidance && sampling.consumedMouseGesture(frame)) {
                                             FixedWingDynamicCamera.rearmFromMouseGesture(candidate, frame, frameNanos);
                                          }

                                          FixedWingDynamicCamera var46 = FixedWingDynamicCamera.INSTANCE;
                                          long var47 = frame;
                                          long var48 = frameNanos;
                                          float var31 = event.getPartialTick();
                                          long var29 = var48;
                                          long var27 = var47;
                                          FixedWingDynamicCamera var40 = var46;
                                          $i$a$_takeIf_FixedWingMouseAimInput$rendered$1 = 0;
                                          boolean var32 = view.getCenteringPending();
                                          var40.observe(candidate, var27, var29, var31, !var32 ? next : null, mask != 0);
                                          return;
                                       }
                                    }

                                    FixedWingMouseAimInput $this$rendered_u24lambda_u245 = this;
                                    int $i$a$_run_FixedWingMouseAimInput$rendered$next$1 = 0;
                                    FixedWingPilotIntentClient.clearScreenGuidance((Player)player);
                                 }
                              }
                           } else {
                              sampling.clearInversionRequest();
                              FixedWingPilotIntentClient.clearScreenGuidance((Player)player);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private final void renderedSuite(Player player, VehicleEntity candidate, FixedWingPilotIntentClientStream.View view, float partial) {
      if (AircraftArmamentClient.sensorView(candidate)) {
         sampling.reset();
      } else {
         int mask = held.mask();
         FixedWingPilotIntent var10000 = this.checkedSuite(
            candidate,
            "before this frame",
            FixedWingPilotIntent.Companion.normalized(view.getDirectionX(), view.getDirectionY(), view.getDirectionZ(), mask, null, false, false),
            view.getDirectionX(),
            view.getDirectionY(),
            view.getDirectionZ()
         );
         if (var10000 != null) {
            FixedWingPilotIntent source = var10000;
            FixedWingMouseAimMath.Basis basis = new FixedWingMouseAimMath.Basis(
               HelicopterWtAim.rightOf(
                  presentedSuiteAim != null ? presentedSuiteAim.getDirectionX() : source.getDirectionX(),
                  presentedSuiteAim != null ? presentedSuiteAim.getDirectionZ() : source.getDirectionZ()
               ),
               new Vector3d(0.0, 1.0, 0.0)
            );
            Vec2 cursor = MouseMovementHandler.INSTANCE.getMousePos();
            double sensitivity = 0.6 * FixedWingJoystickSensitivity.get();
            Function1 bound = _a0 -> FixedWingMouseAimInput.renderedSuite$lambda$8(player, candidate, partial, ((FixedWingPilotIntent)_a0));
            var10000 = sampling.sample(
               frame, frameNanos, source, basis, cursor.x, cursor.y * 1.5, sensitivity, FixedWingPitchControl.isInverted(), view.getCenteringPending(), bound
            );
            if (var10000 != null) {
               FixedWingPilotIntent sampled = var10000;
               var10000 = this.checkedSuite(
                  candidate,
                  "after this frame's mouse travel",
                  (FixedWingPilotIntent)bound.invoke(sampled),
                  sampled.getDirectionX(),
                  sampled.getDirectionY(),
                  sampled.getDirectionZ()
               );
               if (var10000 != null) {
                  FixedWingPilotIntent next = var10000;
                  presentedSuiteAim = next;
                  FixedWingPilotIntentClient.offer$default(
                     player, next.getDirectionX(), next.getDirectionY(), next.getDirectionZ(), mask, false, null, false, 192, null
                  );
               }
            }
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final FixedWingPilotIntent suiteAim(@Nullable Player player, @Nullable VehicleEntity candidate) {
      return player != null && candidate != null && owner == player && vehicle == candidate ? presentedSuiteAim : null;
   }

   private final void input(Key key, int action) {
      if (action != 0) {
         if (action == 1) {
            LocalPlayer var10000 = Minecraft.getInstance().player;
            if (var10000 != null) {
               LocalPlayer player = var10000;
               Entity forward = player.getVehicle();
               VehicleEntity var15 = forward instanceof VehicleEntity ? (VehicleEntity)forward : null;
               if ((forward instanceof VehicleEntity ? (VehicleEntity)forward : null) != null) {
                  VehicleEntity candidate = var15;
                  if (ModKeyMappings.FREE_CAMERA.isActiveAndMatches(key)) {
                     this.clear((Player)player);
                  } else if (this.eligible((Player)player, candidate) && !this.paused((Player)player)) {
                     FixedWingPilotIntentClientStream.View var16 = FixedWingPilotIntentClient.activeView((Player)player);
                     if (var16 != null) {
                        FixedWingPilotIntentClientStream.View view = var16;
                        this.bind((Player)player, candidate, view.getControlEpoch());
                        if (ModKeyMappings.FLIGHT_RECENTER.isActiveAndMatches(key)) {
                           sampling.reset();
                           FixedWingDynamicCamera.onFreeCameraReleased(candidate);
                           Vec3 forwardx = Vec3.directionFromRotation(candidate.getXRot(), candidate.getResolvedChassisYaw(1.0F));
                           FixedWingPilotIntentClient.offer$default(
                              (Player)player, forwardx.x, forwardx.y, forwardx.z, held.mask(), true, null, false, 192, null
                           );
                        } else {
                           VehicleKeyMapping[] var13 = this.mappings();
                           int var7 = 0;

                           for (int var8 = var13.length; var7 < var8; var7++) {
                              VehicleKeyMapping mapping = var13[var7];
                              if (mapping.isActiveAndMatches(key)) {
                                 FixedWingHeldControls var17 = held;
                                 KeyModifier var10005 = mapping.getKeyModifier();
                                 Intrinsics.checkNotNullExpressionValue(var10005, "getKeyModifier(...)");
                                 var17.press(var7, new FixedWingMouseAimInput.Press(key, var10005));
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
            held.release(new FixedWingMouseAimInput.Press(key, modifier));
         }
      }
   }

   @SubscribeEvent
   public static void __sub_key_3(@NotNull net.minecraftforge.client.event.InputEvent.Key event) {
      INSTANCE.key(event);
   }

   public final void key(@NotNull net.minecraftforge.client.event.InputEvent.Key event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Key var10001 = InputConstants.getKey(event.getKey(), event.getScanCode());
      Intrinsics.checkNotNullExpressionValue(var10001, "getKey(...)");
      this.input(var10001, event.getAction());
   }

   @SubscribeEvent(priority = EventPriority.HIGH, receiveCanceled = true)
   public static void __sub_mouse_4(@NotNull Pre event) {
      INSTANCE.mouse(event);
   }

   public final void mouse(@NotNull Pre event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Key var10001 = Type.MOUSE.getOrCreate(event.getButton());
      Intrinsics.checkNotNullExpressionValue(var10001, "getOrCreate(...)");
      this.input(var10001, event.getAction());
   }

   @SubscribeEvent
   public static void __sub_screen_5(@NotNull Opening event) {
      INSTANCE.screen(event);
   }

   public final void screen(@NotNull Opening event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getNewScreen() != null) {
         this.clear((Player)Minecraft.getInstance().player);
      }
   }

   private static final FixedWingPilotIntent rendered$lambda$4(
      LocalPlayer $player, VehicleEntity $candidate, RenderLevelStageEvent $event, FixedWingPilotIntent it
   ) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($candidate, "$candidate");
      Intrinsics.checkNotNullParameter($event, "$event");
      Intrinsics.checkNotNullParameter(it, "it");
      return PilotNoseCamera.boundAim((Player)$player, $candidate, INSTANCE.boundHelicopter($candidate, it, $event.getPartialTick()), $event.getPartialTick());
   }

   private static final FixedWingPilotIntent renderedSuite$lambda$8(Player $player, VehicleEntity $candidate, float $partial, FixedWingPilotIntent it) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($candidate, "$candidate");
      Intrinsics.checkNotNullParameter(it, "it");
      return INSTANCE.boundSuite(PilotNoseCamera.boundAim($player, $candidate, INSTANCE.boundSuite(it), $partial));
   }

   // $VF: synthetic class
      public class EntriesMappings {
      // $VF: synthetic field
      public static final EnumEntries<KeyModifier> entries$0 = EnumEntriesKt.enumEntries((Enum[])KeyModifier.values());
   }

      private static final class Press {
      @NotNull
      private final Key key;
      @NotNull
      private final KeyModifier modifier;

      public Press(@NotNull Key key, @NotNull KeyModifier modifier) {
         super();
         Intrinsics.checkNotNullParameter(key, "key");
         Intrinsics.checkNotNullParameter(modifier, "modifier");
         this.key = key;
         this.modifier = modifier;
      }

      @NotNull
      public final Key getKey() {
         return this.key;
      }

      @NotNull
      public final KeyModifier getModifier() {
         return this.modifier;
      }

      @NotNull
      public final Key component1() {
         return this.key;
      }

      @NotNull
      public final KeyModifier component2() {
         return this.modifier;
      }

      @NotNull
      public final FixedWingMouseAimInput.Press copy(@NotNull Key key, @NotNull KeyModifier modifier) {
         Intrinsics.checkNotNullParameter(key, "key");
         Intrinsics.checkNotNullParameter(modifier, "modifier");
         return new FixedWingMouseAimInput.Press(key, modifier);
      }

      // $VF: synthetic method
      public static FixedWingMouseAimInput.Press copy$default(FixedWingMouseAimInput.Press var0, Key var1, KeyModifier var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.key;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.modifier;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Press(key=" + this.key + ", modifier=" + this.modifier + ")";
      }

      @Override
      public int hashCode() {
         int result = this.key.hashCode();
         return result * 31 + this.modifier.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingMouseAimInput.Press var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.key, var2.key) ? false : this.modifier == var2.modifier;
         }
      }
   }
}
