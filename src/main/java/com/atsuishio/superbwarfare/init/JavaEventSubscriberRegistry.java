package com.atsuishio.superbwarfare.init;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLEnvironment;

public final class JavaEventSubscriberRegistry {
   private JavaEventSubscriberRegistry() {
   }

   public static void registerAll(IEventBus modBus) {
      boolean isClient = FMLEnvironment.dist == Dist.CLIENT;
      register("com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.aircraft.AircraftDefaultPresets", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.aircraft.AircraftMobileRadar", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.aircraft.AircraftProximityIndex", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.aircraft.AircraftSensorTelemetry", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.aircraft.MissileMotorTable", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.aircraft.MissileSeekerClasses", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.projectile.ClientBallisticArrival", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.projectile.ClientImpactRemoval", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.projectile.MunitionFlightSync", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.projectile.ProjectileObbTargets", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.projectile.ProjectileProfileTable$ClientLifecycle", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.projectile.RoundManager", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.vehicle.render.FarVehiclePublisher", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.vehicle.weapon.GroundSamLauncher", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleBeltSelection", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.capability.CapabilityHandler", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.ClientProjectileVisuals", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.ClientRenderHandler", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.FarEffectsClient", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.FarFlightPauseReport", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.FarProjectilePlayback", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.FarVehicleClient", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.FarVehicleReloadListener", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.FixedWingPilotIntentClient", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.MunitionFlightClient", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.RetainedProjectileModels", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentKeys", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.aircraft.AircraftBombHud", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.aircraft.AircraftHelmetSightClient", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.aircraft.AircraftLandingGearWarningClient", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutHud", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.aircraft.AircraftSeekerSounds", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.camera.FixedWingNoseCamera", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.camera.FixedWingSpeedBuffet", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.camera.HelicopterWtCamera", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.camera.VehiclePassengerCamera", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.debug.BlastRadiusDebug", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.flightdisplay.CanopyGlass", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplayReloadListener", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.flightdisplay.FlightDisplays", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.input.FixedWingLandingGearInput", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.input.FixedWingMouseAimInput", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.input.FixedWingWingSweepInput", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.input.VehicleDismountInput", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.input.VehicleSettings", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.memory.ClientRamWarning", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.overlay.GroundVehicleHullHud", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.overlay.IFFOverlay", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.overlay.IncomingMissileAlarm", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.overlay.Type63InfoOverlay", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.overlay.VehicleHudLayout", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.overlay.VehicleTeamOverlay", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.overlay.reticle.VehicleReticles", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.overlay.weapon.OldAircraftHud", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.particle.AfterburnerPlumes", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.particle.BlastEffects", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.particle.BlastShaders", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.particle.FxLights", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.renderer.AircraftCountermeasureEffects", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.renderer.AircraftDamageEffects", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.renderer.AircraftDetachedWings", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.renderer.AircraftSurfaceSmoke", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.renderer.AircraftWreckFire", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.renderer.FarVehicleRenderer", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.renderer.JettisonedParts", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.renderer.RicochetTracers", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.renderer.curio.ParachuteRenderer$Companion", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.renderer.entity.TurretWreckVisualProviders", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.renderer.special.ContainerBlockPreview", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.renderer.special.PhosphorusFireRenderer", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderBackends", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.screens.FuMO25ScreenHelper", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.screens.SnapshotWarningScreen$Companion", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.screens.VehicleSettingsScreen$VehicleSettingsMenuSubscriber", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.shader.ThermalShaderHandler$Companion", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.sound.DistantVehicleAudio", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.sound.VehicleReloadSounds", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.sound.vehicle.VehicleFireLoopAudio", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.vehicle.VehicleTerminalInput", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.vehicle.VehicleTerminalKeys", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.client.weapon.HighRateAmmoHud", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.command.CommandRegister", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.data.DataLoader", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.data.DataLoader$ClientReloadListener", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.data.loot.WreckageLootDataManager", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.AircraftArmamentDiagnostics", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.AircraftLaserLaunchTestScenario", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.AircraftSurfaceTestScenario", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.BombImpactPredictorDiagnostics", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.DistantBombDiagnostics", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.EliteAudioPlayback", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.EliteVehicleDiagnostics", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.FarProjectileTestScenario", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.FarTerrainTestScenario", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.MixedFleetDiagnostics", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.PerfProbe", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.RoundParityScenario", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.StressDiagnostics", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.TestAircraftManager", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.diagnostics.WarDiagnostics", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity$Companion", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.entity.living.TargetEntity$Companion", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.entity.vehicle.base.TurretLandingCrush", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.event.ClickEventHandler", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.event.ClientEventHandler", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.event.ClientMouseHandler", false, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.event.GunEventHandler", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.event.LivingEventHandler", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.init.ModKeyMappings", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.init.ModParticles", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.init.ModPerks", true, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.init.ModProperties", true, true, modBus, isClient);
      register("com.atsuishio.superbwarfare.inventory.menu.EnergyMenu$Companion", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu$Companion", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.item.curio.IffItem$Companion", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.item.gun.GunItem", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.item.gun.GunShotPairing", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.mobeffect.BurnMobEffect", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.mobeffect.PhosphorusFireMobEffect", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.mobeffect.ShockMobEffect", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.network.FixedWingPilotIntentTransport", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.network.NetworkTelemetry", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.perk.damage.BattleOfWits", false, false, modBus, isClient);
      register("com.atsuishio.superbwarfare.resource.BedrockModelLoader", true, true, modBus, isClient);
   }

   private static void register(String className, boolean isModBus, boolean clientOnly, IEventBus modBus, boolean isClient) {
      if (clientOnly && !isClient) {
         return;
      }
      try {
         Class<?> cls = Class.forName(className, false, JavaEventSubscriberRegistry.class.getClassLoader());
         if (isModBus) {
            modBus.register(cls);
         } else {
            MinecraftForge.EVENT_BUS.register(cls);
         }
      } catch (Throwable t) {
         throw new RuntimeException("Failed to register event subscriber: " + className, t);
      }
   }
}