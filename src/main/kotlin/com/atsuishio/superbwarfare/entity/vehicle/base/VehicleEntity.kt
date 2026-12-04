package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasureWire
import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures
import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections
import com.atsuishio.superbwarfare.api.aircraft.AircraftGunPodGroups
import com.atsuishio.superbwarfare.api.aircraft.AircraftRearmManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreWeapons
import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules
import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures.Program
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget
import com.atsuishio.superbwarfare.api.projectile.ProjectileObbTargets
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget.Hit
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleActionController
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleActionSnapshot
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleDamagedRecoveryMode
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleRepairPolicies
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleRepairPolicy
import com.atsuishio.superbwarfare.api.vehicle.aim.HelicopterTurretAim
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimCameraRay
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimController
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimDirectionFrame
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMath
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimOpticalCameraPolicy
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationAxes
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationSample
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfileProvider
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProxy
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProxySlot
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleProfileProvider
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleRole
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimSnapshot
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimSnapshots
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleFcsZeroState
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleGunStabilizerSpec
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleLaserRangefinder
import com.atsuishio.superbwarfare.api.vehicle.aim.VehiclePassengerStationFrame
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleCameraMode
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleCameraPoliciesKt
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleSeatEyeRule
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleSeatPoseResolver
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleSeatPoseSnapshot
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot
import com.atsuishio.superbwarfare.api.vehicle.control.VehicleExternalDriver
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageResult
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckSurfaceEntity
import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContext
import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContexts
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategyProvider
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingHandlingProfile
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingLandingGear
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntentSnapshot
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingSweepProfile
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingWingSweep
import com.atsuishio.superbwarfare.api.vehicle.flight.FlightPositionCorrection
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterPilotInputPolicy
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtGunnerView
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuite
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuites
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtViewData
import com.atsuishio.superbwarfare.api.vehicle.flight.PilotIntentFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightAttitude
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightController
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInputContext
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategyProvider
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightAttitude.Angles
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightAttitude.Cache
import com.atsuishio.superbwarfare.api.vehicle.lifecycle.VehicleItemLifecycleProviders
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleDefinition
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState
import com.atsuishio.superbwarfare.api.vehicle.pose.StampedFlightPresentation
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleAttachmentResolver
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleAttachmentSnapshot
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentationTimeline
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseComposition
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseProvider
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseSnapshot
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleTransformSnapshot
import com.atsuishio.superbwarfare.api.vehicle.render.FarFixedWingVisualState
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehiclePresentation
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSimulationPolicy
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot
import com.atsuishio.superbwarfare.api.vehicle.render.VehicleChunkTicketPolicy
import com.atsuishio.superbwarfare.api.vehicle.weapon.ActiveVehicleWeaponPair
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleHudAimRay
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidance
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidanceContext
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponPair
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponPairProvider
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponScheduleSnapshot
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponScheduler
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponShotDiagnostics
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSlot
import com.atsuishio.superbwarfare.api.weapon.ReloadTransitionPolicy
import com.atsuishio.superbwarfare.api.weapon.ShotFrameReference
import com.atsuishio.superbwarfare.api.weapon.ShotRejectionReason
import com.atsuishio.superbwarfare.api.weapon.ShotResult
import com.atsuishio.superbwarfare.api.weapon.VehicleReloadAudio
import com.atsuishio.superbwarfare.capability.ModCapabilities
import com.atsuishio.superbwarfare.capability.energy.SyncedEntityEnergyStorage
import com.atsuishio.superbwarfare.capability.player.PlayerVariable
import com.atsuishio.superbwarfare.client.VehicleAimPresentationController
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient
import com.atsuishio.superbwarfare.client.camera.AircraftChaseCameraOffset
import com.atsuishio.superbwarfare.client.camera.HelicopterWtCamera
import com.atsuishio.superbwarfare.client.camera.VehicleCameraRequest
import com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver
import com.atsuishio.superbwarfare.client.particle.CannonMuzzleFlareOption
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.client.weapon.HighRateAmmoHud
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.data.StringOrVec3
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo
import com.atsuishio.superbwarfare.data.gun.ShootPos
import com.atsuishio.superbwarfare.data.loot.WreckageLootData
import com.atsuishio.superbwarfare.data.loot.WreckageLootDataManager
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.data.vehicle.VehicleData
import com.atsuishio.superbwarfare.data.vehicle.VehiclePropertyModifier
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos
import com.atsuishio.superbwarfare.data.vehicle.subdata.DestroyInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.DismountInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationBinding
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationParent
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationWeaponKind
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleAttachmentInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleContainerType
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleLoopSoundChannel
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleLoopSoundMode
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleWeaponPairData
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Track
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Wheel
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.EntityUtilKt
import com.atsuishio.superbwarfare.entity.OBBEntity
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity
import com.atsuishio.superbwarfare.entity.vehicle.Tom6Entity
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier
import com.atsuishio.superbwarfare.entity.vehicle.utils.GroundRestPolicy
import com.atsuishio.superbwarfare.entity.vehicle.utils.TerrainSupportPose
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleMiscUtils
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleMotionUtils
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleWeaponUtils
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.event.ClientMouseHandler
import com.atsuishio.superbwarfare.event.GunEventHandler
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSerializers
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.inventory.handler.VehicleContainerHandler
import com.atsuishio.superbwarfare.inventory.menu.HugeVehicleContainerMenu
import com.atsuishio.superbwarfare.inventory.menu.LargeVehicleContainerMenu
import com.atsuishio.superbwarfare.inventory.menu.MediumVehicleContainerMenu
import com.atsuishio.superbwarfare.inventory.menu.MiniVehicleContainerMenu
import com.atsuishio.superbwarfare.inventory.menu.SmallVehicleContainerMenu
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem
import com.atsuishio.superbwarfare.item.curio.DogTagItem
import com.atsuishio.superbwarfare.network.AimPresentationTraceSample
import com.atsuishio.superbwarfare.network.NetworkTelemetry
import com.atsuishio.superbwarfare.network.VehicleDismountServer
import com.atsuishio.superbwarfare.network.VehicleHelicopterAtgmCameraRayState
import com.atsuishio.superbwarfare.network.VehicleHelicopterAtgmCameraRayTransport
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.network.message.receive.ClientVehicleItemMessage
import com.atsuishio.superbwarfare.network.message.receive.EntitySyncMessage
import com.atsuishio.superbwarfare.network.message.receive.VehicleBlastImpulseMessage
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.DamageHandler
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.InventoryTool
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.ProjectileCalculator
import com.atsuishio.superbwarfare.tools.RangeTool
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.TraceTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.atsuishio.superbwarfare.tools.CustomExplosion.Builder
import com.atsuishio.superbwarfare.tools.blast.TntBlast
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData
import com.google.common.collect.ImmutableList
import com.google.common.collect.UnmodifiableIterator
import com.google.gson.JsonElement
import com.mojang.math.Axis
import java.util.ArrayList
import java.util.Arrays
import java.util.EnumSet
import java.util.HashMap
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.LinkedHashSet
import java.util.Locale
import java.util.Objects
import java.util.Optional
import java.util.UUID
import java.util.Map.Entry
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap.KeySetView
import java.util.function.BiConsumer
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate
import java.util.stream.Stream
import javax.annotation.ParametersAreNonnullByDefault
import kotlin.jvm.functions.Function1
import kotlin.jvm.functions.Function3
import kotlin.jvm.internal.InlineMarker
import kotlin.jvm.internal.Ref.IntRef
import kotlin.random.Random
import net.minecraft.ChatFormatting
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.NonNullList
import net.minecraft.core.Position
import net.minecraft.core.RegistryAccess
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.IntArrayTag
import net.minecraft.nbt.IntTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.network.syncher.SynchedEntityData.DataValue
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerChunkCache
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.TicketType
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.ContainerHelper
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.MenuProvider
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.HasCustomInventoryScreen
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.Entity.MoveFunction
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.entity.ai.attributes.Attribute
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.AbstractArrow
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.entity.vehicle.DismountHelper
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.NameTagItem
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.CollisionGetter
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.shapes.VoxelShape
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.common.ForgeMod
import net.minecraftforge.common.capabilities.Capability
import net.minecraftforge.common.capabilities.ForgeCapabilities
import net.minecraftforge.common.util.FakePlayer
import net.minecraftforge.common.util.LazyOptional
import net.minecraftforge.energy.IEnergyStorage
import net.minecraftforge.items.ItemHandlerHelper
import net.minecraftforge.network.NetworkHooks
import net.minecraftforge.registries.ForgeRegistries
import org.apache.logging.log4j.Logger
import org.joml.Math
import org.joml.Matrix4d
import org.joml.Quaterniond
import org.joml.Quaternionfc
import org.joml.Vector3d
import org.joml.Vector3dc
import org.joml.Vector3f
import org.joml.Vector4d

public abstract class VehicleEntity : Entity, VehiclePropertyModifier, HasCustomInventoryScreen, OBBEntity, ProjectileCollisionTarget {
   private final val persistentStateOwner: VehiclePersistentStateOwner = VehiclePersistentStateOwner()
   private final val synchronizedStateOwner: VehicleSynchronizedStateOwner = VehicleSynchronizedStateOwner()
   private final val vehicleWeaponRuntime: VehicleWeaponRuntime =
      VehicleWeaponRuntime(this, VehicleEntity::vehicleWeaponRuntime$lambda$0, VehicleEntity::vehicleWeaponRuntime$lambda$1)
      private final val kinematicStateOwner: VehicleKinematicStateOwner = VehicleKinematicStateOwner()
   private final val combatStateOwner: VehicleCombatStateOwner = VehicleCombatStateOwner()
   private final val vehicleModuleStateService: VehicleModuleStateService = VehicleModuleStateService(VehicleEntityModuleStateAccess(this))
   private final val vehicleDestructionLifecycleService: VehicleDestructionLifecycleService = VehicleDestructionLifecycleService(this)
   private final val vehicleDamageLifecycleService: VehicleDamageLifecycleService = VehicleDamageLifecycleService(this)
   private final val vehicleCollisionEnvironmentService: VehicleCollisionEnvironmentService = VehicleCollisionEnvironmentService(this)
   private final val aircraftTerrainCollisionService: AircraftTerrainCollisionService = AircraftTerrainCollisionService(this)
   internal final val collisionResponse: VehicleCollisionResponseService = VehicleCollisionResponseService(this)
   private final val fixedWingGroundContactService: FixedWingGroundContactService = FixedWingGroundContactService(this)
   private final val vehicleGroundMotionService: VehicleGroundMotionService = VehicleGroundMotionService(this)
   private final val lifecycleStateOwner: VehicleLifecycleStateOwner = VehicleLifecycleStateOwner()
   private final val clientPresentationStateOwner: VehicleClientPresentationStateOwner = VehicleClientPresentationStateOwner()

   private final var activeDestructionContext: VehicleDestructionContext?
      private final get() {
         return this.vehicleDestructionLifecycleService.getActiveContext()
      }

      private final set(value) {
         this.vehicleDestructionLifecycleService.setActiveContext(value)
      }


   private final val weaponScheduler: VehicleWeaponScheduler = VehicleWeaponScheduler(this)
   private final val vehicleAimController: VehicleAimController = VehicleAimController(this)
   private final val vehicleFlightController: VehicleFlightController = VehicleFlightController(this)
   private final val aircraftCountermeasures: AircraftCountermeasures = AircraftCountermeasures(this)
   private final val vehicleTickPipeline: VehicleTickPipeline = VehicleTickPipeline(this)
   private final val vehicleActionController: VehicleActionController = VehicleActionController(this, this::publishVehicleActionSnapshots)

   private final val acceptedHelicopterAtgmCameraRays: LinkedHashMap<HelicopterAtgmCameraRayKey, VehicleHelicopterAtgmCameraRayState>
      private final get() {
         return this.combatStateOwner.getAcceptedHelicopterAtgmCameraRays()
      }


   private final var vehicleInputBits: Short
      private final get() {
         return this.synchronizedStateOwner.getVehicleInputBits()
      }

      private final set(value) {
         this.synchronizedStateOwner.setVehicleInputBits(value)
      }


   public final var gunDataMap: Map<String, GunData>
      public final get() {
         val rawMap: java.util.Map = this.entityData.get(GUN_DATA_MAP) as java.util.Map
         val config: DefaultVehicleData = this.computed()
         val var10000: VehicleWeaponRuntime = this.vehicleWeaponRuntime
         return var10000.resolveGunDataMap(rawMap, config)
      }

      public final set(value) {
         if (this.entityData.get(GUN_DATA_MAP) == value) {
            NetworkTelemetry.INSTANCE.recordEntityDataSuppressed("vehicle_gun_data_map_logical_equal")
         } else {
            this.entityData.set(GUN_DATA_MAP, MapsKt.toMap(value))
            this.vehicleWeaponRuntime.invalidateResolvedGunData()
         }
      }


   private final var initialPassengerReloadProgressApplied: Boolean
      private final get() {
         return this.persistentStateOwner.getInitialPassengerReloadProgressApplied()
      }

      private final set(value) {
         this.persistentStateOwner.setInitialPassengerReloadProgressApplied(value)
      }


   private final val vehicleData: VehicleData = VehicleData(this)

   private final var vehicleAimProfileDataOwner: DefaultVehicleData?
      private final get() {
         return this.clientPresentationStateOwner.getVehicleAimProfileDataOwner()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setVehicleAimProfileDataOwner(value)
      }


   private final val vehicleAimProfileCache: HashMap<Long, VehicleAimProfile?>
      private final get() {
         return this.clientPresentationStateOwner.getVehicleAimProfileCache()
      }


   public final var obb: List<OBBInfo> = CollectionsKt.emptyList()
      internal final set(value) {
         this.obb = value
         ProjectileObbTargets.INSTANCE.updated(this)
      }


   private final var vehiclePoseSequence: Int
      private final get() {
         return this.clientPresentationStateOwner.getVehiclePoseSequence()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setVehiclePoseSequence(value)
      }


   private final var vehiclePosePrevious: VehiclePoseSnapshot
      private final get() {
         return this.clientPresentationStateOwner.getVehiclePosePrevious()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setVehiclePosePrevious(value)
      }


   private final var vehiclePoseCurrent: VehiclePoseSnapshot
      private final get() {
         return this.clientPresentationStateOwner.getVehiclePoseCurrent()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setVehiclePoseCurrent(value)
      }


   private final var vehiclePosePayload: String
      private final get() {
         return this.clientPresentationStateOwner.getVehiclePosePayload()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setVehiclePosePayload(value)
      }


   private final var vehiclePoseClientUpdateTick: Int
      private final get() {
         return this.clientPresentationStateOwner.getVehiclePoseClientUpdateTick()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setVehiclePoseClientUpdateTick(value)
      }


   private final var vehiclePoseAbsolutePending: PendingVehiclePoseAbsolute?
      private final get() {
         return this.clientPresentationStateOwner.getVehiclePoseAbsolutePending()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setVehiclePoseAbsolutePending(value)
      }


   private final val vehicleChassisPresentationTimeline: VehicleChassisPresentationTimeline
      private final get() {
         return this.clientPresentationStateOwner.getVehicleChassisPresentationTimeline()
      }


   private final val vehicleAttachmentResolver: VehicleAttachmentResolver = VehicleAttachmentResolver()
   private final val vehicleClientPresentationService: VehicleClientPresentationService =
      VehicleClientPresentationService(this, this.clientPresentationStateOwner, this.vehicleAimController)

   private final val aimPresentationCache: HashMap<AimPresentationCacheKey, VehicleAimPresentationFrame?>
      private final get() {
         return this.clientPresentationStateOwner.getAimPresentationCache()
      }


   private final var aimPresentationCacheTick: Int
      private final get() {
         return this.clientPresentationStateOwner.getAimPresentationCacheTick()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setAimPresentationCacheTick(value)
      }


   private final var aimPresentationCachePartialBits: Int
      private final get() {
         return this.clientPresentationStateOwner.getAimPresentationCachePartialBits()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setAimPresentationCachePartialBits(value)
      }


   private final var aimPresentationCacheEpoch: Int
      private final get() {
         return this.clientPresentationStateOwner.getAimPresentationCacheEpoch()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setAimPresentationCacheEpoch(value)
      }


   private final val aimPresentationContinuity: HashMap<AimPresentationCacheKey, VehicleAimPresentationFrame>
      private final get() {
         return this.clientPresentationStateOwner.getAimPresentationContinuity()
      }


   private final val aimPresentationResolvedSequences: HashMap<AimPresentationCacheKey, Int>
      private final get() {
         return this.clientPresentationStateOwner.getAimPresentationResolvedSequences()
      }


   private final val aimPresentationTraceCacheHits: HashSet<AimPresentationCacheKey>
      private final get() {
         return this.clientPresentationStateOwner.getAimPresentationTraceCacheHits()
      }


   private final var aimPresentationContinuityEpoch: Int
      private final get() {
         return this.clientPresentationStateOwner.getAimPresentationContinuityEpoch()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setAimPresentationContinuityEpoch(value)
      }


   private final val aimPresentationAdmissionReasons: LinkedHashMap<AimPresentationCacheKey, AimPresentationAdmissionReason>
      private final get() {
         return this.clientPresentationStateOwner.getAimPresentationAdmissionReasons()
      }


   private final var aimPresentationControllerEpochInitialized: Boolean
      private final get() {
         return this.clientPresentationStateOwner.getAimPresentationControllerEpochInitialized()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setAimPresentationControllerEpochInitialized(value)
      }


   private final var aimPresentationTurretControllerUuid: UUID?
      private final get() {
         return this.clientPresentationStateOwner.getAimPresentationTurretControllerUuid()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setAimPresentationTurretControllerUuid(value)
      }


   private final var aimPresentationStationControllerUuid: UUID?
      private final get() {
         return this.clientPresentationStateOwner.getAimPresentationStationControllerUuid()
      }

      private final set(value) {
         this.clientPresentationStateOwner.setAimPresentationStationControllerUuid(value)
      }


   public final var lastRequestedMovement: Vec3
      public final get() {
         return this.kinematicStateOwner.getLastRequestedMovement()
      }

      public final set(value) {
         this.kinematicStateOwner.setLastRequestedMovement(value)
      }


   public final var lastResolvedMovement: Vec3
      public final get() {
         return this.kinematicStateOwner.getLastResolvedMovement()
      }

      public final set(value) {
         this.kinematicStateOwner.setLastResolvedMovement(value)
      }


   public final var lastCollisionStepCandidateDeltaY: Double
      public final get() {
         return this.kinematicStateOwner.getLastCollisionStepCandidateDeltaY()
      }

      public final set(value) {
         this.kinematicStateOwner.setLastCollisionStepCandidateDeltaY(value)
      }


   public final var lastCollisionStepAppliedDeltaY: Double
      public final get() {
         return this.kinematicStateOwner.getLastCollisionStepAppliedDeltaY()
      }

      public final set(value) {
         this.kinematicStateOwner.setLastCollisionStepAppliedDeltaY(value)
      }


   public final var engineInfo: EngineInfo?
      internal set

   private final val vehicleEngineRuntime: VehicleEngineRuntime = VehicleEngineRuntime(VehicleEntity::vehicleEngineRuntime$lambda$3)

   protected final var interpolationSteps: Int
      internal set

   protected final var xO: Double
      internal set

   protected final var yO: Double
      internal set

   protected final var zO: Double
      internal set

   public final var roll: Float
      internal final set(value) {
         this.roll = value
         this.refreshPhysicalCollisionBounds()
      }


   public final var prevRoll: Float
      internal set

   public final var repairCoolDown: Int = this.maxRepairCoolDown()
      internal set

   public final var crash: Boolean
      internal set

   public open var turretYRot: Float
      internal final set

   public open var turretXRot: Float
      internal final set

   public open var turretYRotO: Float
      internal final set

   public open var turretXRotO: Float
      internal final set

   public final var turretYRotLock: Float
      internal set

   public final var gunYRot: Float
      internal set

   public final var gunXRot: Float
      internal set

   public final var gunYRotO: Float
      internal set

   public final var gunXRotO: Float
      internal set

   protected final var noPassengerTime: Int
      internal set

   protected final var damageDebugResultReceiver: Player?
      internal set

   public final var decoyReloadCoolDown: Int
      internal set

   public final var lastTickSpeed: Double
      internal set

   protected final var lastTickVerticalSpeed: Double
      internal set

   public final var collisionCoolDown: Int
      internal set

   private final var wasEngineRunning: Boolean
      private final get() {
         return this.lifecycleStateOwner.getWasEngineRunning()
      }

      private final set(value) {
         this.lifecycleStateOwner.setWasEngineRunning(value)
      }


   private final var wasHornWorking: Boolean
      private final get() {
         return this.lifecycleStateOwner.getWasHornWorking()
      }

      private final set(value) {
         this.lifecycleStateOwner.setWasHornWorking(value)
      }


   private final var wasStuka: Boolean
      private final get() {
         return this.lifecycleStateOwner.getWasStuka()
      }

      private final set(value) {
         this.lifecycleStateOwner.setWasStuka(value)
      }


   private final var wasHeliCrash: Boolean
      private final get() {
         return this.lifecycleStateOwner.getWasHeliCrash()
      }

      private final set(value) {
         this.lifecycleStateOwner.setWasHeliCrash(value)
      }


   private final var wasVehicleSkip: Boolean
      private final get() {
         return this.lifecycleStateOwner.getWasVehicleSkip()
      }

      private final set(value) {
         this.lifecycleStateOwner.setWasVehicleSkip(value)
      }


   private final var wasFiring: Boolean
      private final get() {
         return this.lifecycleStateOwner.getWasFiring()
      }

      private final set(value) {
         this.lifecycleStateOwner.setWasFiring(value)
      }


   public open var targetSpeed: Double
      public open get() {
         return if (this.vehicleActionController.allowsMovement()) this.targetSpeed else 0.0
      }

      internal final set

   public final var rudderRot: Float
      internal set

   public final var rudderRotO: Float
      internal set

   public final var leftWheelRot: Float
      internal set

   public final var rightWheelRot: Float
      internal set

   public final var leftWheelRotO: Float
      internal set

   public final var rightWheelRotO: Float
      internal set

   public final var leftTrackO: Float
      internal set

   public final var rightTrackO: Float
      internal set

   public final var leftTrack: Float
      internal set

   public final var rightTrack: Float
      internal set

   public final var propellerRot: Float
      internal set

   public final var propellerRotO: Float
      internal set

   public final var recoilShake: Double
      internal set

   public final var recoilShakeO: Double
      internal set

   public final var flap1LRot: Float
      internal set

   public final var flap1LRotO: Float
      internal set

   public final var flap1RRot: Float
      internal set

   public final var flap1RRotO: Float
      internal set

   public final var flap1L2Rot: Float
      internal set

   public final var flap1L2RotO: Float
      internal set

   public final var flap1R2Rot: Float
      internal set

   public final var flap1R2RotO: Float
      internal set

   public final var flap2LRot: Float
      internal set

   public final var flap2LRotO: Float
      internal set

   public final var flap2RRot: Float
      internal set

   public final var flap2RRotO: Float
      internal set

   public final var flap3Rot: Float
      internal set

   public final var flap3RotO: Float
      internal set

   private final var gearRotO: Float

   public final var gearRot: Float
      internal set

   public final var wingSweepO: Float
      internal set

   public final var wingSweep: Float
      internal set

   public final var engineStart: Boolean
      internal set

   public final var engineStartOver: Boolean
      internal set

   public final var holdTick: Int
      internal set

   public final var holdPowerTick: Int
      internal set

   public final var destroyRot: Float
      internal set

   public final var jumpCoolDown: Int
      internal set

   public final var deltaMovementO: Vec3
      internal set

   public final var positionO: Vec3
      internal set

   public final var absoluteSpeed: Double
      internal set

   public final var absoluteSpeedO: Double
      internal set

   public final var absoluteSpeedLerp: Double
      internal set

   public final var pitchAngle: Float
      internal set

   public final var pitchVelocity: Float
      internal set

   public final var prevPitchAngle: Float
      internal set

   public final var rollAngle: Float
      internal set

   public final var rollVelocity: Float
      internal set

   public final var prevRollAngle: Float
      internal set

   public final var prevMotion: Vec3?
      internal set

   public final var lastDamageSource: DamageSource?
      public final get() {
         if (this.level().getGameTime() - this.lastDamageStamp > 40L) {
            this.lastDamageSource = null
         }

         return this.lastDamageSource
      }

      internal set

   public final var lastDamageStamp: Long
      internal set

   public final var forwardInputDown: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(FORWARD_INPUT_DOWN, this, $$delegatedProperties[0])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(FORWARD_INPUT_DOWN, this, $$delegatedProperties[0], var1)
      }


   public final var backInputDown: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(BACK_INPUT_DOWN, this, $$delegatedProperties[1])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(BACK_INPUT_DOWN, this, $$delegatedProperties[1], var1)
      }


   public final var leftInputDown: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(LEFT_INPUT_DOWN, this, $$delegatedProperties[2])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(LEFT_INPUT_DOWN, this, $$delegatedProperties[2], var1)
      }


   public final var rightInputDown: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(RIGHT_INPUT_DOWN, this, $$delegatedProperties[3])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(RIGHT_INPUT_DOWN, this, $$delegatedProperties[3], var1)
      }


   public final var upInputDown: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(UP_INPUT_DOWN, this, $$delegatedProperties[4])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(UP_INPUT_DOWN, this, $$delegatedProperties[4], var1)
      }


   public final var downInputDown: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(DOWN_INPUT_DOWN, this, $$delegatedProperties[5])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(DOWN_INPUT_DOWN, this, $$delegatedProperties[5], var1)
      }


   public final var fireInputDown: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(FIRE_INPUT_DOWN, this, $$delegatedProperties[6])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(FIRE_INPUT_DOWN, this, $$delegatedProperties[6], var1)
      }


   public final var decoyInputDown: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(DECOY_INPUT_DOWN, this, $$delegatedProperties[7])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(DECOY_INPUT_DOWN, this, $$delegatedProperties[7], var1)
      }


   public final var sprintInputDown: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(SPRINT_INPUT_DOWN, this, $$delegatedProperties[8])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(SPRINT_INPUT_DOWN, this, $$delegatedProperties[8], var1)
      }


   public final var mouseMoveSpeedX: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(MOUSE_SPEED_X, this, $$delegatedProperties[9]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(MOUSE_SPEED_X, this, $$delegatedProperties[9], var1)
      }


   public final var mouseMoveSpeedY: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(MOUSE_SPEED_Y, this, $$delegatedProperties[10]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(MOUSE_SPEED_Y, this, $$delegatedProperties[10], var1)
      }


   private final val inventoryEnergyService: VehicleInventoryEnergyService

   public final val inventory: VehicleContainerHandler
      public final get() {
         return this.inventoryEnergyService.getInventory()
      }


   public open var maxStackSize: Int
      internal final set

   private final val seatingStateOwner: VehicleSeatingStateOwner<Entity>

   private final val passengerSlots: MutableList<Entity?>
      private final get() {
         return this.seatingStateOwner.getSlots()
      }


   public final var entityIndexOverride: Function<Entity, Int>?
      internal set

   public final val thirdPersonCameraPosition: Vec3
      public final get() {
         val pos: Vec3 = AircraftChaseCameraOffset.INSTANCE.thirdPerson(this.getVehicleType(), this.computed().getThirdPersonCameraPos())
         return Vec3(pos.z + ClientMouseHandler.custom3pDistanceLerp, pos.y, pos.x)
      }


   private final val flightAttitudeCache: Cache

   @Deprecated(message = "Use getEnergyStorage(); direct storage ownership is internal")
   protected final var energyStorage: SyncedEntityEnergyStorage
      protected final get() {
         return this.inventoryEnergyService.syncedEnergyStorage()
      }

      protected final set(value) {
         this.inventoryEnergyService.replaceEnergyStorage(value)
      }


   @Deprecated(message = "Use getCapability(ForgeCapabilities.ENERGY)")
   protected final var energyOptional: LazyOptional<IEnergyStorage>
      protected final get() {
         return this.inventoryEnergyService.energyCapability()
      }

      protected final set(value) {
         this.inventoryEnergyService.replaceEnergyCapability(value)
      }


   public final var isInitialized: Boolean
      internal final set(value) {
         this.isInitialized = var1
      }


   public final var energy: Int
      public final get() {
         return this.inventoryEnergyService.energy()
      }

      public final set(pEnergy) {
         this.inventoryEnergyService.setEnergy(pEnergy)
      }


   public final val maxEnergy: Int
      public final get() {
         return this.inventoryEnergyService.maxEnergy()
      }


   private final val gunAudioService: VehicleGunAudioService

   public final val lastDriver: Entity?
      public final get() {
         val var10000: Level = this.level()
         return EntityFindUtil.findEntity(var10000, this.getLastDriverUUID())
      }


   public final var health: Float
      public final get() {
         val var10000: Any = this.entityData.get(HEALTH)
         return (var10000 as java.lang.Number).floatValue()
      }

      public final set(value) {
         this.entityData.set(HEALTH, RangesKt.coerceIn(value, -this.getMaxHealth() - 10.toFloat(), this.getMaxHealth()))
      }


   public final val maxPassengers: Int
      public final get() {
         return this.computed().seats().size()
      }


   private final var blastSpinYaw: Float
   private final var blastSpinPitch: Float
   private final var blastSpinRoll: Float

   public final val shootSoundInstance: SoundEvent?
      public final get() {
         val gunData: GunData = this.getGunData(0)
         if (gunData != null) {
            val instance: SoundEvent = gunData.get(GunProp.SOUND_INFO).getFireSoundInstances()
            return instance ?: SoundEvents.EMPTY
         } else {
            return this.getShootSoundInstance("Main")
         }
      }


   public final val isFiring: Boolean
      public final get() {
         val var10000: GunData = this.getGunData(0)
         if (var10000 == null) {
            return false
         } else if (var10000.shootTimer.get() <= 0) {
            return false
         } else {
            return var10000.get(GunProp.SOUND_INFO).getFireSoundInstances() != null
         }
      }


   public open val ammoSupplier: Entity
      public open get() {
         return this
      }


   public final var clientSightSeat: Int
      private set

   public open val customTurretMinPitch: Float
      public open get() {
         return 0.0F
      }


   public final val customTurretMaxPitch: Float
      public final get() {
         return 0.0F
      }


   protected final var positionTransform: HashMap<String, Function<Float, Matrix4d>>
      internal set

   protected final var vectorTransform: HashMap<String, Function<Float, Vec3>>
      internal set

   protected final var rotationTransform: HashMap<String, Function<Float, Quaterniond>>
      internal set

   public final val flightStrategyOwnsAttitudeThisTick: Boolean
      public final get() {
         return this.vehicleFlightController.getStrategyOwnsAttitudeThisTick()
      }


   private final var rotorCoupledHelicopterControlEpoch: Long

   public final val rotateOffsetHeight: Double
      public final get() {
         return this.computed().getRotateOffsetHeight()
      }


   public final val terrainSupportPose: TerrainSupportPose

   public final val turretPos: Vec3?
      public final get() {
         return this.computed().getTurretPos()
      }


   public open val turretControllerIndex: Int
      public open get() {
         return this.computed().getTurretControllerIndex()
      }


   public final val turretTurnXSpeed: Float
      public final get() {
         return this.computed().getTurretTurnSpeed().x * 1.15F
      }


   public final val turretTurnYSpeed: Float
      public final get() {
         return this.computed().getTurretTurnSpeed().y * 1.15F
      }


   public final val turretMinYaw: Float
      public final get() {
         return this.computed().getTurretYawRange().x
      }


   public final val turretMaxYaw: Float
      public final get() {
         return this.computed().getTurretYawRange().y
      }


   public final val turretMinPitch: Float
      public final get() {
         return this.computed().getTurretPitchRange().x
      }


   public final val turretMaxPitch: Float
      public final get() {
         return this.computed().getTurretPitchRange().y
      }


   public final val barrelPosition: Vec3?
      public final get() {
         return this.computed().getBarrelPos()
      }


   public final val passengerWeaponStationParent: PassengerWeaponStationParent
      public final get() {
         return if (this.isHullParentedPassengerWeaponStation()) PassengerWeaponStationParent.HULL else PassengerWeaponStationParent.TURRET
      }


   public final val passengerWeaponStationWeaponId: String?
      public final get() {
         val var1: PassengerWeaponStationBinding = this.computed().getPassengerWeaponStationBinding()
         if (var1 != null) {
            val var2: PassengerWeaponStationBinding = if (var1.hasTypedIdentity() && this.hasPassengerWeaponStation()) var1 else null
            if (var2 != null) {
               return var2.getWeaponId()
            }
         }

         return null
      }


   public final val passengerWeaponStationWeaponKind: PassengerWeaponStationWeaponKind?
      public final get() {
         val var1: PassengerWeaponStationBinding = this.computed().getPassengerWeaponStationBinding()
         if (var1 != null) {
            val var2: PassengerWeaponStationBinding = if (var1.hasTypedIdentity() && this.hasPassengerWeaponStation()) var1 else null
            if (var2 != null) {
               return var2.getWeaponKind()
            }
         }

         return null
      }


   public final val passengerWeaponStationBaseYawDegrees: Float
      public final get() {
         val var1: PassengerWeaponStationBinding = this.computed().getPassengerWeaponStationBinding()
         if (var1 != null) {
            val var2: PassengerWeaponStationBinding = if (var1.hasTypedIdentity() && this.isHullParentedPassengerWeaponStation()) var1 else null
            if (var2 != null) {
               return var2.getBaseYawDegrees()
            }
         }

         return 0.0F
      }


   public final val passengerWeaponStationPosition: Vec3?
      public final get() {
         return this.computed().getPassengerWeaponStationPos()
      }


   public final val passengerWeaponStationBarrelPosition: Vec3?
      public final get() {
         return this.computed().getPassengerWeaponStationBarrelPos()
      }


   public final val passengerWeaponStationControllerIndex: Int
      public final get() {
         return this.computed().getPassengerWeaponStationControllerIndex()
      }


   public final val passengerWeaponYSpeed: Float
      public final get() {
         return this.computed().getPassengerWeaponStationTurnSpeed().y * 1.15F
      }


   public final val passengerWeaponXSpeed: Float
      public final get() {
         return this.computed().getPassengerWeaponStationTurnSpeed().x * 1.15F
      }


   public final val passengerWeaponMinPitch: Float
      public final get() {
         return this.computed().getPassengerWeaponStationPitchRange().x
      }


   public final val passengerWeaponMaxPitch: Float
      public final get() {
         return this.computed().getPassengerWeaponStationPitchRange().y
      }


   public final val passengerWeaponMinYaw: Float
      public final get() {
         return this.computed().getPassengerWeaponStationYawRange().x
      }


   public final val passengerWeaponMaxYaw: Float
      public final get() {
         return this.computed().getPassengerWeaponStationYawRange().y
      }


   public final val turretCustomPitch: Float
      public final get() {
         return this.computed().getTurretCustomPitch()
      }


   public final val vehicleIcon: ResourceLocation?
      public final get() {
         return this.computed().getVehicleIcon()
      }


   public open val mouseSensitivity: Double
      public open get() {
         return this.computed().getMouseSensitivity()
      }


   public final val passengerRenderScale: Float
      public final get() {
         return this.computed().getPassengerRenderScale()
      }


   public final val mass: Float
      public final get() {
         return this.computed().getMass()
      }


   public final val vehicleItemIcon: ResourceLocation?
      public final get() {
         return this.computed().getContainerIcon()
      }


   internal final var lastAircraftGLoad: Double

   public final val lastAttacker: Entity?
      public final get() {
         val var10000: Level = this.level()
         return EntityFindUtil.findEntity(var10000, this.getLastAttackerUUID())
      }


   private final var sectionCollisionTick: Int
   private final var goneSectionBoxes: List<AircraftTerrainBox>
   private final var collisionMemo: AircraftCollisionSnapshot?
   private final var collisionMemoTick: Int
   private final var collisionMemoX: Double
   private final var collisionMemoY: Double
   private final var collisionMemoZ: Double
   private final var collisionMemoYaw: Float
   private final var collisionMemoPitch: Float
   private final var collisionMemoRoll: Float
   private final var collisionMemoGear: Float
   private final var collisionMemoMask: Int
   private final var collisionMemoImpact: Boolean
   private final var collisionMemoDefinition: Any?
   private final var boundsBatch: Int
   private final var boundsPending: Boolean
   private final val supportingBlockSearch: VehicleSupportingBlockSearch

   public final val hudColor: Int
      public final get() {
         return this.computed().getHudColor().get()
      }


   public final var power: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(POWER, this, $$delegatedProperties[11]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(POWER, this, $$delegatedProperties[11], var1)
      }


   public final var deltaRot: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(DELTA_ROT, this, $$delegatedProperties[12]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(DELTA_ROT, this, $$delegatedProperties[12], var1)
      }


   public final var decoyReady: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(DECOY_READY, this, $$delegatedProperties[13])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(DECOY_READY, this, $$delegatedProperties[13], var1)
      }


   public final var synchedPropellerRot: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(SYNCHED_PROPELLER_ROT, this, $$delegatedProperties[14]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(SYNCHED_PROPELLER_ROT, this, $$delegatedProperties[14], var1)
      }


   public final var planeBreak: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(PLANE_BREAK, this, $$delegatedProperties[15]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(PLANE_BREAK, this, $$delegatedProperties[15], var1)
      }


   public final var synchedGearRot: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(SYNCHED_GEAR_ROT, this, $$delegatedProperties[16]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(SYNCHED_GEAR_ROT, this, $$delegatedProperties[16], var1)
      }


   public final var gearUp: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(GEAR_UP, this, $$delegatedProperties[17])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(GEAR_UP, this, $$delegatedProperties[17], var1)
      }


   public final var synchedWingSweep: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(SYNCHED_WING_SWEEP, this, $$delegatedProperties[18]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(SYNCHED_WING_SWEEP, this, $$delegatedProperties[18], var1)
      }


   public final var wingSweepSwept: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(WING_SWEEP_SWEPT, this, $$delegatedProperties[19])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(WING_SWEEP_SWEPT, this, $$delegatedProperties[19], var1)
      }


   public final var subEngineDamaged: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(SUB_ENGINE_DAMAGED, this, $$delegatedProperties[20])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(SUB_ENGINE_DAMAGED, this, $$delegatedProperties[20], var1)
      }


   public final var subEngineHealth: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(SUB_ENGINE_HEALTH, this, $$delegatedProperties[21]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(SUB_ENGINE_HEALTH, this, $$delegatedProperties[21], var1)
      }


   public final var mainEngineDamaged: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(MAIN_ENGINE_DAMAGED, this, $$delegatedProperties[22])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(MAIN_ENGINE_DAMAGED, this, $$delegatedProperties[22], var1)
      }


   public final var mainEngineHealth: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(MAIN_ENGINE_HEALTH, this, $$delegatedProperties[23]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(MAIN_ENGINE_HEALTH, this, $$delegatedProperties[23], var1)
      }


   public final var leftWheelDamaged: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(L_WHEEL_DAMAGED, this, $$delegatedProperties[24])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(L_WHEEL_DAMAGED, this, $$delegatedProperties[24], var1)
      }


   public final var leftWheelHealth: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(L_WHEEL_HEALTH, this, $$delegatedProperties[25]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(L_WHEEL_HEALTH, this, $$delegatedProperties[25], var1)
      }


   public final var rightWheelDamaged: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(R_WHEEL_DAMAGED, this, $$delegatedProperties[26])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(R_WHEEL_DAMAGED, this, $$delegatedProperties[26], var1)
      }


   public final var rightWheelHealth: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(R_WHEEL_HEALTH, this, $$delegatedProperties[27]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(R_WHEEL_HEALTH, this, $$delegatedProperties[27], var1)
      }


   public final var turretDamaged: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(TURRET_DAMAGED, this, $$delegatedProperties[28])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(TURRET_DAMAGED, this, $$delegatedProperties[28], var1)
      }


   public final var turretHealth: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(TURRET_HEALTH, this, $$delegatedProperties[29]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(TURRET_HEALTH, this, $$delegatedProperties[29], var1)
      }


   public final var selectedWeapon: List<Int>
      public final get() {
         return EntityUtilKt.getValue(SELECTED_WEAPON, this, $$delegatedProperties[30])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(SELECTED_WEAPON, this, $$delegatedProperties[30], var1)
      }


   public final var secondaryWeapon: List<Int>
      public final get() {
         return EntityUtilKt.getValue(SECONDARY_WEAPON, this, $$delegatedProperties[31])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(SECONDARY_WEAPON, this, $$delegatedProperties[31], var1)
      }


   public final var chargeProgress: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(CHARGE_PROGRESS, this, $$delegatedProperties[32]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(CHARGE_PROGRESS, this, $$delegatedProperties[32], var1)
      }


   public final var laserScale: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(LASER_SCALE, this, $$delegatedProperties[33]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(LASER_SCALE, this, $$delegatedProperties[33], var1)
      }


   public final var laserScaleO: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(LASER_SCALE_O, this, $$delegatedProperties[34]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(LASER_SCALE_O, this, $$delegatedProperties[34], var1)
      }


   public final var laserLength: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(LASER_LENGTH, this, $$delegatedProperties[35]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(LASER_LENGTH, this, $$delegatedProperties[35], var1)
      }


   public final var serverYaw: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(SERVER_YAW, this, $$delegatedProperties[36]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(SERVER_YAW, this, $$delegatedProperties[36], var1)
      }


   public final var serverPitch: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(SERVER_PITCH, this, $$delegatedProperties[37]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(SERVER_PITCH, this, $$delegatedProperties[37], var1)
      }


   public final var cannonRecoilTime: Int
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(CANNON_RECOIL_TIME, this, $$delegatedProperties[38]).intValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(CANNON_RECOIL_TIME, this, $$delegatedProperties[38], var1)
      }


   public final var cannonRecoilForce: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(CANNON_RECOIL_FORCE, this, $$delegatedProperties[39]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(CANNON_RECOIL_FORCE, this, $$delegatedProperties[39], var1)
      }


   public final var override: String
      public final get() {
         return EntityUtilKt.getValue(OVERRIDE, this, $$delegatedProperties[40])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(OVERRIDE, this, $$delegatedProperties[40], var1)
      }


   public final var lastAttackerUUID: String
      public final get() {
         return EntityUtilKt.getValue(LAST_ATTACKER_UUID, this, $$delegatedProperties[41])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(LAST_ATTACKER_UUID, this, $$delegatedProperties[41], var1)
      }


   public final var lastDriverUUID: String
      public final get() {
         return EntityUtilKt.getValue(LAST_DRIVER_UUID, this, $$delegatedProperties[42])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(LAST_DRIVER_UUID, this, $$delegatedProperties[42], var1)
      }


   public final var dogTagIcon: List<List<Short>>
      public final get() {
         return EntityUtilKt.getValue(DOG_TAG_ICON, this, $$delegatedProperties[43])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(DOG_TAG_ICON, this, $$delegatedProperties[43], var1)
      }


   public final var aiTurretTargetUUID: String
      public final get() {
         return EntityUtilKt.getValue(AI_TURRET_TARGET_UUID, this, $$delegatedProperties[44])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(AI_TURRET_TARGET_UUID, this, $$delegatedProperties[44], var1)
      }


   public final var aiPassengerWeaponTargetUUID: String
      public final get() {
         return EntityUtilKt.getValue(AI_PASSENGER_WEAPON_TARGET_UUID, this, $$delegatedProperties[45])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(AI_PASSENGER_WEAPON_TARGET_UUID, this, $$delegatedProperties[45], var1)
      }


   public final var yawWhileShoot: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(YAW_WHILE_SHOOT, this, $$delegatedProperties[46]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(YAW_WHILE_SHOOT, this, $$delegatedProperties[46], var1)
      }


   public final var hornVolume: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(HORN_VOLUME, this, $$delegatedProperties[47]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(HORN_VOLUME, this, $$delegatedProperties[47], var1)
      }


   public final var isWreck: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(IS_WRECK, this, $$delegatedProperties[48])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(IS_WRECK, this, $$delegatedProperties[48], var1)
      }


   public final var aircraftWreckStart: Long
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(AIRCRAFT_WRECK_START, this, $$delegatedProperties[49]).longValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(AIRCRAFT_WRECK_START, this, $$delegatedProperties[49], var1)
      }


   public final var aircraftWreckMotionX: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(AIRCRAFT_WRECK_MOTION_X, this, $$delegatedProperties[50]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(AIRCRAFT_WRECK_MOTION_X, this, $$delegatedProperties[50], var1)
      }


   public final var aircraftWreckMotionY: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(AIRCRAFT_WRECK_MOTION_Y, this, $$delegatedProperties[51]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(AIRCRAFT_WRECK_MOTION_Y, this, $$delegatedProperties[51], var1)
      }


   public final var aircraftWreckMotionZ: Float
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(AIRCRAFT_WRECK_MOTION_Z, this, $$delegatedProperties[52]).floatValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(AIRCRAFT_WRECK_MOTION_Z, this, $$delegatedProperties[52], var1)
      }


   public final var aircraftWreckWings: Int
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(AIRCRAFT_WRECK_WINGS, this, $$delegatedProperties[53]).intValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(AIRCRAFT_WRECK_WINGS, this, $$delegatedProperties[53], var1)
      }


   public final var aircraftWreckImpactTime: Long
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(AIRCRAFT_WRECK_IMPACT_TIME, this, $$delegatedProperties[54]).longValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(AIRCRAFT_WRECK_IMPACT_TIME, this, $$delegatedProperties[54], var1)
      }


   internal final var aircraftWreckBounces: Int
   internal final var aircraftLastWreckBounce: Long

   public final var sympatheticDetonated: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(SYMPATHETIC_DETONATED, this, $$delegatedProperties[55])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(SYMPATHETIC_DETONATED, this, $$delegatedProperties[55], var1)
      }


   public final var turretBurned: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(TURRET_BURNED, this, $$delegatedProperties[56])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(TURRET_BURNED, this, $$delegatedProperties[56], var1)
      }


   public final var turretBurnTimer: Int
      public final get() {
         return EntityUtilKt.<java.lang.Number>getValue(TURRET_BURN_TIMER, this, $$delegatedProperties[57]).intValue()
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(TURRET_BURN_TIMER, this, $$delegatedProperties[57], var1)
      }


   public final var hoverMode: Boolean
      public final get() {
         return EntityUtilKt.<java.lang.Boolean>getValue(HOVER_MODE, this, $$delegatedProperties[58])
      }

      public final set(<set-?>) {
         EntityUtilKt.setValue(HOVER_MODE, this, $$delegatedProperties[58], var1)
      }


   public final val hornSound: SoundEvent
      public final get() {
         return this.computed().getHornSound()
      }


   public final val vehicleType: VehicleType?
      public final get() {
         return this.computed().getType()
      }


   public final val isAmphibious: Boolean
      public final get() {
         return VehicleMiscUtils.isAmphibious(this)
      }


   open fun VehicleEntity(pEntityType: EntityType<?>, pLevel: Level) {
      super(pEntityType, pLevel)
      var var10001: Vec3 = this.getDeltaMovement()
      this.deltaMovementO = var10001
      var10001 = Vec3.ZERO
      this.positionO = var10001
      this.inventoryEnergyService = VehicleInventoryEnergyService(this)
      this.maxStackSize = 64
      this.seatingStateOwner = new VehicleSeatingStateOwner<>(this.generatePassengersList())
      this.flightAttitudeCache = VehicleFlightAttitude.Cache()
      this.gunAudioService = VehicleGunAudioService(this)
      this.clientSightSeat = -1
      this.positionTransform = new HashMap<>()
      this.vectorTransform = new HashMap<>()
      this.rotationTransform = new HashMap<>()
      this.registerTransforms()
      this.initOBB()
      this.inventoryEnergyService.initializeEnergyStorage()
      this.isInitialized = true
      this.setHealth(this.getMaxHealth())
      this.terrainSupportPose = TerrainSupportPose(this)
      this.lastAircraftGLoad = 1.0
      this.sectionCollisionTick = Integer.MIN_VALUE
      this.goneSectionBoxes = CollectionsKt.emptyList()
      this.collisionMemoTick = Integer.MIN_VALUE
      this.collisionMemoMask = Integer.MIN_VALUE
      this.supportingBlockSearch = VehicleSupportingBlockSearch()
      this.aircraftLastWreckBounce = java.lang.Long.MIN_VALUE
   }

   internal fun aircraftCountermeasuresAccess(): AircraftCountermeasures {
      return this.aircraftCountermeasures
   }

   public fun acceptExternalCountermeasures(flareHeld: Boolean, chaffHeld: Boolean) {
      if (!this.level().isClientSide) {
         this.aircraftCountermeasures.acceptCrewInput(this.level().getGameTime(), flareHeld, chaffHeld)
      }
   }

   internal fun publishedGunDataSnapshot(): Map<String, GunData> {
      val var10000: Any = this.entityData.get(GUN_DATA_MAP)
      return var10000 as MutableMap<java.lang.String, GunData>
   }

   internal fun publishWeaponRuntimeSnapshot(snapshot: Map<String, GunData>) {
      this.entityData.set(GUN_DATA_MAP, snapshot)
   }

   private fun publishTextSnapshot(accessor: EntityDataAccessor<String>, metricName: String, payload: String) {
      if (!this.level().isClientSide) {
         if (this.entityData.get(accessor) == payload) {
            NetworkTelemetry.INSTANCE.recordEntityDataSuppressed(metricName)
         } else {
            if (NetworkTelemetry.INSTANCE.isEnabled()) {
               val var10000: NetworkTelemetry = NetworkTelemetry.INSTANCE
               val var10002: ByteArray = payload.getBytes(Charsets.UTF_8)
               var10000.recordEntityDataDirty(metricName, var10002.length)
            }

            this.entityData.set(accessor, payload)
         }
      }
   }

   internal fun publishModuleStateSnapshot(payload: String) {
      this.publishTextSnapshot(MODULE_STATE_SNAPSHOT, "vehicle_module_state_snapshot", payload)
   }

   internal fun reportDamageDebug(source: DamageSource, amount: Float) {
      if (this.damageDebugResultReceiver != null) {
         this.damageDebugResultReceiver.sendSystemMessage(DamageHandler.INSTANCE.getDamageInfo(this, source, amount) as Component)
      }
   }

   internal fun invokeVanillaHurt(source: DamageSource, amount: Float): Boolean {
      return super.hurt(source, amount)
   }

   public fun getSeat(seatIndex: Int): SeatInfo? {
      return CollectionsKt.getOrNull(this.computed().seats(), seatIndex) as SeatInfo
   }

   public fun getSeat(passenger: Entity?): SeatInfo? {
      return this.getSeat(this.getSeatIndex(passenger))
   }

   public fun getGunData(seatIndex: Int): GunData? {
      val selectedIndex: Int = this.getSelectedWeapon(seatIndex)
      return if (selectedIndex < 0) null else this.getGunData(seatIndex, selectedIndex)
   }

   public fun getGunData(seatIndex: Int, weaponIndex: Int): GunData? {
      label11:
      if (this.getSeat(seatIndex) == null) {
         return null
      } else {
         val var10000: java.lang.String = CollectionsKt.getOrNull(this.getWeaponIds(seatIndex), weaponIndex) as java.lang.String
         return if (var10000 == null) null else this.getGunData(var10000)
      }
   }

   public fun getGunData(passenger: Entity?, weaponIndex: Int): GunData? {
      return this.getGunData(this.getSeatIndex(passenger), weaponIndex)
   }

   public fun getGunData(passenger: Entity?): GunData? {
      return this.getGunData(passenger, this.getSelectedWeapon(this.getSeatIndex(passenger)))
   }

   public fun getGunData(name: String): GunData? {
      var var10000: GunData = this.getGunDataMap().get(name)
      if (var10000 == null) {
         var10000 = AircraftStoreWeapons.INSTANCE.data(this, name)
      }

      return var10000
   }

   public open fun usesGroundVehicleWeaponScheme(): Boolean {
      return this.computed().getHudType() == "@Land"
   }

   public fun getWeaponIds(seatIndex: Int): List<String> {
      val var10000: AircraftStoreWeapons = AircraftStoreWeapons.INSTANCE
      val var10003: SeatInfo = this.getSeat(seatIndex)
      if (var10003 != null) {
         val var2: java.util.List = var10003.weapons()
         if (var2 != null) {
            return var10000.ids(this, seatIndex, var2)
         }
      }

      return var10000.ids(this, seatIndex, CollectionsKt.emptyList())
   }

   public fun getGunName(seatIndex: Int): String? {
      if (seatIndex < 0) {
         return null
      } else if (this.getSeat(seatIndex) == null) {
         return null
      } else {
         val weaponIndex: Int = this.getSelectedWeapon(seatIndex)
         if (weaponIndex < 0) {
            return null
         } else {
            return if (weaponIndex >= this.getWeaponIds(seatIndex).size()) null else this.getGunName(seatIndex, weaponIndex)
         }
      }
   }

   public fun getGunName(seatIndex: Int, weaponIndex: Int): String? {
      return CollectionsKt.getOrNull(this.getWeaponIds(seatIndex), weaponIndex) as java.lang.String
   }

   public fun modifyGunData(seatIndex: Int, weaponIndex: Int, consumer: Consumer<GunData>) {
      this.modifyGunData(this.getGunName(seatIndex, weaponIndex), consumer)
   }

   public fun modifyGunData(seatIndex: Int, consumer: Consumer<GunData>) {
      this.modifyGunData(this.getGunName(seatIndex), consumer)
   }

   public fun modifyGunData(name: String?, consumer: Consumer<GunData>) {
      if (name != null) {
         if (!AircraftGunPodGroups.INSTANCE.isAlias(name)) {
            if (!this.vehicleWeaponRuntime.modifyLive(name, consumer)) {
               val var9: java.util.Map = MapsKt.toMutableMap(this.getGunDataMap())
               val var10000: GunData = this.getGunData(name)
               if (var10000 != null) {
                  val var11: GunData = var10000.copy()
                  var11.vehicleWeaponIdentity = name
                  consumer.accept(var11)
                  var11.save()
                  var9.put(name, var11)
                  this.setGunDataMap(var9)
               }
            }
         } else {
            val map: java.lang.Iterable
            for (Object element$iv : map) {
               this.modifyGunData(`element$iv` as java.lang.String, consumer)
            }
         }
      }
   }

   public open fun vehicleReloadTransitionPolicy(): ReloadTransitionPolicy {
      return ReloadTransitionPolicy.LEGACY
   }

   protected open fun initialPassengerReloadProgressPercent(): Int {
      return 0
   }

   protected open fun armsGunsOnFirstBoarding(): Boolean {
      return AircraftRoundConsolidation.isAircraft(this)
   }

   private fun initOBB() {
      val defaults: DefaultVehicleData = this.data().getDefault().copy()
      var var10000: VehicleEntity = this
      val var2: java.util.Collection = defaults.getObb()
      val var10001: Any
      if (var2.isEmpty()) {
         label14: {
            val var5: AircraftTerrainContact = defaults.getAircraftTerrainContact()
            if (var5 != null) {
               var6 = var5.collisionObbs()
               if (var6 != null) {
                  break label14
               }
            }

            var6 = defaults.getObb()
         }

         var10001 = var6
         var10000 = this
      } else {
         var10001 = var2
      }

      var10000.setObb(CollectionsKt.toList(var10001 as java.lang.Iterable))
   }

   public open fun onSyncedDataUpdated(dataValues: MutableList<DataValue<*>>) {
      super.onSyncedDataUpdated(dataValues)
      var overrideChanged: Boolean = false
      var poseChanged: Boolean = false
      var flightChanged: Boolean = false
      var actionChanged: Boolean = false
      var modulesChanged: Boolean = false
      var `$this$any$iv`: Int = 0

      for (int $i$f$any = dataValues.size(); index < $i$f$any; index++) {
         val var9: Int = (dataValues.get(`$this$any$iv`) as DataValue).id()
         if (var9 == OVERRIDE.getId()) {
            overrideChanged = true
         } else if (var9 == VEHICLE_POSE_SNAPSHOT.getId()) {
            poseChanged = true
         } else if (var9 == VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT.getId()) {
            flightChanged = true
         } else if (var9 == VEHICLE_ACTION_SNAPSHOT.getId()) {
            actionChanged = true
         } else if (var9 == MODULE_STATE_SNAPSHOT.getId()) {
            modulesChanged = true
         }
      }

      if (overrideChanged) {
         this.invalidateVehicleData()
      }

      if (this.level().isClientSide) {
         if (modulesChanged) {
            this.vehicleModuleStateService.invalidateClientSnapshot()
         }

         if (poseChanged) {
            this.consumeSyncedVehiclePose()
         }

         if (flightChanged) {
            this.vehicleFlightController.consumeClient(this.entityData.get(VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT) as java.lang.String)
         }

         if (actionChanged) {
            this.vehicleActionController.consumeClient(this.entityData.get(VEHICLE_ACTION_SNAPSHOT) as java.lang.String)
         }
      }

      if (!overrideChanged && !poseChanged) {
         val var13: java.lang.Iterable = dataValues
         var var10000: Boolean
         if (dataValues is java.util.Collection && (dataValues as java.util.Collection).isEmpty()) {
            var10000 = false
         } else {
            label93: {
               for (Object element$iv : $this$any$iv) {
                  if ((`element$iv` as DataValue).id() == SYNCHED_GEAR_ROT.getId()) {
                     var10000 = true
                     break label93
                  }
               }

               var10000 = false
            }
         }

         if (!var10000) {
            return
         }
      }

      this.refreshPhysicalCollisionBounds()
   }

   public open fun onSyncedDataUpdated(dataAccessor: EntityDataAccessor<*>) {
      super.onSyncedDataUpdated(dataAccessor)
      if (dataAccessor == OVERRIDE) {
         this.invalidateVehicleData()
      }

      if (dataAccessor == OVERRIDE || dataAccessor == SYNCHED_GEAR_ROT) {
         this.refreshPhysicalCollisionBounds()
      }
   }

   public fun processInput(keys: Short) {
      this.setVehicleInputBits(keys)
      this.setLeftInputDown((keys and 1) > 0)
      this.setRightInputDown((keys and 2) > 0)
      this.setForwardInputDown((keys and 4) > 0)
      this.setBackInputDown((keys and 8) > 0)
      this.setUpInputDown((keys and 16) > 0)
      this.setDownInputDown((keys and 32) > 0)
      this.setDecoyInputDown((keys and 64) > 0)
      this.setFireInputDown((keys and 128) > 0)
      this.setSprintInputDown((keys and 256) > 0)
      if (!this.level().isClientSide) {
         val var2: FixedWingFlightStrategyProvider = this as? FixedWingFlightStrategyProvider
         if ((this as? FixedWingFlightStrategyProvider) != null) {
            val var3: FixedWingFlightStrategy = var2.createFixedWingFlightStrategy(this)
            if (var3 != null) {
               var3.observePilotThrottleInput(this, this.currentFixedWingThrottleAxis())
            }
         }
      }
   }

   private fun currentFixedWingThrottleAxis(): Double {
      return if (this.backInputDown()) -1.0 else (if (this.forwardInputDown()) 1.0 else 0.0)
   }

   @JvmStatic
   fun `forwardInputDown$delegate`(var0: VehicleEntity): Any {
      return FORWARD_INPUT_DOWN
   }

   @JvmStatic
   fun `backInputDown$delegate`(var0: VehicleEntity): Any {
      return BACK_INPUT_DOWN
   }

   @JvmStatic
   fun `leftInputDown$delegate`(var0: VehicleEntity): Any {
      return LEFT_INPUT_DOWN
   }

   @JvmStatic
   fun `rightInputDown$delegate`(var0: VehicleEntity): Any {
      return RIGHT_INPUT_DOWN
   }

   @JvmStatic
   fun `upInputDown$delegate`(var0: VehicleEntity): Any {
      return UP_INPUT_DOWN
   }

   @JvmStatic
   fun `downInputDown$delegate`(var0: VehicleEntity): Any {
      return DOWN_INPUT_DOWN
   }

   @JvmStatic
   fun `fireInputDown$delegate`(var0: VehicleEntity): Any {
      return FIRE_INPUT_DOWN
   }

   @JvmStatic
   fun `decoyInputDown$delegate`(var0: VehicleEntity): Any {
      return DECOY_INPUT_DOWN
   }

   @JvmStatic
   fun `sprintInputDown$delegate`(var0: VehicleEntity): Any {
      return SPRINT_INPUT_DOWN
   }

   public fun mouseInput(x: Double, y: Double) {
      if (!java.lang.Double.isInfinite(x) && !java.lang.Double.isNaN(x) && !java.lang.Double.isInfinite(y) && !java.lang.Double.isNaN(y)) {
         val finiteX: Float = x.toFloat()
         val finiteY: Float = y.toFloat()
         if (!java.lang.Float.isInfinite(finiteX)
            && !java.lang.Float.isNaN(finiteX)
            && !java.lang.Float.isInfinite(y.toFloat())
            && !java.lang.Float.isNaN(y.toFloat())) {
            this.setMouseMoveSpeedX(finiteX)
            this.setMouseMoveSpeedY(finiteY)
         }
      }
   }

   public fun acceptVehicleMouseInput(controller: Player, x: Double, y: Double) {
      if (controller.getVehicle() === this && this.getFirstPassenger() === controller) {
         if (!java.lang.Double.isInfinite(x) && !java.lang.Double.isNaN(x) && !java.lang.Double.isInfinite(y) && !java.lang.Double.isNaN(y)) {
            if (this.usesPilotIntentSteering()) {
               if (!this.isFixedWingFlightVehicle()) {
                  this.setMouseMoveSpeedX(0.0F)
                  this.setMouseMoveSpeedY(0.0F)
               }
            } else if (HelicopterPilotInputPolicy.weaponCapturesFlightMouse(
               this.usesRotorCoupledHelicopterControls(), this.vehicleAimController.capturesMouseInput(controller)
            )) {
               this.setMouseMoveSpeedX(0.0F)
               this.setMouseMoveSpeedY(0.0F)
            } else {
               this.mouseInput(x, y)
            }
         }
      }
   }

   @JvmOverloads
   public fun acceptFixedWingPilotIntent(
      controller: Player,
      controlEpoch: Long,
      sequence: Long,
      worldX: Double,
      worldY: Double,
      worldZ: Double,
      manualMask: Int,
      centerAim: Boolean,
      screenRollInput: Float? = null,
      firstPerson: Boolean = false,
      inversionRequested: Boolean = false
   ): Boolean {
      label18:
      if (!this.level().isClientSide && this.usesPilotIntentSteering()) {
         val var18: VehicleFlightStrategy = this.resolveVehicleFlightStrategy()
         return (var18 as? PilotIntentFlightStrategy) != null
            && (var18 as? PilotIntentFlightStrategy)
               .acceptIntent(
                  this, controller, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, screenRollInput, firstPerson, inversionRequested
               )
      } else {
         return false
      }
   }

   public fun getFixedWingPilotIntentState(controller: Player): FixedWingPilotIntentSnapshot? {
      label18:
      if (!this.level().isClientSide && this.usesPilotIntentSteering()) {
         val var3: VehicleFlightStrategy = this.resolveVehicleFlightStrategy()
         return if ((var3 as? PilotIntentFlightStrategy) == null) null else (var3 as? PilotIntentFlightStrategy).intentSnapshot(this, controller)
      } else {
         return null
      }
   }

   public open fun usesPilotIntentSteering(): Boolean {
      return this.isFixedWingFlightVehicle()
   }

   public open fun vehicleAimProxy(channel: VehicleAimChannel): VehicleAimProxy? {
      return null
   }

   private fun clearFixedWingPilotControls() {
      if (this.isFixedWingFlightVehicle()) {
         val var1: FixedWingFlightStrategy = (this as FixedWingFlightStrategyProvider).createFixedWingFlightStrategy(this)
         if (var1 != null) {
            var1.clearPilotControls()
         }
      }
   }

   @JvmStatic
   fun `getMouseMoveSpeedX$delegate`(var0: VehicleEntity): Any {
      return MOUSE_SPEED_X
   }

   @JvmStatic
   fun `getMouseMoveSpeedY$delegate`(var0: VehicleEntity): Any {
      return MOUSE_SPEED_Y
   }

   public fun getItems(): NonNullList<ItemStack> {
      return this.inventoryEnergyService.items()
   }

   protected fun resizeItems() {
      this.inventoryEnergyService.resizeItems()
   }

   public open fun getContainerSize(): Int {
      return this.computed().getVehicleContainerType().getSize()
   }

   public fun getItem(slot: Int): ItemStack {
      return this.inventoryEnergyService.getItem(slot)
   }

   public fun removeItem(slot: Int, pAmount: Int): ItemStack {
      return this.inventoryEnergyService.removeItem(slot, pAmount)
   }

   public fun setItem(slot: Int, pStack: ItemStack) {
      this.inventoryEnergyService.setItem(slot, pStack)
   }

   public open fun setChanged() {
      this.inventoryEnergyService.publishChanged()
   }

   internal fun publishVehicleInventorySnapshot(snapshot: CompoundTag) {
      if (!this.level().isClientSide) {
         MinecraftUtil.sendPacketToTrackingThis(this, ClientVehicleItemMessage(this.getId(), snapshot as Tag))
      }
   }

   public fun clearContent() {
      this.inventoryEnergyService.clear()
   }

   public fun hasContainer(): Boolean {
      return this.getContainerSize() > 0
   }

   public open fun canPlaceItem(slot: Int, stack: ItemStack): Boolean {
      return this.inventoryEnergyService.canPlaceItem(slot, stack)
   }

   public fun canTakeItem(slot: Int): Boolean {
      return this.inventoryEnergyService.canTakeItem(slot)
   }

   public open fun remove(reason: RemovalReason) {
      this.clearFlightPilotControls()
      if (!this.level().isClientSide) {
         VehicleReloadAudio.cancel$default(this, null, "vehicle_removed", 2, null)
      }

      if (!this.level().isClientSide && reason != RemovalReason.DISCARDED && reason != RemovalReason.UNLOADED_WITH_PLAYER) {
         this.inventoryEnergyService.dropContentsOnRemoval()
      }

      this.getAcceptedHelicopterAtgmCameraRays().clear()
      if (this.level().isClientSide) {
         val var10000: VehicleSeatPoseResolver = VehicleSeatPoseResolver.INSTANCE
         var var10001: UUID = this.uuid
         var10000.invalidateVehicle(var10001)
         val var2: VehicleCameraResolver = VehicleCameraResolver.INSTANCE
         var10001 = this.uuid
         var2.invalidateVehicle(var10001)
      }

      this.vehicleFlightController.close()
      this.setVehiclePoseAbsolutePending(null)
      this.getVehicleChassisPresentationTimeline().clear()
      this.vehicleAimController.clearClientPresentation$superbwarfare()
      this.setAimPresentationControllerEpochInitialized(false)
      this.setAimPresentationTurretControllerUuid(null)
      this.setAimPresentationStationControllerUuid(null)
      this.invalidateChassisPresentationCache()
      super.remove(reason)
   }

   public open fun openCustomInventoryScreen(player: Player) {
      if (player is ServerPlayer) {
         this.openMenu(player)
      }
   }

   public fun hasMenu(): Boolean {
      return this.computed().getVehicleContainerType().hasMenu()
   }

   public open fun openMenu(player: Player) {
      if (player is ServerPlayer) {
         NetworkHooks.openScreen(
            player as ServerPlayer,
            (SimpleMenuProvider(VehicleEntity::openMenu$lambda$6, Component.translatable(this.getType().getDescriptionId()) as Component)) as MenuProvider,
            VehicleEntity::openMenu$lambda$7
         )
      }
   }

   public open fun createMenu(pContainerId: Int, pPlayerInventory: Inventory, pPlayer: Player): AbstractContainerMenu? {
      if (!pPlayer.isSpectator() && this.hasMenu()) {
         val type: VehicleContainerType = this.computed().getVehicleContainerType()
         if (!type.hasMenu()) {
            return null
         } else {
            var var10000: AbstractContainerMenu
            switch (VehicleEntity.WhenMappings.$EnumSwitchMapping$0[type.ordinal()]) {
               case 1:
                  var10000 = MiniVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId())
                  break
               case 2:
                  var10000 = SmallVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId())
                  break
               case 3:
                  var10000 = MediumVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId())
                  break
               case 4:
                  var10000 = LargeVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId())
                  break
               case 5:
                  var10000 = HugeVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId())
                  break
               default:
                  var10000 = null
            }

            return var10000
         }
      } else {
         return null
      }
   }

   private fun generatePassengersList(): MutableList<Entity?> {
      val var1: Int = this.getMaxPassengers()
      val var2: ArrayList = ArrayList(var1)

      for (int var3 = 0; var3 < var1; var3++) {
         var2.add(null)
      }

      return var2
   }

   protected fun initSeatData(targetSize: Int) {
      this.seatingStateOwner.ensureSize(targetSize, VehicleEntity::initSeatData$lambda$9)
      this.passengers = ImmutableList.copyOf(CollectionsKt.filterNotNull(this.getPassengerSlots()))
   }

   protected fun checkSeatsSize() {
      val targetSize: Int = this.computed().seats().size()
      if (targetSize != this.getPassengerSlots().size()) {
         this.initSeatData(targetSize)
      }
   }

   public fun getOrderedPassengers(): MutableList<Entity?> {
      this.checkSeatsSize()
      return this.getPassengerSlots()
   }

   protected open fun addPassenger(pPassenger: Entity) {
      if (pPassenger.getVehicle() != this) {
         throw IllegalStateException("Use x.startRiding(y), not y.addPassenger(x)".toString())
      } else {
         this.checkSeatsSize()
         val index: Int = this.seatingStateOwner.insert(pPassenger, this.entityIndexOverride)
         if (index < 0) {
            pPassenger.stopRiding()
         } else {
            pPassenger.getPersistentData().putInt("SBWSeatIndex", index)
            if (index == 0) {
               this.clearFlightPilotControls()
            }

            this.passengers = ImmutableList.copyOf(this.getPassengerSlots().stream().filter(VehicleEntity::addPassenger$lambda$12).toList())
            this.vehicleAimController.onControlContextChanged(pPassenger)
            this.gameEvent(GameEvent.ENTITY_MOUNT, pPassenger)
            this.applyInitialPassengerReloadProgress(pPassenger)
            this.setChanged()
         }
      }
   }

   private fun applyInitialPassengerReloadProgress(passenger: Entity) {
      if (!this.level().isClientSide && !this.getInitialPassengerReloadProgressApplied()) {
         if (passenger is Player && passenger !is FakePlayer) {
            if (this.armsGunsOnFirstBoarding()) {
               this.setInitialPassengerReloadProgressApplied(true)

               for (java.lang.String weaponName : CollectionsKt.toList(this.getGunDataMap().keySet())) {
                  this.modifyGunData(var6, VehicleEntity::applyInitialPassengerReloadProgress$lambda$13)
               }

               this.setChanged()
            } else {
               val progressPercent: Int = this.initialPassengerReloadProgressPercent()
               if (progressPercent > 0) {
                  this.setInitialPassengerReloadProgressApplied(true)

                  for (java.lang.String weaponName : CollectionsKt.toList(this.getGunDataMap().keySet())) {
                     this.modifyGunData(weaponName, VehicleEntity::applyInitialPassengerReloadProgress$lambda$14)
                  }

                  this.setChanged()
               }
            }
         }
      }
   }

   protected open fun removePassenger(pPassenger: Entity) {
      if (pPassenger.getVehicle() === this) {
         throw IllegalStateException("Use x.stopRiding(y), not y.removePassenger(x)".toString())
      } else {
         this.checkSeatsSize()
         val index: Int = this.getSeatIndex(pPassenger)
         if (index == 0) {
            this.clearFlightPilotControls()
         }

         if (!this.level().isClientSide) {
            val var10001: UUID = pPassenger.getUUID()
            VehicleReloadAudio.detachListener(this, var10001, "passenger_dismounted")
         }

         this.getAcceptedHelicopterAtgmCameraRays().entrySet().removeIf(VehicleEntity::removePassenger$lambda$17)
         if (this.level().isClientSide) {
            val var10000: VehicleSeatPoseResolver = VehicleSeatPoseResolver.INSTANCE
            val var6: UUID = pPassenger.getUUID()
            var10000.invalidatePassenger(var6)
         }

         if (this.level().isClientSide) {
            val var5: VehicleCameraResolver = VehicleCameraResolver.INSTANCE
            val var7: UUID = pPassenger.getUUID()
            var5.invalidateController(var7)
         }

         this.seatingStateOwner.remove(pPassenger)
         this.passengers = ImmutableList.copyOf(this.getPassengerSlots().stream().filter(VehicleEntity::removePassenger$lambda$19).toList())
         this.vehicleAimController.onPassengerRemoved(pPassenger)
         pPassenger.boardingCooldown = 60
         this.gameEvent(GameEvent.ENTITY_DISMOUNT, pPassenger)
      }
   }

   public fun data(): VehicleData {
      return this.vehicleData
   }

   public fun computed(): DefaultVehicleData {
      val var10000: DefaultVehicleData
      if (!this.isInitialized) {
         var10000 = VehicleData.getDefault(this.getType())
      } else {
         var10000 = this.vehicleData.compute()
      }

      return var10000
   }

   private fun invalidateVehicleData() {
      this.vehicleData.update()
      this.setVehicleAimProfileDataOwner(null)
      this.getVehicleAimProfileCache().clear()
      this.vehicleWeaponRuntime.invalidateConfiguration()
   }

   public open fun getStepHeight(): Float {
      return this.computed().getUpStep()
   }

   public open fun getFirstPassenger(): Entity? {
      this.checkSeatsSize()
      return this.seatingStateOwner.first()
   }

   public fun getNthEntity(index: Int): Entity? {
      this.checkSeatsSize()
      return this.seatingStateOwner.at(index)
   }

   public fun changeSeat(entity: Entity, index: Int): Boolean {
      if (index >= 0 && index < this.getMaxPassengers()) {
         this.checkSeatsSize()
         if (this.seatingStateOwner.at(index) != null) {
            return false
         } else {
            val previousIndex: Int = this.seatingStateOwner.indexOf(entity)
            if (previousIndex < 0) {
               return false
            } else {
               this.getAcceptedHelicopterAtgmCameraRays().entrySet().removeIf(VehicleEntity::changeSeat$lambda$21)
               if (!this.seatingStateOwner.move(entity, index)) {
                  return false
               } else {
                  if (!this.level().isClientSide) {
                     VehicleDismountServer.invalidateDismountGesture(entity)
                  }

                  if (previousIndex == 0 || index == 0) {
                     this.clearFlightPilotControls()
                  }

                  entity.getPersistentData().putInt("SBWSeatIndex", index)
                  this.vehicleAimController.onControlContextChanged(entity)
                  val level: Level = this.level()
                  if (level is ServerLevel) {
                     val `$this$forEach$iv`: java.lang.Iterable
                     for (Object element$iv : $this$forEach$iv) {
                        val p: ServerPlayer = `element$iv` as ServerPlayer
                        p.connection.send((ClientboundSetPassengersPacket(this)) as Packet)
                     }
                  }

                  return true
               }
            }
         }
      } else {
         return false
      }
   }

   public fun getSeatIndex(entity: Entity?): Int {
      this.checkSeatsSize()
      return this.seatingStateOwner.indexOf(entity)
   }

   public fun getTagSeatIndex(entity: Entity): Int {
      return entity.getPersistentData().getInt("SBWSeatIndex")
   }

   private fun interpolatedFlightAttitude(tickDelta: Float): Angles {
      return this.flightAttitudeCache.sample(this.yRotO, this.xRotO, this.prevRoll, this.getYRot(), this.getXRot(), this.roll, tickDelta)
   }

   public open fun usesStampedFlightPresentation(): Boolean {
      return false
   }

   public fun stampedFlightPresentationTime(partialTicks: Float): Double? {
      if (this.usesStampedFlightPresentation()
         && !java.lang.Float.isInfinite(partialTicks)
         && !java.lang.Float.isNaN(partialTicks)
         && (!this.level().isClientSide || this.getVehicleChassisPresentationTimeline().getDepth() != 0)) {
         val sample: VehicleChassisPresentation = this.resolveChassisPresentation(partialTicks)
         val var3: java.lang.Double = sample.getPresentationServerTick()
         val it: Double = var3.doubleValue()
         return if (!java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it) && sample.getMode() != VehicleChassisPresentation.Mode.LEGACY)
            var3
            else
            null
      } else {
         return null
      }
   }

   private fun hasStampedFlightBody(): Boolean {
      return this.usesStampedFlightPresentation() && this.level().isClientSide && this.getVehicleChassisPresentationTimeline().getDepth() > 0
   }

   public fun getRoll(tickDelta: Float): Float {
      return if (this.hasStampedFlightBody())
         this.getVehiclePoseSnapshot(tickDelta).getBaseRollDegrees()
         else
         (if (this.isFixedWingFlightVehicle()) this.interpolatedFlightAttitude(tickDelta).getRoll() else Mth.rotLerp(tickDelta, this.prevRoll, this.roll))
   }

   public fun getYaw(tickDelta: Float): Float {
      return if (this.hasStampedFlightBody())
         this.getVehiclePoseSnapshot(tickDelta).getChassisYawDegrees()
         else
         (if (this.isFixedWingFlightVehicle()) this.interpolatedFlightAttitude(tickDelta).getYaw() else Mth.lerp(tickDelta, this.yRotO, this.getYRot()))
   }

   public open fun getPitch(tickDelta: Float): Float {
      return if (this.hasStampedFlightBody())
         this.getVehiclePoseSnapshot(tickDelta).getBasePitchDegrees()
         else
         (if (this.isFixedWingFlightVehicle()) this.interpolatedFlightAttitude(tickDelta).getPitch() else Mth.lerp(tickDelta, this.xRotO, this.getXRot()))
   }

   public fun setZRot(rot: Float) {
      this.setRoll(rot)
   }

   public fun turretTurnSound(diffX: Float, diffY: Float, pitch: Float) {
      if (this !is MortarEntity) {
         if (!this.level().isClientSide || !authoredTurretAudio.test(this)) {
            if (this.level().isClientSide && (Math.abs(diffY) > 0.5 || Math.abs(diffX) > 0.5)) {
               this.level()
                  .playLocalSound(
                     this.getX(),
                     this.getY() + this.getBbHeight().toDouble() * 0.5,
                     this.getZ(),
                     ModSounds.TURRET_TURN.get() as SoundEvent,
                     this.getSoundSource(),
                     java.lang.Math.min.toFloat()(0.15 * java.lang.Math.max.toDouble()(Mth.abs(diffX), Mth.abs(diffY)), 0.75),
                     this.random.nextFloat() * 0.05F + pitch,
                     false
                  )
            }
         }
      }
   }

   public fun shouldSendHitParticles(): Boolean {
      return this.computed().getSendHitParticles()
   }

   public fun isLightlyArmored(): Boolean {
      return this.computed().getLightlyArmored()
   }

   public open fun hasArmorHitboxes(): Boolean {
      return false
   }

   public fun isRemoteWeaponStation(): Boolean {
      return this.computed().getRemoteWeaponStation()
   }

   public open fun shouldSendHitSounds(): Boolean {
      return true
   }

   protected open fun defineSynchedData() {
      val `$this$defineSynchedData_u24lambda_u2430`: SynchedEntityData = this.entityData
      this.entityData.define(OVERRIDE, "")
      `$this$defineSynchedData_u24lambda_u2430`.define(HEALTH, this.getMaxHealth())
      `$this$defineSynchedData_u24lambda_u2430`.define(LAST_ATTACKER_UUID, "undefined")
      `$this$defineSynchedData_u24lambda_u2430`.define(LAST_DRIVER_UUID, "undefined")
      var var3: Int = 16
      val var4: EntityDataAccessor = DOG_TAG_ICON
      var var6: ArrayList = ArrayList(16)

      for (int var7 = 0; var7 < var3; var7++) {
         val var12: Byte = 16
         val var13: ArrayList = ArrayList(16)

         for (int var14 = 0; var14 < var12; var14++) {
            var13.add(java.lang.Short.valueOf((short)-1))
         }

         var6.add(var13)
      }

      `$this$defineSynchedData_u24lambda_u2430`.define(var4, var6)
      `$this$defineSynchedData_u24lambda_u2430`.define(GUN_DATA_MAP, MapsKt.emptyMap())
      `$this$defineSynchedData_u24lambda_u2430`.define(AI_TURRET_TARGET_UUID, "undefined")
      `$this$defineSynchedData_u24lambda_u2430`.define(AI_PASSENGER_WEAPON_TARGET_UUID, "undefined")
      `$this$defineSynchedData_u24lambda_u2430`.define(DELTA_ROT, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(MOUSE_SPEED_X, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(MOUSE_SPEED_Y, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(TURRET_HEALTH, this.getTurretMaxHealth())
      `$this$defineSynchedData_u24lambda_u2430`.define(L_WHEEL_HEALTH, this.getWheelMaxHealth())
      `$this$defineSynchedData_u24lambda_u2430`.define(R_WHEEL_HEALTH, this.getWheelMaxHealth())
      `$this$defineSynchedData_u24lambda_u2430`.define(MAIN_ENGINE_HEALTH, this.getEngineMaxHealth())
      `$this$defineSynchedData_u24lambda_u2430`.define(SUB_ENGINE_HEALTH, this.getEngineMaxHealth())
      `$this$defineSynchedData_u24lambda_u2430`.define(TURRET_DAMAGED, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(L_WHEEL_DAMAGED, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(R_WHEEL_DAMAGED, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(MAIN_ENGINE_DAMAGED, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(SUB_ENGINE_DAMAGED, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(CANNON_RECOIL_TIME, 0)
      `$this$defineSynchedData_u24lambda_u2430`.define(CANNON_RECOIL_FORCE, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(POWER, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(YAW_WHILE_SHOOT, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(SERVER_YAW, this.getYRot())
      `$this$defineSynchedData_u24lambda_u2430`.define(SERVER_PITCH, this.getXRot())
      `$this$defineSynchedData_u24lambda_u2430`.define(VEHICLE_POSE_SNAPSHOT, "")
      `$this$defineSynchedData_u24lambda_u2430`.define(VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT, "")
      `$this$defineSynchedData_u24lambda_u2430`.define(WEAPON_SCHEDULER_SNAPSHOT, "")
      `$this$defineSynchedData_u24lambda_u2430`.define(VEHICLE_AIM_SNAPSHOT, "")
      `$this$defineSynchedData_u24lambda_u2430`.define(VEHICLE_ACTION_SNAPSHOT, "")
      `$this$defineSynchedData_u24lambda_u2430`.define(MODULE_STATE_SNAPSHOT, "")
      `$this$defineSynchedData_u24lambda_u2430`.define(DECOY_READY, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(AIRCRAFT_COUNTERMEASURE_LEVELS, 0)
      `$this$defineSynchedData_u24lambda_u2430`.define(AIRCRAFT_COUNTERMEASURE_TIMERS, 0)
      `$this$defineSynchedData_u24lambda_u2430`.define(SYNCHED_GEAR_ROT, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(GEAR_UP, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(FORWARD_INPUT_DOWN, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(BACK_INPUT_DOWN, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(LEFT_INPUT_DOWN, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(RIGHT_INPUT_DOWN, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(UP_INPUT_DOWN, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(DOWN_INPUT_DOWN, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(FIRE_INPUT_DOWN, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(DECOY_INPUT_DOWN, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(SPRINT_INPUT_DOWN, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(PLANE_BREAK, 0.0F)
      var var10001: EntityDataAccessor = SELECTED_WEAPON
      var3 = this.getMaxPassengers()
      var6 = ArrayList(var3)

      for (int var25 = 0; var25 < var3; var25++) {
         var6.add(0)
      }

      `$this$defineSynchedData_u24lambda_u2430`.define(var10001, var6)
      var10001 = SECONDARY_WEAPON
      var3 = this.getMaxPassengers()
      var6 = ArrayList(var3)

      for (int var26 = 0; var26 < var3; var26++) {
         var6.add(-1)
      }

      `$this$defineSynchedData_u24lambda_u2430`.define(var10001, var6)
      `$this$defineSynchedData_u24lambda_u2430`.define(ENERGY, 0)
      `$this$defineSynchedData_u24lambda_u2430`.define(SYNCHED_PROPELLER_ROT, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(HORN_VOLUME, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(LASER_LENGTH, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(LASER_SCALE, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(LASER_SCALE_O, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(CHARGE_PROGRESS, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(IS_WRECK, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(AIRCRAFT_WRECK_START, -1L)
      `$this$defineSynchedData_u24lambda_u2430`.define(AIRCRAFT_WRECK_MOTION_X, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(AIRCRAFT_WRECK_MOTION_Y, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(AIRCRAFT_WRECK_MOTION_Z, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(AIRCRAFT_WRECK_WINGS, -1)
      `$this$defineSynchedData_u24lambda_u2430`.define(AIRCRAFT_WRECK_IMPACT_TIME, -1L)
      `$this$defineSynchedData_u24lambda_u2430`.define(SYMPATHETIC_DETONATED, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(TURRET_BURNED, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(HOVER_MODE, false)
      `$this$defineSynchedData_u24lambda_u2430`.define(TURRET_BURN_TIMER, 0)
      `$this$defineSynchedData_u24lambda_u2430`.define(SYNCHED_WING_SWEEP, 0.0F)
      `$this$defineSynchedData_u24lambda_u2430`.define(WING_SWEEP_SWEPT, false)
   }

   public fun isOperationalPowerLimited(): Boolean {
      return false
   }

   public fun hasOperationalPower(amount: Int): Boolean {
      return true
   }

   public fun consumeOperationalPower(amount: Int) {
      if (amount > 0 && this.level() is ServerLevel) {
         this.consumeOperationalPowerOnServer(amount)
      }
   }

   protected open fun consumeOperationalPowerOnServer(amount: Int) {
   }

   public fun consumeEnergy(amount: Int) {
      this.inventoryEnergyService.consumeEnergy(amount)
   }

   protected fun canConsume(amount: Int): Boolean {
      return this.inventoryEnergyService.canConsume(amount)
   }

   public fun getEnergyStorage(): IEnergyStorage? {
      return this.inventoryEnergyService.getEnergyStorage()
   }

   public fun hasEnergyStorage(): Boolean {
      return this.inventoryEnergyService.hasEnergyStorage()
   }

   public open fun canShoot(living: LivingEntity?): Boolean {
      val gunData: GunData = this.getGunData(this.getSeatIndex(living as Entity))
      return gunData != null && gunData.canShoot(this.getAmmoSupplier())
   }

   public fun vehicleWeaponRpm(living: LivingEntity?): Int {
      val data: GunData = this.getGunData(this.getSeatIndex(living as Entity))
      return if (data != null && data.get(GunProp.RPM).intValue() > 0) data.get(GunProp.RPM).intValue() else 60
   }

   public fun vehicleWeaponRpm(seatIndex: Int): Int {
      val data: GunData = this.getGunData(seatIndex)
      return if (data != null && data.get(GunProp.RPM).intValue() > 0) data.get(GunProp.RPM).intValue() else 60
   }

   public fun vehicleWeaponRpm(weaponName: String): Int {
      val var10000: GunData = this.getGunData(weaponName)
      if (var10000 == null) {
         throw VehicleEntityKt.unknownVehicleWeapon("${ForgeRegistries.ENTITY_TYPES.getKey(this.getType())} (entity ${this.getId()})", weaponName)
      } else {
         return var10000.get(GunProp.RPM).intValue()
      }
   }

   public fun hasScheduledWeapon(controller: LivingEntity?): Boolean {
      return controller != null && this.weaponScheduler.hasSchedule(controller)
   }

   public fun updateScheduledWeaponTrigger(controller: LivingEntity?, held: Boolean, targetEntityUuid: UUID?, targetPos: Vec3?): Boolean {
      if (controller == null) {
         VehicleWeaponShotDiagnostics.recordBoundary(this, null, "<selected>", VehicleWeaponShotDiagnostics.Boundary.INPUT, "NO_CONTROLLER")
         return false
      } else {
         return this.weaponScheduler.updateTrigger(controller, held, targetEntityUuid, targetPos)
      }
   }

   public fun updateSecondaryWeaponTrigger(controller: LivingEntity?, held: Boolean): Boolean {
      if (controller == null) {
         VehicleWeaponShotDiagnostics.recordBoundary(this, null, "<secondary>", VehicleWeaponShotDiagnostics.Boundary.INPUT, "NO_CONTROLLER")
         return false
      } else if (controller.getVehicle() === this && !this.level().isClientSide) {
         val seatIndex: Int = this.getSeatIndex(controller as Entity)
         if (!this.isSecondaryWeaponContextValid(controller, seatIndex, this.secondaryWeaponContextToken(seatIndex))) {
            this.weaponScheduler.updateSecondaryTrigger(controller, false)
            return false
         } else {
            return this.weaponScheduler.updateSecondaryTrigger(controller, held)
         }
      } else {
         VehicleWeaponShotDiagnostics.recordBoundary(this, controller, "<secondary>", VehicleWeaponShotDiagnostics.Boundary.INPUT, "NOT_MOUNTED_OR_CLIENT")
         return false
      }
   }

   public fun getWeaponScheduleSnapshot(seatIndex: Int, weaponIndex: Int): VehicleWeaponScheduleSnapshot? {
      if (!this.level().isClientSide) {
         return this.weaponScheduler.snapshot(seatIndex, weaponIndex)
      } else {
         val var10000: VehicleWeaponScheduler = this.weaponScheduler
         val var10001: Any = this.entityData.get(WEAPON_SCHEDULER_SNAPSHOT)
         return var10000.clientSnapshot(var10001 as java.lang.String, seatIndex, weaponIndex)
      }
   }

   public fun isWeaponTriggerHeldForAim(seatIndex: Int, weaponIndex: Int): Boolean {
      val var3: Boolean
      if (this.level().isClientSide) {
         val var10000: VehicleWeaponScheduleSnapshot = this.getWeaponScheduleSnapshot(seatIndex, weaponIndex)
         var3 = var10000 != null && var10000.getTriggerHeld()
      } else {
         var3 = this.weaponScheduler.holdsCurrentWeapon(seatIndex, weaponIndex)
      }

      return var3
   }

   public fun effectiveVehicleWeaponSpread(weaponName: String, data: GunData): Double {
      val baseSpread: Double = data.get(GunProp.SPREAD).doubleValue()
      val group: java.lang.String = data.get(GunProp.SIMULTANEOUS_FIRE_GROUP)
      val multiplier: Double = data.get(GunProp.SIMULTANEOUS_FIRE_SPREAD_MULTIPLIER).doubleValue()
      if (!StringsKt.isBlank(group) && !(multiplier <= 1.0)) {
         val `$this$any$iv`: java.util.Map = this.getGunDataMap()
         var var10000: Boolean
         if (`$this$any$iv`.isEmpty()) {
            var10000 = false
         } else {
            val var11: java.util.Iterator = `$this$any$iv`.entrySet().iterator()

            while (true) {
               if (!var11.hasNext()) {
                  var10000 = false
                  break
               }

               val `element$iv`: Entry = var11.next() as Entry
               val otherName: java.lang.String = `element$iv`.getKey() as java.lang.String
               val otherData: GunData = `element$iv`.getValue() as GunData
               if (!(otherName == weaponName)
                  && otherData.get(GunProp.SIMULTANEOUS_FIRE_GROUP) == group
                  && this.weaponScheduler.isWeaponTriggerActive(otherName)
                  && (otherData.canShoot(this.getAmmoSupplier()) || this.weaponScheduler.firedWeaponThisTick(otherName))) {
                  var10000 = true
                  break
               }
            }
         }

         return if (var10000) baseSpread * multiplier else baseSpread
      } else {
         return baseSpread
      }
   }

   public fun publishWeaponScheduleSnapshots(payload: String) {
      this.publishTextSnapshot(WEAPON_SCHEDULER_SNAPSHOT, "vehicle_weapon_scheduler_snapshot", payload)
   }

   public fun getWeaponHeat(living: LivingEntity?): Int {
      val var10000: GunData = this.getGunData(this.getSeatIndex(living as Entity))
      return if (var10000 == null) 0 else Math.round.toInt()(var10000.heat.get())
   }

   public fun getWeaponHeat(seatIndex: Int): Int {
      val var10000: GunData = this.getGunData(seatIndex)
      return if (var10000 == null) 0 else Math.round.toInt()(var10000.heat.get())
   }

   public fun getWeaponHeat(weaponName: String): Int {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null) 0 else Math.round.toInt()(var10000.heat.get())
   }

   public fun getWeaponHeat(seatIndex: Int, weaponIndex: Int): Int {
      val var10000: GunData = this.getGunData(seatIndex, weaponIndex)
      return if (var10000 == null) 0 else Math.round.toInt()(var10000.heat.get())
   }

   public fun getShootAnimationTimer(weaponName: String): Int {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null) 0 else var10000.shootAnimationTimer.get()
   }

   public fun getShootAnimationTimer(seatIndex: Int, weaponIndex: Int): Int {
      val var10000: GunData = this.getGunData(seatIndex, weaponIndex)
      return if (var10000 == null) 0 else var10000.shootAnimationTimer.get()
   }

   public open fun vehicleShoot(living: LivingEntity?, weaponName: String) {
      if (!this.isVehicleActionFireAllowed()) {
         this.reportVehicleShotResult(living, weaponName, ShotResult.Companion.rejected(ShotRejectionReason.ACTION_BLOCKED, weaponName))
      } else {
         this.vehicleShootResult(living, weaponName)
      }
   }

   public fun isVehicleActionFireAllowed(): Boolean {
      return this.vehicleActionController.allowsFire() && this.areVehicleWeaponModulesOperational()
   }

   protected open fun areVehicleWeaponModulesOperational(): Boolean {
      return true
   }

   private fun reportVehicleShotResult(living: LivingEntity?, weaponName: String?, result: ShotResult): ShotResult {
      if (!result.isAccepted()) {
         switch (VehicleEntity.WhenMappings.$EnumSwitchMapping$1[result.getReason().ordinal()]) {
            case 1:
               var var5: java.lang.String = weaponName
               if (weaponName == null) {
                  var5 = result.getWeaponName()
               }

               VehicleWeaponShotDiagnostics.recordBoundary(this, living, var5, VehicleWeaponShotDiagnostics.Boundary.SELECTION, "NO_GUN_DATA_OR_SLOT")
               break
            case 2:
               var var4: java.lang.String = weaponName
               if (weaponName == null) {
                  var4 = result.getWeaponName()
               }

               VehicleWeaponShotDiagnostics.recordBoundary(this, living, var4, VehicleWeaponShotDiagnostics.Boundary.INPUT, "NOT_SERVER")
               break
            case 3:
               var var10002: java.lang.String = weaponName
               if (weaponName == null) {
                  var10002 = result.getWeaponName()
               }

               VehicleWeaponShotDiagnostics.recordBoundary(this, living, var10002, VehicleWeaponShotDiagnostics.Boundary.INPUT, "ACTION_BLOCKED")
            default:
         }
      }

      var var6: java.lang.String = weaponName
      if (weaponName == null) {
         var6 = result.getWeaponName()
      }

      VehicleWeaponShotDiagnostics.record(this, living, var6, result)
      return result
   }

   public open fun vehicleShootResult(living: LivingEntity?, weaponName: String): ShotResult {
      return this.reportVehicleShotResult(
         living, weaponName, this.vehicleWeaponRuntime.fire(living, weaponName, null, null, VehicleEntity::vehicleShootResult$lambda$32)
      )
   }

   public open fun vehicleShootResult(living: LivingEntity?, weaponName: String, targetEntityUuid: UUID?, targetPos: Vec3?): ShotResult {
      return this.reportVehicleShotResult(
         living, weaponName, this.vehicleWeaponRuntime.fire(living, weaponName, targetEntityUuid, targetPos, VehicleEntity::vehicleShootResult$lambda$33)
      )
   }

   public open fun vehicleShoot(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?) {
      if (!this.isVehicleActionFireAllowed()) {
         this.reportVehicleShotResult(
            living, null, ShotResult.Companion.rejected$default(ShotResult.Companion, ShotRejectionReason.ACTION_BLOCKED, null, 2, null)
         )
      } else {
         this.vehicleShootResult(living, uuid, targetPos)
      }
   }

   public open fun vehicleShootResult(living: LivingEntity?, uuid: UUID?, targetPos: Vec3?): ShotResult {
      val result: ShotResult = this.vehicleWeaponRuntime.fire(living, null, uuid, targetPos, VehicleEntity::vehicleShootResult$lambda$34)
      return this.reportVehicleShotResult(living, result.getWeaponName(), result)
   }

   protected fun permitsVehicleShotAttempt(living: LivingEntity?): Boolean {
      return living == null || this.weaponScheduler.permitsDirectAttempt(living)
   }

   public open fun afterShoot(gunData: GunData?, shootVec: Vec3) {
      if (gunData != null) {
         val recoilTime: Int = gunData.get(GunProp.RECOIL_TIME).intValue()
         if (recoilTime > 0) {
            if (recoilTime > this.getCannonRecoilTime()) {
               this.setCannonRecoilTime(recoilTime)
            }

            val var10000: Vec3 = this.getViewVector(1.0F)
            val angle: Float = Mth.wrapDegrees.toFloat()(-VehicleVecUtils.getYRotFromVector(var10000) + VehicleVecUtils.getYRotFromVector(shootVec))
            val vo: Vec3 = Vec3(0.0, 0.0, 1.0)
            val v3: Vec3 = vo.yRot(this.getYawWhileShoot() * (java.lang.Math.PI / 180.0).toFloat())
               .scale(0.3 * this.getCannonRecoilForce().toDouble() * (double)(this.getCannonRecoilTime() / recoilTime))
               .add(vo.yRot(angle * (java.lang.Math.PI / 180.0).toFloat()).scale(gunData.get(GunProp.RECOIL_FORCE).floatValue().toDouble()))
            val var10001: Double = -VehicleVecUtils.getYRotFromVector(vo)
            this.setYawWhileShoot(Mth.wrapDegrees.toFloat()(var10001 + VehicleVecUtils.getYRotFromVector(v3)))
            this.setCannonRecoilForce(v3.length().toFloat())
            gunData.shakePlayers(this)
         }
      }
   }

   public fun playShootSound3p(living: LivingEntity?, weaponName: String) {
      this.gunAudioService.play(living, weaponName)
   }

   public fun playShootSound3p(living: LivingEntity?, seatIndex: Int) {
      this.gunAudioService.play(living, seatIndex)
   }

   public fun playShootSound3p(living: LivingEntity?, gunData: GunData?, pos: Vec3?) {
      this.gunAudioService.play(living, gunData, pos)
   }

   public fun getWeaponIndex(seatIndex: Int): Int {
      return this.getSelectedWeapon(seatIndex)
   }

   public fun hasWeapon(): Boolean {
      return this.computed()
         .seats()
         .stream()
         .filter(VehicleEntity::hasWeapon$lambda$36)
         .flatMap(VehicleEntity::hasWeapon$lambda$38)
         .filter(VehicleEntity::hasWeapon$lambda$40)
         .anyMatch(VehicleEntity::hasWeapon$lambda$42)
   }

   public fun hasWeapon(seatIndex: Int): Boolean {
      if (seatIndex >= 0 && seatIndex < this.getMaxPassengers()) {
         return this.getGunData(seatIndex) != null
      } else {
         return false
      }
   }

   public fun setWeaponIndex(seatIndex: Int, selectedWeaponIndex: Int) {
      this.setWeaponSlotIndex(seatIndex, VehicleWeaponSlot.PRIMARY, selectedWeaponIndex)
   }

   public fun setWeaponSlotIndex(seatIndex: Int, slot: VehicleWeaponSlot, targetWeaponIndex: Int): Boolean {
      return this.vehicleWeaponRuntime.setWeaponSlotIndex(seatIndex, slot, targetWeaponIndex)
   }

   public fun cycleWeaponSlot(seatIndex: Int, slot: VehicleWeaponSlot, delta: Int = 1): Boolean {
      return this.vehicleWeaponRuntime.cycleWeaponSlot(seatIndex, slot, delta)
   }

   public fun changeWeapon(seatIndex: Int, value: Int, isScroll: Boolean) {
      if (seatIndex >= 0 && seatIndex < this.getMaxPassengers()) {
         val candidates: java.util.List = this.vehicleWeaponRuntime.validWeaponIndices(seatIndex)
         if (!candidates.isEmpty()) {
            if (!isScroll) {
               val var9: Int = this.vehicleWeaponRuntime.resolvedPrimaryIndex(seatIndex, candidates)
               val var11: Int = VehicleWeaponRuntimeKt.weaponForSelectionKey(candidates, value)
               if (var11 != null) {
                  val var10: Int = var11
                  if (var10 != var9) {
                     val var12: GunData = this.getGunData(seatIndex, var10)
                     if (var12 != null) {
                        if (this.setWeaponSlotIndex(seatIndex, VehicleWeaponSlot.PRIMARY, var10)) {
                           val sound: SoundEvent = var12.get(GunProp.SOUND_INFO).getChange()
                           if (sound != null) {
                              this.level().playSound(null, this, sound, this.getSoundSource(), 1.0F, 1.0F)
                           }
                        }
                     }
                  }
               }
            } else if (this.cycleWeaponSlot(seatIndex, VehicleWeaponSlot.PRIMARY, value)) {
               val var10000: GunData = this.getGunData(seatIndex, this.getSelectedWeapon(seatIndex))
               if (var10000 != null) {
                  val typeIndex: SoundEvent = var10000.get(GunProp.SOUND_INFO).getChange()
                  if (typeIndex != null) {
                     this.level().playSound(null, this, typeIndex, this.getSoundSource(), 1.0F, 1.0F)
                  }
               }
            }
         }
      }
   }

   public fun selectionKeyWeaponIndex(seatIndex: Int, key: Int): Int? {
      return if (seatIndex >= 0 && seatIndex < this.getMaxPassengers())
         VehicleWeaponRuntimeKt.weaponForSelectionKey(this.vehicleWeaponRuntime.validWeaponIndices(seatIndex), key)
         else
         null
   }

   internal fun withdrawWeaponOnSelectionChange(seatIndex: Int, weaponIndex: Int) {
      if (weaponIndex >= 0) {
         var var10000: java.lang.String = this.getGunName(seatIndex, weaponIndex)
         if (var10000 != null) {
            if (!this.selectedOnAnotherSeat(seatIndex, var10000)) {
               var10000 = this.getGunName(seatIndex, weaponIndex)
               if (var10000 != null) {
                  VehicleReloadAudio.cancel(this, var10000, "weapon_slot_changed")
               }

               this.modifyGunData(seatIndex, weaponIndex, VehicleEntity::withdrawWeaponOnSelectionChange$lambda$44)
            }
         }
      }
   }

   private fun selectedOnAnotherSeat(seatIndex: Int, weaponName: String): Boolean {
      var seat: Int = 0

      for (int var4 = this.getMaxPassengers(); seat < var4; seat++) {
         if (seat != seatIndex && this.getNthEntity(seat) != null) {
            if (this.getGunName(seat) == weaponName) {
               return true
            }

            val var10000: Int = this.getSecondaryWeaponIndex(seat)
            if (var10000 != null) {
               if (this.getGunName(seat, var10000) == weaponName) {
                  return true
               }
            }
         }
      }

      return false
   }

   internal fun notifyWeaponContextChanged(seatIndex: Int, previousWeaponIndex: Int, selectedWeaponIndex: Int) {
      val var10000: Entity = this.getNthEntity(seatIndex)
      if (var10000 != null) {
         this.vehicleAimController.onWeaponContextChanged(var10000, seatIndex, previousWeaponIndex, selectedWeaponIndex)
      }
   }

   protected open fun readAdditionalSaveData(compound: CompoundTag) {
      this.invalidateVehicleData()
      this.setOverride(compound.getString("Override"))
      val state: CompoundTag = compound.getCompound("WeaponState")
      val newMap: java.util.Map = LinkedHashMap()

      for (java.lang.String key : state.getAllKeys()) {
         val selectedWeaponTag: CompoundTag = state.getCompound(list).copy()
         selectedWeaponTag.putString("id", "superbwarfare:vehicle_gun")
         selectedWeaponTag.putInt("Count", 1)
         val var10000: GunData.Companion = GunData.Companion
         val var10001: ItemStack = ItemStack.of(selectedWeaponTag)
         val secondaryWeaponTag: GunData = GunData.Companion.from$default(var10000, var10001, null, 2, null)
         secondaryWeaponTag.vehicleWeaponIdentity = list
         newMap.put(list, secondaryWeaponTag)
      }

      this.setGunDataMap(newMap)
      this.setHealth(if (compound.contains("Health")) compound.getFloat("Health") else this.getMaxHealth())
      this.setTurretHealth(VehicleComponentHealthPersistenceKt.componentHealthOrDefault(compound, "TurretHealth", "TurretDamaged", this.getTurretMaxHealth()))
      this.setLeftWheelHealth(
         VehicleComponentHealthPersistenceKt.componentHealthOrDefault(compound, "LeftWheelHealth", "LeftWheelDamaged", this.getWheelMaxHealth())
      )
      this.setRightWheelHealth(
         VehicleComponentHealthPersistenceKt.componentHealthOrDefault(compound, "RightWheelHealth", "RightWheelDamaged", this.getWheelMaxHealth())
      )
      this.setMainEngineHealth(
         VehicleComponentHealthPersistenceKt.componentHealthOrDefault(compound, "MainEngineHealth", "MainEngineDamaged", this.getEngineMaxHealth())
      )
      this.setSubEngineHealth(
         VehicleComponentHealthPersistenceKt.componentHealthOrDefault(compound, "SubEngineHealth", "SubEngineDamaged", this.getEngineMaxHealth())
      )
      this.setTurretDamaged(compound.getBoolean("TurretDamaged"))
      this.setLeftWheelDamaged(compound.getBoolean("LeftWheelDamaged"))
      this.setRightWheelDamaged(compound.getBoolean("RightWheelDamaged"))
      this.setMainEngineDamaged(compound.getBoolean("MainEngineDamaged"))
      this.setSubEngineDamaged(compound.getBoolean("SubEngineDamaged"))
      this.vehicleModuleStateService.readAdditionalSaveData(compound)
      AircraftDamageSections.enforceTailMount(this, "load")
      this.vehicleActionController.readAdditionalSaveData(compound)
      this.setInitialPassengerReloadProgressApplied(compound.getBoolean("InitialPassengerReloadProgressApplied"))
      this.setPower(compound.getFloat("Power"))
      this.setDecoyReady(compound.getBoolean("DecoyReady"))
      this.aircraftCountermeasures.load(compound)
      this.setSynchedGearRot(compound.getFloat("GearRot"))
      this.setGearUp(compound.getBoolean("GearUp"))
      val var28: java.lang.Float = compound.getFloat("WingSweep")
      val var30: Float = var28.floatValue()
      var var26: Boolean = !java.lang.Float.isInfinite(var30) && !java.lang.Float.isNaN(var30) && 0.0F <= var30 && var30 <= 1.0F
      this.setSynchedWingSweep(if ((if (var26) var28 else null) != null) if (var26) var28 else null else 0.0F)
      this.setWingSweepSwept(compound.getBoolean("WingSweepSwept"))
      this.wingSweep = this.getSynchedWingSweep()
      this.wingSweepO = this.getSynchedWingSweep()
      this.setSynchedPropellerRot(compound.getFloat("PropellerRot"))
      this.setChargeProgress(compound.getFloat("ChargeProgress"))
      this.setLastAttackerUUID(compound.getString("LastAttacker"))
      this.setLastDriverUUID(compound.getString("LastDriver"))
      val var27: Tag = compound.get("DogTagIcon")
      val var29: java.util.List = ArrayList()
      if (var27 is ListTag) {
         for (Object element$iv : var31) {
            val var49: Tag = secondary as Tag
            val it: java.util.List = ArrayList()
            if (var49 is IntArrayTag) {
               val var67: IntArray = (var49 as IntArrayTag).getAsIntArray()
               val `destination$iv$iv`: java.util.Collection = ArrayList(var67.length)

               val var13: IntArray
               for (int item$iv$iv : var13) {
                  `destination$iv$iv`.add((short)`item$iv$iv`)
               }

               it.addAll(`destination$iv$iv` as java.util.List)
            }

            var29.add(it)
         }
      }

      this.setDogTagIcon(var29)
      this.setServerYaw(compound.getFloat("ServerYaw"))
      this.setServerPitch(compound.getFloat("ServerPitch"))
      this.setWreck(compound.getBoolean("IsWreck"))
      this.setAircraftWreckStart(if (compound.contains("AircraftWreckStart")) RangesKt.coerceAtLeast(compound.getLong("AircraftWreckStart"), -1L) else -1L)
      var var34: java.lang.Float = compound.getFloat("AircraftWreckMotionX")
      var var39: Float = var34.floatValue()
      var26 = !java.lang.Float.isInfinite(var39) && !java.lang.Float.isNaN(var39) && java.lang.Math.abs(var39) < 100.0F
      this.setAircraftWreckMotionX(if ((if (var26) var34 else null) != null) if (var26) var34 else null else 0.0F)
      var34 = compound.getFloat("AircraftWreckMotionY")
      var39 = var34.floatValue()
      var26 = !java.lang.Float.isInfinite(var39) && !java.lang.Float.isNaN(var39) && java.lang.Math.abs(var39) < 100.0F
      this.setAircraftWreckMotionY(if ((if (var26) var34 else null) != null) if (var26) var34 else null else 0.0F)
      var34 = compound.getFloat("AircraftWreckMotionZ")
      var39 = var34.floatValue()
      var26 = !java.lang.Float.isInfinite(var39) && !java.lang.Float.isNaN(var39) && java.lang.Math.abs(var39) < 100.0F
      this.setAircraftWreckMotionZ(if ((if (var26) var34 else null) != null) if (var26) var34 else null else 0.0F)
      this.setAircraftWreckWings(if (compound.contains("AircraftWreckWings")) RangesKt.coerceIn(compound.getInt("AircraftWreckWings"), -1, 3) else -1)
      this.setAircraftWreckImpactTime(
         if (compound.contains("AircraftWreckImpactTime")) RangesKt.coerceAtLeast(compound.getLong("AircraftWreckImpactTime"), -1L) else -1L
      )
      this.aircraftWreckBounces = RangesKt.coerceIn(compound.getInt("AircraftWreckBounces"), 0, 3)
      this.setSympatheticDetonated(compound.getBoolean("SympatheticDetonated"))
      this.setTurretBurned(compound.getBoolean("TurretBurned"))
      this.setTurretBurnTimer(compound.getInt("TurretBurnTimer"))
      val var32: Tag = compound.get("SelectedWeapon")
      val var37: IntArray = if (var32 is IntArrayTag) (var32 as IntArrayTag).getAsIntArray() else new int[this.getMaxPassengers()]
      val var42: Int = this.getMaxPassengers()
      val var47: ArrayList = ArrayList(var42)

      for (int var50 = 0; var50 < var42; var50++) {
         val var63: Int = ArraysKt.getOrNull(var37, var50)
         var47.add(Integer.valueOf((var63 ?: -1).toInt()))
      }

      this.setSelectedWeapon(var47)
      val var43: Tag = compound.get("SecondaryWeapon")
      val var64: IntArray
      if (var43 is IntArrayTag) {
         var64 = (var43 as IntArrayTag).getAsIntArray()
      } else {
         var var51: Int = 0
         val var54: Int = this.getMaxPassengers()

         val var56: IntArray
         for (var56 = new int[var54]; var51 < var54; var51++) {
            var56[var51] = -1
         }

         var64 = var56
      }

      val var48: IntArray = var64
      val var52: Int = this.getMaxPassengers()
      val var55: ArrayList = ArrayList(var52)

      for (int var57 = 0; var57 < var52; var57++) {
         val var65: Int = ArraysKt.getOrNull(var48, var57)
         var55.add(Integer.valueOf((var65 ?: -1).toInt()))
      }

      this.setSecondaryWeapon(var55)
      this.inventoryEnergyService.readEnergy(compound.get("Energy"))
      this.resizeItems()
      if (compound.contains("Inventory")) {
         this.getInventory().deserializeNBT(compound.getCompound("Inventory"))
      } else {
         val var53: NonNullList = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY)
         ContainerHelper.loadAllItems(compound, var53)
         val var66: VehicleContainerHandler = this.getInventory()
         var66.setItems(var53)
      }
   }

   public open fun addAdditionalSaveData(compound: CompoundTag) {
      this.checkSeatsSize()
      compound.putFloat("Health", this.getHealth())
      val overrideString: java.lang.String = this.getOverride()
      if (!StringsKt.isBlank(overrideString)) {
         compound.putString("Override", overrideString)
      }

      compound.putString("LastAttacker", this.getLastAttackerUUID())
      compound.putString("LastDriver", this.getLastDriverUUID())
      val listTag: ListTag = ListTag()

      val tag: java.lang.Iterable
      for (Object element$iv : tag) {
         val `$this$map$iv`: ShortArray = CollectionsKt.toShortArray(data as java.util.List)
         val `destination$iv$iv`: java.util.Collection = ArrayList(`$this$map$iv`.length)

         for (short item$iv$iv : $this$map$iv) {
            `destination$iv$iv`.add(Integer.valueOf(`item$iv$iv`))
         }

         listTag.add(IntArrayTag(`destination$iv$iv` as java.util.List))
      }

      compound.put("DogTagIcon", listTag as Tag)
      val var23: CompoundTag = CompoundTag()

      for (Entry kv : this.getGunDataMap().entrySet()) {
         val var10000: GunData.Companion = GunData.Companion
         val var10001: ItemStack = (var25.getValue() as GunData).stack.copy()
         val var26: GunData = GunData.Companion.from$default(var10000, var10001, null, 2, null)
         var26.backupAmmoCount.reset()
         var26.save()
         val var27: CompoundTag = var26.stack.save(CompoundTag())
         var27.remove("id")
         var27.remove("count")
         if (!var27.isEmpty()) {
            var23.put(var25.getKey() as java.lang.String, var27 as Tag)
         }
      }

      if (!var23.isEmpty()) {
         compound.put("WeaponState", var23 as Tag)
      }

      compound.putFloat("TurretHealth", this.getTurretHealth())
      compound.putFloat("LeftWheelHealth", this.getLeftWheelHealth())
      compound.putFloat("RightWheelHealth", this.getRightWheelHealth())
      compound.putFloat("MainEngineHealth", this.getMainEngineHealth())
      compound.putFloat("SubEngineHealth", this.getSubEngineHealth())
      compound.putBoolean("TurretDamaged", this.getTurretDamaged())
      compound.putBoolean("LeftWheelDamaged", this.getLeftWheelDamaged())
      compound.putBoolean("RightWheelDamaged", this.getRightWheelDamaged())
      compound.putBoolean("MainEngineDamaged", this.getMainEngineDamaged())
      compound.putBoolean("SubEngineDamaged", this.getSubEngineDamaged())
      this.vehicleModuleStateService.writeAdditionalSaveData(compound)
      this.vehicleActionController.writeAdditionalSaveData(compound)
      if (this.getInitialPassengerReloadProgressApplied() || this.initialPassengerReloadProgressPercent() > 0 || this.armsGunsOnFirstBoarding()) {
         compound.putBoolean("InitialPassengerReloadProgressApplied", this.getInitialPassengerReloadProgressApplied())
      }

      compound.putFloat("Power", this.getPower())
      compound.putBoolean("DecoyReady", this.getDecoyReady())
      this.aircraftCountermeasures.save(compound)
      compound.putFloat("GearRot", this.getSynchedGearRot())
      compound.putBoolean("GearUp", this.getGearUp())
      compound.putFloat("WingSweep", this.getSynchedWingSweep())
      compound.putBoolean("WingSweepSwept", this.getWingSweepSwept())
      compound.putFloat("PropellerRot", this.getSynchedPropellerRot())
      compound.putFloat("ChargeProgress", this.getChargeProgress())
      compound.putFloat("ServerYaw", this.getServerYaw())
      compound.putFloat("ServerPitch", this.getServerPitch())
      if (this.getMaxPassengers() > 0) {
         compound.putIntArray("SelectedWeapon", this.getSelectedWeapon())
         compound.putIntArray("SecondaryWeapon", this.getSecondaryWeapon())
      }

      this.inventoryEnergyService.writeEnergy(compound)
      compound.putBoolean("IsWreck", this.isWreck())
      compound.putLong("AircraftWreckStart", this.getAircraftWreckStart())
      compound.putFloat("AircraftWreckMotionX", this.getAircraftWreckMotionX())
      compound.putFloat("AircraftWreckMotionY", this.getAircraftWreckMotionY())
      compound.putFloat("AircraftWreckMotionZ", this.getAircraftWreckMotionZ())
      compound.putInt("AircraftWreckWings", this.getAircraftWreckWings())
      compound.putLong("AircraftWreckImpactTime", this.getAircraftWreckImpactTime())
      compound.putInt("AircraftWreckBounces", this.aircraftWreckBounces)
      compound.putBoolean("SympatheticDetonated", this.getSympatheticDetonated())
      compound.putBoolean("TurretBurned", this.getTurretBurned())
      compound.putInt("TurretBurnTimer", this.getTurretBurnTimer())
      this.resizeItems()
      compound.put("Inventory", this.getInventory().serializeNBT() as Tag)
   }

   private fun recoverVehicleItem(player: Player): InteractionResult? {
      val var10000: ItemStack = VehicleItemLifecycleProviders.createFromEntity(this)
      if (var10000 == null) {
         return null
      } else if (this.level().isClientSide) {
         return InteractionResult.sidedSuccess(true)
      } else if (!var10000.isEmpty() && var10000.getCount() == 1) {
         val delivery: ItemStack = var10000.copy()
         val inserted: Boolean = player.addItem(delivery)
         if ((!inserted || !delivery.isEmpty()) && (if (!delivery.isEmpty()) player.drop(delivery, false) == null else !inserted)) {
            return InteractionResult.PASS
         } else {
            this.remove(RemovalReason.DISCARDED)
            this.discard()
            return InteractionResult.SUCCESS
         }
      } else {
         return InteractionResult.PASS
      }
   }

   private fun holdsExternalWrenchTool(player: Player): Boolean {
      var var10000: ResourceLocation = BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem())
      if (var10000.getNamespace() == "berts_vehicle_pack" && var10000.getPath() == "wrench") {
         return true
      } else {
         var10000 = BuiltInRegistries.ITEM.getKey(player.getOffhandItem().getItem())
         return var10000.getNamespace() == "berts_vehicle_pack" && var10000.getPath() == "wrench"
      }
   }

   public open fun interact(player: Player, hand: InteractionHand): InteractionResult {
      if (player.getVehicle() === this) {
         return InteractionResult.PASS
      } else if (this.holdsExternalWrenchTool(player)) {
         return InteractionResult.PASS
      } else {
         val stack: ItemStack = player.getMainHandItem()
         if (player.isShiftKeyDown() && stack.is(ModItems.DOG_TAG.get() as Item)) {
            val var10001: DogTagItem.Companion = DogTagItem.Companion
            val var20: Array<Any> = var10001.getColors(stack) as Array<Any>
            val var23: java.util.Collection = ArrayList(var20.length)

            for (Object item$iv$iv : var20) {
               var23.add(ArraysKt.toList(`item$iv$iv` as ShortArray))
            }

            this.setDogTagIcon(CollectionsKt.toList(var23 as java.util.List))
            return InteractionResult.SUCCESS
         } else if (stack.getItem() is NameTagItem && stack.hasCustomHoverName()) {
            this.setCustomName(stack.getHoverName())
            stack.shrink(1)
            val var27: InteractionResult = InteractionResult.sidedSuccess(this.level().isClientSide())
            return var27
         } else if (this.hasMenu() && player.isShiftKeyDown() && !stack.is(ModTags.Items.TOOLS_CROWBAR)) {
            this.openMenu(player)
            val var26: InteractionResult = InteractionResult.sidedSuccess(player.level().isClientSide)
            return var26
         } else if (stack.is(ModItems.VEHICLE_DAMAGE_ANALYZER.get() as Item)) {
            if (!this.level().isClientSide) {
               if (this.damageDebugResultReceiver != null) {
                  this.damageDebugResultReceiver = null
                  player.displayClientMessage(
                     Component.translatable("des.superbwarfare.vehicle_damage_analyzer.unbind", new Object[]{this.getDisplayName()}) as Component, true
                  )
               } else {
                  this.damageDebugResultReceiver = player
                  player.displayClientMessage(
                     Component.translatable("des.superbwarfare.vehicle_damage_analyzer.bind", new Object[]{this.getDisplayName()}) as Component, true
                  )
               }
            }

            return InteractionResult.SUCCESS
         } else if (player.isShiftKeyDown() && stack.is(ModTags.Items.TOOLS_CROWBAR) && this.getPassengers().isEmpty()) {
            if (this.isWreck()) {
               return InteractionResult.PASS
            } else {
               val var16: InteractionResult = this.recoverVehicleItem(player)
               if (var16 != null) {
                  return var16
               } else {
                  for (ItemStack item : this.getRetrieveItems()) {
                     ItemHandlerHelper.giveItemToPlayer(player, var21)
                  }

                  this.remove(RemovalReason.DISCARDED)
                  this.discard()
                  return InteractionResult.SUCCESS
               }
            }
         } else {
            if (!player.isShiftKeyDown() && this.getMaxPassengers() > 0) {
               if (VehicleConfig.SAME_TEAM_ENTER_VEHICLE.get() as java.lang.Boolean) {
                  for (Entity passenger : this.getPassengers()) {
                     if (passenger.getTeam() != null) {
                        val var10000: TDMSavedData.Companion = TDMSavedData.Companion
                        if (var10000.enabledTDM(passenger) || passenger.getTeam() != player.getTeam()) {
                           return InteractionResult.PASS
                        }
                     }
                  }

                  if (this.getLastDriver() != null && !SeekTool.IN_SAME_TEAM.test(player, this.getLastDriver())) {
                     val var24: Entity = this.getLastDriver()
                     if ((if (var24 != null) var24.getTeam() else null) != null) {
                        return InteractionResult.PASS
                     }
                  }
               }

               if (this.isWreck()) {
                  return InteractionResult.PASS
               }

               if (this.getFirstPassenger() == null) {
                  if (player is FakePlayer) {
                     return InteractionResult.PASS
                  }

                  VehicleVecUtils.INSTANCE.setDriverAngle(this, player)
                  player.setSprinting(false)
                  if (player.level() is ServerLevel) {
                     return if (player.startRiding(this)) InteractionResult.CONSUME else InteractionResult.PASS
                  }

                  return InteractionResult.SUCCESS
               }

               if (this.getFirstPassenger() !is Player) {
                  if (player is FakePlayer) {
                     return InteractionResult.PASS
                  }

                  val var25: Entity = this.getFirstPassenger()
                  var25.stopRiding()
                  VehicleVecUtils.INSTANCE.setDriverAngle(this, player)
                  player.setSprinting(false)
                  if (player.level() is ServerLevel) {
                     return if (player.startRiding(this)) InteractionResult.CONSUME else InteractionResult.PASS
                  }

                  return InteractionResult.SUCCESS
               }

               if (this.canAddPassenger(player as Entity)) {
                  if (player is FakePlayer) {
                     return InteractionResult.PASS
                  }

                  player.setSprinting(false)
                  if (player.level() is ServerLevel) {
                     return if (player.startRiding(this)) InteractionResult.CONSUME else InteractionResult.PASS
                  }

                  return InteractionResult.SUCCESS
               }
            }

            return InteractionResult.PASS
         }
      }
   }

   public fun acceptsDamageSource(source: DamageSource): Boolean {
      return this.vehicleDamageLifecycleService.acceptsSource(source)
   }

   public open fun hurt(source: DamageSource, amount: Float): Boolean {
      return this.vehicleDamageLifecycleService.hurt(source, amount)
   }

   public fun applyResolvedDamage(request: ResolvedVehicleDamageRequest): ResolvedVehicleDamageResult {
      return this.vehicleDamageLifecycleService.applyResolved(request)
   }

   public open fun getDamageModifier(): DamageModifier {
      val var10000: DamageModifier = this.data().damageModifier()
      return var10000
   }

   public fun computeVehicleDamageAfterModifiers(source: DamageSource, amount: Float): Float {
      return this.vehicleDamageLifecycleService.computeAfterModifiers(source, amount)
   }

   public fun getSourceAngle(source: DamageSource, multiplier: Float): Float {
      return VehicleVecUtils.INSTANCE.getDamageSourceAngle(this, source, multiplier)
   }

   public fun heal(pHealAmount: Float) {
      if (this.level() is ServerLevel && this.getHealth() > 0.0F) {
         this.setHealth(this.getHealth() + pHealAmount)
      }
   }

   public fun onHurt(pHealAmount: Float, attacker: Entity?, send: Boolean) {
      if (this.level() is ServerLevel) {
         val holder: Holder = Holder.direct(ModSounds.INDICATION_VEHICLE.get())
         if (pHealAmount > 0.0F && send) {
            this.repairCoolDown = this.maxRepairCoolDown()

            for (Entity entity : this.getPassengers()) {
               if (entity is ServerPlayer) {
                  (entity as ServerPlayer)
                     .connection
                     .send(
                        (
                           ClientboundSoundPacket(
                              holder,
                              SoundSource.PLAYERS,
                              (entity as ServerPlayer).getX(),
                              (entity as ServerPlayer).getEyeY(),
                              (entity as ServerPlayer).getZ(),
                              0.25F + 4.75F * pHealAmount / this.getMaxHealth(),
                              this.random.nextFloat() * 0.1F + 0.6F,
                              (entity as ServerPlayer).level().random.nextLong()
                           )
                        ) as Packet
                     )
               }
            }
         }

         this.setHealth(this.getHealth() - Math.min(pHealAmount, this.getMaxHealth() + 1.toFloat()))
      }
   }

   public fun sendHitFeedback(source: DamageSource, amount: Float, killed: Boolean) {
      if (this.level() is ServerLevel && this !is DroneEntity && amount > 0.0F) {
         val players: LinkedHashSet = LinkedHashSet()
         sendHitFeedback$collect(players, source.getEntity(), 0)
         if (players.isEmpty()) {
            sendHitFeedback$collect(players, source.getDirectEntity(), 0)
         }

         if (!players.isEmpty() && HIT_FEEDBACK_LOG) {
            val var10000: Logger = Mod.LOGGER
            val var10002: java.lang.String = this.getType().getDescriptionId()
            val var10003: java.lang.Float = amount
            val var10004: java.lang.String = if (killed) "kill" else "hit"
            val var10005: java.lang.String = source.getMsgId()
            val holder: java.lang.Iterable = players
            val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(players, 10))

            for (Object item$iv$iv : holder) {
               `destination$iv$iv`.add((`item$iv$iv` as ServerPlayer).getGameProfile().getName())
            }

            var10000.info("Vehicle hit feedback: {} took {} ({}) from {} -> {}", var10002, var10003, var10004, var10005, `destination$iv$iv` as java.util.List)
         }

         val var21: Holder = Holder.direct(ModSounds.INDICATION_VEHICLE.get())
         var var23: java.util.Iterator = players.iterator()
         val var22: java.util.Iterator = var23

         while (var22.hasNext()) {
            var23 = (java.util.Iterator)var22.next()
            val player: ServerPlayer = var23 as ServerPlayer
            if ((var23 as ServerPlayer).getVehicle() != this) {
               player.connection
                  .send(
                     (
                        ClientboundSoundPacket(
                           var21,
                           SoundSource.PLAYERS,
                           player.getX(),
                           player.getEyeY(),
                           player.getZ(),
                           0.25F + RangesKt.coerceAtMost(2.75F * amount / this.getMaxHealth(), 2.75F),
                           this.random.nextFloat() * 0.1F + 0.9F,
                           player.level().random.nextLong()
                        )
                     ) as Packet
                  )
               MinecraftUtil.sendPacket(player as Player, ClientIndicatorMessage(if (killed) 2 else 0, if (killed) 8 else 5))
            }
         }
      }
   }

   public fun getMaxHealth(): Float {
      return this.computed().getMaxHealth()
   }

   public open fun getTurretMaxHealth(): Float {
      return 50.0F
   }

   public open fun getWheelMaxHealth(): Float {
      return 50.0F
   }

   public open fun getEngineMaxHealth(): Float {
      return 50.0F
   }

   public open fun lavaHurt() {
      if (this.tickCount % 10 == 0) {
         val var10001: DamageSource = this.damageSources().lava()
         this.hurt(var10001, 4.0F)
      }
   }

   public open fun makeStuckInBlock(pState: BlockState, pMotionMultiplier: Vec3) {
   }

   @ParametersAreNonnullByDefault
   protected open fun playStepSound(pPos: BlockPos, pState: BlockState) {
      this.playSound(ModSounds.WHEEL_VEHICLE_STEP.get() as SoundEvent, (float)(this.getDeltaMovement().length() * 0.1), this.random.nextFloat() * 0.15F + 1.05F)
   }

   public open fun canBeCollidedWith(): Boolean {
      return !this.usesAircraftTerrainContact() && this.enableAABB()
   }

   public open fun isPickable(): Boolean {
      return !this.isRemoved()
   }

   public open fun skipAttackInteraction(attacker: Entity): Boolean {
      return this.hasPassenger(attacker) || super.skipAttackInteraction(attacker)
   }

   protected open fun canAddPassenger(pPassenger: Entity): Boolean {
      return this.getPassengers().size() < this.getMaxPassengers()
   }

   public open fun maxRepairCoolDown(): Int {
      return this.computed().getRepairCooldown()
   }

   public fun repairAmount(): Float {
      return this.computed().getRepairAmount()
   }

   @Deprecated(message = "Binary compatibility trampoline; use beforeVehicleTick()/afterVehicleTick() hooks")
   public open fun baseTick() {
      this.beforeVehicleTick()
      val computed: DefaultVehicleData = this.vehicleTickPipeline.beforeVanillaLifecycle()
      super.baseTick()
      this.vehicleTickPipeline.afterVanillaLifecycle(computed)
      this.afterVehicleTick()
   }

   public open fun updateFluidHeightAndDoFluidPushing(shouldUpdate: Predicate<FluidState>) {
      if (this.level().isClientSide || !this.clearOfAllSections()) {
         super.updateFluidHeightAndDoFluidPushing(shouldUpdate)
      }
   }

   private fun clearOfAllSections(): Boolean {
      val box: AABB = this.getBoundingBox()
      val var4: Level = this.level()
      val var10000: ServerLevel = var4 as? ServerLevel
      if ((var4 as? ServerLevel) != null) {
         val var9: ServerChunkCache = var10000.getChunkSource()
         if (var9 != null) {
            val source: ServerChunkCache = var9
            var cx: Int = Mth.floor(box.minX) shr 4
            val var8: Int = Mth.floor(box.maxX) shr 4
            if (cx <= var8) {
               while (true) {
                  var cz: Int = Mth.floor(box.minZ) shr 4
                  val var6: Int = Mth.floor(box.maxZ) shr 4
                  if (cz <= var6) {
                     while (true) {
                        val var10: LevelChunk = source.getChunkNow(cx, cz)
                        if (var10 == null) {
                           return false
                        }

                        if (box.minY < var10.getHighestSectionPosition() + 16) {
                           return false
                        }

                        if (cz == var6) {
                           break
                        }

                        cz++
                     }
                  }

                  if (cx == var8) {
                     break
                  }

                  cx++
               }
            }

            return true
         }
      }

      return false
   }

   protected open fun beforeVehicleTick() {
   }

   protected open fun afterVehicleTick() {
   }

   internal fun tickPipelineBeforeVanillaLifecycle(): DefaultVehicleData {
      if (this.prevMotion == null) {
         this.prevMotion = this.getDeltaMovement()
      }

      this.prevPitchAngle = this.pitchAngle
      this.prevRollAngle = this.rollAngle
      val computed: DefaultVehicleData = this.computed()
      if (this.level().isClientSide) {
         this.tickClientSounds(computed)
      } else {
         this.vehicleWeaponRuntime.normalizePersistedWeaponSlots()
         this.vehicleWeaponRuntime.tickWeapons()
      }

      this.setWasEngineRunning(this.engineRunning())
      this.setWasHornWorking(this.hornWorking())
      this.setWasStuka(this.stuka())
      this.setWasHeliCrash(this.heliCrash())
      this.setWasVehicleSkip(this.vehicleSkip())
      this.prevRoll = this.roll
      this.setTurretYRotO(this.getTurretYRot())
      this.setTurretXRotO(this.getTurretXRot())
      this.gunYRotO = this.gunYRot
      this.gunXRotO = this.gunXRot
      this.leftWheelRotO = this.leftWheelRot
      this.rightWheelRotO = this.rightWheelRot
      this.leftTrackO = this.leftTrack
      this.rightTrackO = this.rightTrack
      this.rudderRotO = this.rudderRot
      this.propellerRotO = this.propellerRot
      this.recoilShakeO = this.recoilShake
      if (this.jumpCoolDown > 0 && this.onGround()) {
         this.jumpCoolDown += -1
      }

      this.lastTickSpeed = Vec3(this.getDeltaMovement().x, this.getDeltaMovement().y + 0.06, this.getDeltaMovement().z).length()
      this.lastTickVerticalSpeed = this.getDeltaMovement().y + 0.06
      if (this.collisionCoolDown > 0) {
         this.collisionCoolDown += -1
      }

      this.setLaserScaleO(this.getLaserScale())
      this.flap1LRotO = this.flap1LRot
      this.flap1RRotO = this.flap1RRot
      this.flap1L2RotO = this.flap1L2Rot
      this.flap1R2RotO = this.flap1R2Rot
      this.flap2LRotO = this.flap2LRot
      this.flap2RRotO = this.flap2RRot
      this.flap3RotO = this.flap3Rot
      this.gearRotO = this.gearRot
      this.wingSweepO = this.wingSweep
      this.deltaMovementO = this.getDeltaMovement()
      this.positionO = this.position()
      this.absoluteSpeedO = this.absoluteSpeed
      return computed
   }

   internal fun tickPipelineLifecycleAfterVanilla(computed: DefaultVehicleData) {
      label177: {
         if (this.getLaserScale() > 0.0F) {
            this.setLaserScale(Math.max(this.getLaserScale() - 0.1F, 0.0F))
            this.setLaserScale(this.getLaserScale() * 0.9F)
         }

         if (this.getLaserScale() == 0.0F) {
            this.setLaserLength(0.0F)
         }

         if (this.repairCoolDown > 0) {
            this.repairCoolDown += -1
         }

         if (this.getHealth() >= this.getMaxHealth()) {
            this.repairCoolDown = this.maxRepairCoolDown()
         }

         if (!this.isFixedWingFlightVehicle() && this.getVehicleType() != VehicleType.HELICOPTER) {
            val var8: Float
            for (delta = Math.abs(this.getYRot() - this.yRotO); this.getYRot() > 180.0F; this.yRotO = this.getYRot() - delta) {
               this.setYRot(this.getYRot() - 360.0F)
            }

            while (this.getYRot() <= -180.0F) {
               this.setYRot(this.getYRot() + 360.0F)
               this.yRotO = var8 + this.getYRot()
            }

            val var9: Float
            for (deltaX = Math.abs(this.getXRot() - this.xRotO); this.getXRot() > 180.0F; this.xRotO = this.getXRot() - deltaX) {
               this.setXRot(this.getXRot() - 360.0F)
            }

            while (this.getXRot() <= -180.0F) {
               this.setXRot(this.getXRot() + 360.0F)
               this.xRotO = var9 + this.getXRot()
            }

            val var10: Float
            for (deltaZ = Math.abs(this.roll - this.prevRoll); this.roll > 180.0F; this.prevRoll = this.roll - deltaZ) {
               this.setZRot(this.roll - 360.0F)
            }

            while (this.roll <= -180.0F) {
               this.setZRot(this.roll + 360.0F)
               this.prevRoll = var10 + this.roll
            }
         } else {
            val deltaZ: Int = this.boundsBatch++

            try {
               this.setYRot(VehicleFlightAttitude.INSTANCE.wrap(this.getYRot()))
               this.setXRot(VehicleFlightAttitude.INSTANCE.wrap(this.getXRot()))
               this.setZRot(VehicleFlightAttitude.INSTANCE.wrap(this.roll))
               this.yRotO = VehicleFlightAttitude.INSTANCE.alignedPrevious(this.yRotO, this.getYRot())
               this.xRotO = VehicleFlightAttitude.INSTANCE.alignedPrevious(this.xRotO, this.getXRot())
               this.prevRoll = VehicleFlightAttitude.INSTANCE.alignedPrevious(this.prevRoll, this.roll)
            } catch (var6: java.lang.Throwable) {
               this.boundsBatch += -1
               if (this.boundsBatch == 0 && this.boundsPending) {
                  this.boundsPending = false
                  this.refreshPhysicalCollisionBounds()
               }
            }

            this.boundsBatch += -1
            if (this.boundsBatch == 0 && this.boundsPending) {
               this.boundsPending = false
               this.refreshPhysicalCollisionBounds()
            }
         }

         this.handleClientSync()
         this.vehicleDestructionLifecycleService.tickAfterVanilla()
         if (this.level() is ServerLevel) {
            this.vehicleActionController.tickServer()
         }
      }
   }

   internal fun tickPipelineTravel() {
      this.travel()
      this.applyUnoccupiedParkingBrake()
   }

   internal fun tickPipelineControlBeforeMovement(computed: DefaultVehicleData) {
      if (this.getHealth() <= computed.getSelfHurtPercent() * this.getMaxHealth()) {
         this.onHurt(computed.getSelfHurtAmount(), this.getLastAttacker(), false)
      } else if (this.repairCoolDown == 0 && this.getHealth() > 0.0F && VehicleRepairPolicies.resolve(this).getPassiveHullRepairEnabled()) {
         this.heal(this.repairAmount())
      }

      if (this.getMaxPassengers() > 0 && this.getFirstPassenger() != null) {
         val var10001: Entity = this.getFirstPassenger()
         this.setLastDriverUUID(var10001.getStringUUID())
      }

      if (this.getPassengers().isEmpty()) {
         val deltaT: Int = this.noPassengerTime++
         if (this.noPassengerTime > 200) {
            this.setLastDriverUUID("undefined")
         }
      } else {
         this.noPassengerTime = 0
      }

      this.setMouseMoveSpeedX(this.getMouseMoveSpeedX() * 0.95F)
      this.setMouseMoveSpeedY(this.getMouseMoveSpeedY() * 0.95F)
      if (this.level().isClientSide) {
         refreshClientAimPresentationFromSyncedData$superbwarfare$default(this, 0.0F, 1, null)
         this.vehicleActionController.consumeClient(this.entityData.get(VEHICLE_ACTION_SNAPSHOT) as java.lang.String)
      }

      if (!this.isFixedWingFlightVehicle()
         && this.hasTurret()
         && !this.isVehicleAimChannelStowed(VehicleAimChannel.TURRET)
         && !this.isVehicleAimChannelReloadStowed(
            if (this.getTurretControllerIndex() >= 0) RangesKt.coerceAtLeast(this.getSelectedWeapon(this.getTurretControllerIndex()), 0) else 0
         )) {
         val var8: Entity = this.getNthEntity(this.getTurretControllerIndex())
         if (var8 is Player && !this.vehicleAimController.handles(var8, VehicleAimChannel.TURRET)) {
            this.adjustTurretAngle()
         } else if (var8 is Mob && !this.vehicleAimController.handles(var8, VehicleAimChannel.TURRET)) {
            this.turretAutoAimFromUuid(this.getAiTurretTargetUUID(), var8 as LivingEntity)
         }

         if (var8 == null) {
            this.turretYRotLock = 0.0F
         }
      }

      if (!this.isFixedWingFlightVehicle() && this.hasPassengerWeaponStation() && !this.isVehicleAimChannelStowed(VehicleAimChannel.PASSENGER_WEAPON)) {
         val var9: Entity = this.getNthEntity(this.getPassengerWeaponStationControllerIndex())
         if ((var9 !is Player || this.vehicleAimController.handles(var9, VehicleAimChannel.PASSENGER_WEAPON)) && var9 != null) {
            if (var9 is Mob && !this.vehicleAimController.handles(var9, VehicleAimChannel.PASSENGER_WEAPON)) {
               this.passengerWeaponAutoAimFormUuid(this.getAiPassengerWeaponTargetUUID(), var9 as LivingEntity)
            }
         } else {
            this.adjustWeaponControllerAngle()
         }
      }

      var var10: Int = 0

      for (int deltaG = this.data().getDefault().seats().size(); i < deltaG; i++) {
         val mob: Entity = this.getNthEntity(var10)
         if (mob is Mob && this.getGunData(mob) != null && (mob as Mob).level() is ServerLevel) {
            val index: LivingEntity = (mob as Mob).getTarget()
            if (index != null) {
               (mob as Mob).lookAt(index as Entity, 30.0F, 30.0F)
            }

            var var19: Boolean
            label181: {
               if (index != null) {
                  val var10000: Vec3 = this.getShootDirectionForHud(mob, 1.0F)
                  val var20: Vec3 = this.getShootPos(mob, 1.0F).vectorTo(VectorTool.lerpGetEntityBoundingBoxCenter(index as Entity, 1.0F))
                  if (VectorToolKt.angleTo(var10000, var20) < 4.0) {
                     var19 = true
                     break label181
                  }
               }

               var19 = false
            }

            if (this.hasScheduledWeapon(mob as LivingEntity)) {
               this.updateScheduledWeaponTrigger(
                  mob as LivingEntity, index != null && var19 && this.canShoot(mob as LivingEntity), if (index != null) index.getUUID() else null, null
               )
            } else if (index != null
               && var19
               && this.canShoot(mob as LivingEntity)
               && this.tickCount % Math.ceil.toInt()(20.0F / (this.vehicleWeaponRpm(mob as LivingEntity).toFloat() / 60.toFloat())) == 0) {
               this.vehicleShoot(mob as LivingEntity, index.getUUID(), null)
            }
         }

         if (mob is Player && this.level() is ServerLevel) {
            if (this.tickCount % 20 == 0) {
               val var14: GunData = this.getGunData(mob)
               if (var14 != null) {
                  if (GunData.selectedAmmoConsumer$default(var14, null, 1, null).getType() === AmmoConsumer.AmmoConsumeType.ENERGY) {
                     if (!this.canConsume(var14.get(GunProp.AMMO_COST_PER_SHOOT).intValue())) {
                        (mob as Player).displayClientMessage(Component.translatable("tips.superbwarfare.not.enough.energy") as Component, true)
                     }
                  } else if (this.getAmmoCount(mob as LivingEntity) < var14.get(GunProp.AMMO_COST_PER_SHOOT).intValue()) {
                     val var16: ItemStack = GunData.selectedAmmoConsumer$default(var14, null, 1, null).stack()
                     if (!(var16 == ItemStack.EMPTY) && !InventoryTool.hasCreativeAmmoBox(this) && !var14.reloading()) {
                        (mob as Player)
                           .displayClientMessage(
                              Component.translatable("tips.superbwarfare.need.ammo")
                                 .append(Component.literal("[").append(var16.getHoverName()).append("]").withStyle(ChatFormatting.YELLOW) as Component) as Component,
                              true
                           )
                     }
                  }
               }
            }

            val var17: SeatInfo = this.computed().seats().get(this.getSeatIndex(mob))
            val var18: PlayerVariable = (mob as Player).getCapability(ModCapabilities.PLAYER_VARIABLE, null).resolve().orElse(null) as PlayerVariable
            if (var18 != null && var18.getActiveThermalImaging() && var17.hasThermalImaging) {
               (mob as Player).addEffect(MobEffectInstance(MobEffects.NIGHT_VISION, 5, 0, false, false))
            }

            this.vehicleRadar(mob as Player)
         }
      }

      val var11: Float = java.lang.Math.abs(this.getTurretYRot() - this.getTurretYRotO())

      while (this.getTurretYRot() > 180.0F) {
         this.setTurretYRot(this.getTurretYRot() - 360.0F)
         this.setTurretYRotO(this.getTurretYRot() - var11)
      }

      while (this.getTurretYRot() <= -180.0F) {
         this.setTurretYRot(this.getTurretYRot() + 360.0F)
         this.setTurretYRotO(var11 + this.getTurretYRot())
      }

      val var12: Float
      for (deltaG = java.lang.Math.abs(this.gunYRot - this.gunYRotO); this.gunYRot > 180.0F; this.gunYRotO = this.gunYRot - deltaG) {
         this.gunYRot -= 360.0F
      }

      while (this.gunYRot <= -180.0F) {
         this.gunYRot += 360.0F
         this.gunYRotO = var12 + this.gunYRot
      }

      if (this.decoyReloadCoolDown > 0) {
         this.decoyReloadCoolDown += -1
      }
   }

   public fun applyBlastPush(vx: Double, vy: Double, vz: Double, yawSpin: Float, pitchSpin: Float, rollSpin: Float) {
      val driver: LivingEntity = this.getControllingPassenger()
      if (!this.level().isClientSide && driver is ServerPlayer) {
         MinecraftUtil.sendPacketTo(
            driver as Player, VehicleBlastImpulseMessage(this.getId(), vx.toFloat(), vy.toFloat(), vz.toFloat(), yawSpin, pitchSpin, rollSpin)
         )
      } else {
         this.receiveBlastImpulse(vx, vy, vz, yawSpin, pitchSpin, rollSpin)
      }
   }

   public fun receiveBlastImpulse(vx: Double, vy: Double, vz: Double, yawSpin: Float, pitchSpin: Float, rollSpin: Float) {
      if (!java.lang.Double.isInfinite(vx)
         && !java.lang.Double.isNaN(vx)
         && !java.lang.Double.isInfinite(vy)
         && !java.lang.Double.isNaN(vy)
         && !java.lang.Double.isInfinite(vz)
         && !java.lang.Double.isNaN(vz)) {
         val var10001: Vec3 = this.getDeltaMovement().add(vx, vy, vz)
         this.setDeltaMovement(var10001)
         this.blastSpinYaw += yawSpin
         this.blastSpinPitch += pitchSpin
         this.blastSpinRoll += rollSpin
         this.setOnGround(false)
         this.hasImpulse = true
      }
   }

   private fun tickBlastSpin() {
      if (this.blastSpinYaw != 0.0F || this.blastSpinPitch != 0.0F || this.blastSpinRoll != 0.0F) {
         this.setYRot(this.getYRot() + this.blastSpinYaw)
         this.setXRot(RangesKt.coerceIn(this.getXRot() + this.blastSpinPitch, -89.0F, 89.0F))
         this.setZRot(this.roll + this.blastSpinRoll)
         this.blastSpinYaw = this.blastSpinYaw * (if (this.onGround()) 0.55F else 0.985F)
         this.blastSpinPitch = this.blastSpinPitch * (if (this.onGround()) 0.3F else 0.97F)
         this.blastSpinRoll = this.blastSpinRoll * (if (this.onGround()) 0.3F else 0.97F)
         if (java.lang.Math.abs(this.blastSpinYaw) < 0.02F) {
            this.blastSpinYaw = 0.0F
         }

         if (java.lang.Math.abs(this.blastSpinPitch) < 0.02F) {
            this.blastSpinPitch = 0.0F
         }

         if (java.lang.Math.abs(this.blastSpinRoll) < 0.02F) {
            this.blastSpinRoll = 0.0F
         }
      }
   }

   internal fun tickPipelineMovement() {
      if (!this.level().isClientSide || !this.getFlightStrategyOwnsAttitudeThisTick()) {
         this.tickBlastSpin()
         this.supportEntities()
         this.collisionResponse.tick()
         this.crushEntities()
         if (!this.vehicleFlightController.getMotionIncludesGravityThisTick()) {
            val var10001: Vec3 = this.getDeltaMovement().add(0.0, -this.computed().getGravity(), 0.0)
            this.setDeltaMovement(var10001)
         }

         val var1: MoverType = MoverType.SELF
         val var10002: Vec3 = this.getDeltaMovement()
         this.move(var1, var10002)
         this.collisionResponse.afterMove()
      }
   }

   internal fun tickPipelinePostMovement(computed: DefaultVehicleData) {
      if (this.tickCount % 4 == 0) {
         this.clearArrow()
         this.moveOnDragonTeeth()
         this.collideBlocks()
      }

      this.inventoryEnergyService.chargeFromInventory()
      if (this.level() is ServerLevel) {
         this.updateBackupAmmoCount()
      }

      this.setHornVolume(this.getHornVolume() * 0.5F)
      this.aircraftCountermeasures.tick()
      AircraftRearmManager.tickAircraft(this)
      if (this.hasDecoy() && AircraftCountermeasures.Companion.definition(this) == null) {
         if (this.getVehicleType() != VehicleType.AIRPLANE && this.getVehicleType() != VehicleType.HELICOPTER) {
            this.releaseSmokeDecoy(this.getTurretVector(1.0F))
         } else {
            this.releaseDecoy()
         }
      }

      val terrainCompat: java.util.List = this.computed().getTerrainCompat()
      if (!this.isFixedWingFlightVehicle()
         && !terrainCompat.isEmpty()
         && (this.getVehicleType() != VehicleType.AIRPLANE && this.getVehicleType() != VehicleType.HELICOPTER || !this.isWreck())) {
         this.terrainCompact(terrainCompat)
      }

      if (this.leftTrack < 0.0F) {
         this.leftTrackO = this.getTrackAnimationLength()
         this.leftTrack = this.getTrackAnimationLength()
      }

      if (this.leftTrack > this.getTrackAnimationLength()) {
         this.leftTrackO = 0.0F
         this.leftTrack = 0.0F
      }

      if (this.rightTrack < 0.0F) {
         this.rightTrackO = this.getTrackAnimationLength()
         this.rightTrack = this.getTrackAnimationLength()
      }

      if (this.rightTrack > this.getTrackAnimationLength()) {
         this.rightTrackO = 0.0F
         this.rightTrack = 0.0F
      }

      if (this.getTurretBurnTimer() > 0) {
         this.setTurretBurnTimer(this.getTurretBurnTimer() + -1)
      }

      if (this.level().isClientSide) {
         this.absoluteSpeedLerp = Mth.lerp(0.2, this.absoluteSpeedLerp, this.positionO.vectorTo(this.position()).length())
         this.absoluteSpeed = this.absoluteSpeedLerp
      }
   }

   internal fun tickPipelinePoseDamageAndChunk(computed: DefaultVehicleData) {
      val previousMotion: Vec3 = this.prevMotion
      if (this.prevMotion != null) {
         val coverage: Vec3 = this.getDeltaMovement()
         val ahead: VehiclePoseProvider = this.resolveVehiclePoseProvider()
         if (this.getFlightStrategyOwnsAttitudeThisTick()) {
            this.resetLegacyInertiaState()
         } else if (ahead == null || ahead.usesLegacyBasePose() && !this.level().isClientSide) {
            var acceleration: Vec3 = coverage.subtract(previousMotion)
            if (acceleration.length() > 0.02) {
               acceleration = acceleration.normalize().scale(0.02)
            }

            val yaw: Float = this.getYRot()
            val sinYaw: Float = Mth.sin(yaw * (java.lang.Math.PI / 180.0).toFloat())
            val cosYaw: Float = Mth.cos(yaw * (java.lang.Math.PI / 180.0).toFloat())
            val forward: Vec3 = Vec3(-sinYaw, 0.0, cosYaw)
            val right: Vec3 = Vec3(-cosYaw, 0.0, -sinYaw)
            val accelForward: Double = acceleration.multiply(1.0, 0.0, 1.0).dot(forward)
            val accelRight: Double = acceleration.multiply(1.0, 0.0, 1.0).dot(right)
            this.pitchVelocity = this.pitchVelocity
               + (
                     (java.lang.Math.PI * 4).toFloat() * (java.lang.Math.PI * 4).toFloat() * ((10 * accelForward).toFloat() - this.pitchAngle)
                        - 2 * 0.6F * (java.lang.Math.PI * 4).toFloat() * this.pitchVelocity
                  )
                  * 0.05F
            this.pitchAngle = this.pitchAngle + this.pitchVelocity * 0.05F
            this.rollVelocity = this.rollVelocity
               + (
                     (java.lang.Math.PI * 4).toFloat() * (java.lang.Math.PI * 4).toFloat() * ((15 * accelRight).toFloat() - this.rollAngle)
                        - 2 * 0.6F * (java.lang.Math.PI * 4).toFloat() * this.rollVelocity
                  )
                  * 0.05F
            this.rollAngle = this.rollAngle + this.rollVelocity * 0.05F
            this.setXRot(this.getXRot() - this.pitchAngle * this.computed().getInertiaRotateRate())
            this.setRoll(this.roll - this.rollAngle * this.computed().getInertiaRotateRate())
         } else if (ahead.usesLegacyBasePose()) {
            this.resetLegacyInertiaState()
         } else {
            this.resetLegacyInertiaPose()
         }

         this.prevMotion = coverage
      }

      this.updateVehiclePoseLifecycle()
      if (!this.level().isClientSide && this.getVehicleType() === VehicleType.HELICOPTER && this.tickCount % 20 == 0) {
         val var10000: Level = this.level()
         if (EliteDiagnostics.isEnabled(var10000)) {
            val var26: Entity = this
            val var23: Array<Any> = new Object[]{
               "yaw",
               this.getYRot(),
               "pitch",
               this.getXRot(),
               "roll",
               this.roll,
               "yaw_step",
               VehicleFlightAttitude.INSTANCE.wrap(this.getYRot() - this.yRotO),
               "pitch_step",
               VehicleFlightAttitude.INSTANCE.wrap(this.getXRot() - this.xRotO),
               "roll_step",
               VehicleFlightAttitude.INSTANCE.wrap(this.roll - this.prevRoll),
               "mouse_x",
               this.getMouseMoveSpeedX(),
               "mouse_y",
               this.getMouseMoveSpeedY(),
               "rotor_coupled",
               this.usesRotorCoupledHelicopterControls(),
               "grounded",
               this.onGround(),
               "pilot",
               null
            }
            val var10005: Entity = this.getFirstPassenger()
            var23[21] = if (var10005 != null) var10005.getUUID() else null
            EliteDiagnostics.record(var26, "helicopter_attitude", "SAMPLE", var23)
         }
      }

      this.lowHealthWarning()
      if (!this.enableAABB()) {
         if (!this.isWreck()) {
            this.handlePartDamaged(this)
         }

         this.handlePartHealth()
         this.updateOBB()
         this.setBoundingBox(this.makeBoundingBox())
      }

      if (this.level() is ServerLevel && VehicleConfig.VEHICLE_CHUNK_LOADING.get() as java.lang.Boolean && this.computed().getKeepChunkLoaded()) {
         val var27: VehicleChunkTicketPolicy = VehicleChunkTicketPolicy.INSTANCE
         val var10001: Level = this.level()
         val var28: ServerLevel = var10001 as ServerLevel
         val var10002: ChunkPos = this.chunkPosition()
         if (var27.coverage(var28, var10002) === VehicleChunkTicketPolicy.Coverage.PLAYER_TICKING) {
            NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "chunk_ticket.player_covered", 0, 0, 0, 0, 0L, 62, null)
         } else if (FarVehicleSimulationPolicy.INSTANCE.shouldRenewSimulationTicket(this)) {
            if (this.isFixedWingFlightVehicle() && !this.onGround()) {
               val var25: Vec3 = this.getDeltaMovement().normalize()
               val var31: Vec3 = this.position()
               this.keepChunkLoaded(var31, 2)
               val var32: Vec3 = this.position().add(var25.scale(16.0))
               this.keepChunkLoaded(var32, 2)
               val var33: Vec3 = this.position().add(var25.scale(32.0))
               this.keepChunkLoaded(var33, 2)
            } else {
               val var29: Vec3 = this.position()
               this.keepChunkLoaded(var29)
               val var30: Vec3 = this.position().add(this.getDeltaMovement().normalize().scale(16.0))
               this.keepChunkLoaded(var30)
            }
         } else {
            NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "chunk_ticket.parked_aircraft_idle", 0, 0, 0, 0, 0L, 62, null)
         }
      }
   }

   internal fun tickPipelineAimAndWeapons() {
      if (this.level() is ServerLevel) {
         this.vehicleAimController.tickServer()
         this.vehicleAimController.serverHullBasisAfterServo$superbwarfare()
         this.weaponScheduler.tick()
      }
   }

   internal fun tickPipelineRecoil() {
      if (this.getCannonRecoilTime() > 0) {
         this.setCannonRecoilTime(this.getCannonRecoilTime() - 1)
      }

      this.recoilShake = Mth.abs(this.getCannonRecoilForce())
         * 7.0E-7
         * java.lang.Math.pow(this.getCannonRecoilTime().toDouble(), 4.0)
         * java.lang.Math.sin((java.lang.Math.PI / 5) * (this.getCannonRecoilTime().toDouble() - 2.5))
      this.setCannonRecoilForce(this.getCannonRecoilForce() * 0.93F)
   }

   private fun tickClientSounds(computed: DefaultVehicleData) {
      val engineRunning: Boolean = this.engineRunning() && !authoredEngineAudio.test(this)
      if (engineRunning) {
         switch (VehicleEntity.WhenMappings.$EnumSwitchMapping$2[computed.getEngineSoundMode().ordinal()]) {
            case 1:
               playEngineSound.accept(this)
            case 2:
            case 3:
               if (computed.getEngineType() === EngineType.TRACK && computed.getTrackSoundMode() === VehicleLoopSoundMode.NATIVE) {
                  playTrackSound.accept(this)
               }
               break
            default:
               throw NoWhenBranchMatchedException()
         }
      }

      if (this.engineRunning() && this.isInWater()) {
         playSwimSound.accept(this)
      }

      if (engineRunning) {
         if (computed.getEngineSoundMode() === VehicleLoopSoundMode.CUSTOM) {
            tickCustomLoopSound.accept(this, VehicleLoopSoundChannel.ENGINE)
         }

         if (computed.getEngineType() === EngineType.TRACK && computed.getTrackSoundMode() === VehicleLoopSoundMode.CUSTOM) {
            tickCustomLoopSound.accept(this, VehicleLoopSoundChannel.TRACK)
         }
      }

      if (!this.getWasHornWorking() && this.hornWorking()) {
         playHornSound.accept(this)
      }

      val aircraft: EngineInfo.Aircraft = this.engineInfo as? EngineInfo.Aircraft
      if (!this.getWasStuka() && this.stuka() && aircraft != null && aircraft.getHasStukaSound()) {
         playStukaSound.accept(this)
      }

      if (!this.getWasHeliCrash() && this.heliCrash()) {
         playHeliCrashSound.accept(this)
      }

      if (!this.getWasVehicleSkip() && this.vehicleSkip()) {
         playVehicleSkipSound.accept(this)
      }

      val var6: Boolean = this.isFiring()
      if (playFireSound != null && !this.getWasFiring() && var6) {
         val var10000: Consumer = playFireSound
         var10000.accept(this)
      }

      this.setWasFiring(var6)
   }

   public fun keepChunkLoaded(position: Vec3) {
      this.keepChunkLoaded(position, 3)
   }

   public fun keepChunkLoaded(position: Vec3, distance: Int) {
      val chunkPos: ChunkPos = ChunkPos(BlockPos.containing(position as Position))
      NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "chunk_ticket.vehicle_refresh", 0, 0, 0, 0, 0L, 62, null)
      val var10000: Level = this.level()
      (var10000 as ServerLevel).getChunkSource().addRegionTicket(TicketType.POST_TELEPORT, chunkPos, distance, this.getId())
   }

   public fun vehicleRadar(player: Player) {
      if (MiscConfig.SYNC_ENTITY_OVER_RANGE.get() as java.lang.Boolean) {
         val var10000: MinecraftServer = this.level().getServer()
         if (var10000 != null) {
            val var16: Int = var10000.getTickCount()
            val var10001: Any = MiscConfig.SYNC_ENTITY_INTERVAL.get()
            if (var16 % (var10001 as java.lang.Number).intValue() == 0) {
               val var17: GunData = this.getGunData(player as Entity)
               if (var17 != null) {
                  val var18: SeekWeaponInfo = var17.get(GunProp.SEEK_WEAPON_INFO)
                  if (var18 != null) {
                     val level: Level = this.level()
                     if (level is ServerLevel) {
                        val seekRange: Double = var18.getSeekRange()
                        val minTargetHeight: Double = var18.getMinTargetHeight()
                        val maxTargetHeight: Double = var18.getMaxTargetHeight()
                        val scanStarted: Long = if (NetworkTelemetry.INSTANCE.isEnabled()) System.nanoTime() else 0L
                        val candidates: IntRef = IntRef()
                        val losChecks: IntRef = IntRef()
                        val var19: java.lang.Iterable = (level as ServerLevel).getAllEntities()
                        val hostileList: java.util.List = SequencesKt.toList(
                           SequencesKt.mapNotNull(CollectionsKt.asSequence(var19), VehicleEntity::vehicleRadar$lambda$62)
                        )
                        val var10003: ResourceLocation = (level as ServerLevel).dimension().location()
                        MinecraftUtil.sendPacketTo(player, EntitySyncMessage(var10003, hostileList, false))
                        NetworkTelemetry.INSTANCE
                           .recordSystemWork(
                              "contact.vehicle_radar",
                              candidates.element,
                              1,
                              hostileList.size(),
                              losChecks.element,
                              if (scanStarted == 0L) 0L else System.nanoTime() - scanStarted
                           )
                     }
                  }
               }
            }
         }
      }
   }

   public open fun canFreeze(): Boolean {
      return false
   }

   public open fun updateOBB() {
      val transforms: HashMap = HashMap(8)

      val `$this$forEach$iv`: java.lang.Iterable
      for (Object element$iv : $this$forEach$iv) {
         val obbInfo: OBBInfo = `element$iv` as OBBInfo
         val obb: java.util.Map = transforms
         var worldPos: Any = obbInfo.getTransform()
         val `value$iv`: Any = obb.get(worldPos)
         val var10000: Any
         if (`value$iv` == null) {
            val `answer$iv`: Any = this.getTransformFromString(obbInfo.getTransform())
            obb.put(worldPos, `answer$iv`)
            var10000 = `answer$iv`
         } else {
            var10000 = `value$iv`
         }

         val transform: Matrix4d = var10000 as Matrix4d
         val var15: OBB = obbInfo.getOBB()
         worldPos = this.transformPosition(transform, obbInfo.getPosition().x, obbInfo.getPosition().y, obbInfo.getPosition().z)
         if (this.hasTurret()
            && this.getSympatheticDetonated()
            && (
               StringsKt.equals$default(obbInfo.getTransform(), "Turret", false, 2, null)
                  || StringsKt.equals$default(obbInfo.getTransform(), "Barrel", false, 2, null)
            )) {
            var15.setExtents(Vector3d(0.0, 0.0, 0.0))
         }

         var15.center.set(VectorToolKt.toVector3d(Vec3(((Vector4d)worldPos).x, ((Vector4d)worldPos).y, ((Vector4d)worldPos).z)) as Vector3dc)
         if (this.resolveVehiclePoseProvider() != null) {
            var15.updateRotation(transform.getNormalizedRotation(Quaterniond()))
         } else {
            var15.updateRotation(
               if (this.isFixedWingFlightVehicle())
                  this.getRotationFromString(obbInfo.getRotation(), 1.0F)
                  else
                  this.getRotationFromString(obbInfo.getRotation())
            )
         }
      }

      ProjectileObbTargets.INSTANCE.updated(this)
   }

   private fun resetLegacyInertiaState() {
      this.pitchAngle = 0.0F
      this.prevPitchAngle = 0.0F
      this.pitchVelocity = 0.0F
      this.rollAngle = 0.0F
      this.prevRollAngle = 0.0F
      this.rollVelocity = 0.0F
   }

   private fun resetLegacyInertiaPose() {
      this.resetLegacyInertiaState()
      this.setXRot(0.0F)
      this.xRotO = 0.0F
      this.setRoll(0.0F)
      this.prevRoll = 0.0F
   }

   public fun getShootSoundInstance(weaponName: String): SoundEvent {
      val var10000: GunData = this.getGunData(weaponName)
      if (var10000 == null) {
         val var4: SoundEvent = SoundEvents.EMPTY
         return var4
      } else {
         var var3: SoundEvent = var10000.get(GunProp.SOUND_INFO).getFireSoundInstances()
         if (var3 == null) {
            var3 = SoundEvents.EMPTY
         }

         return var3
      }
   }

   public fun shootingVolume(): Float {
      val gunData: GunData = this.getGunData(0)
      return if (gunData != null) gunData.shootTimer.get() * 0.25F else 0.0F
   }

   public fun shootingPitch(): Float {
      val gunData: GunData = this.getGunData(0)
      return if (gunData != null)
         (float)(0.98F + gunData.shootTimer.get() * 0.01F - (if (gunData.heat.get() > 80.0) (gunData.heat.get() - 80) * 0.01 else 0.0))
         else
         1.0F
   }

   protected fun updateBackupAmmoCount() {
      val live: java.util.Map = this.getGunDataMap()
      if (!live.isEmpty()) {
         val supplier: Entity = this.getAmmoSupplier()
         val creative: Boolean = supplier is Player && (supplier as Player).isCreative() || InventoryTool.hasCreativeAmmoBox(supplier)

         for (Entry var5 : live.entrySet()) {
            val name: java.lang.String = var5.getKey() as java.lang.String
            val currentData: GunData = var5.getValue() as GunData
            val count: Int = if (creative) Integer.MAX_VALUE else currentData.countBackupAmmoWithoutCreative(supplier)
            if (currentData.backupAmmoCount.get() != count) {
               this.modifyGunData(name, VehicleEntity::updateBackupAmmoCount$lambda$65)
            }
         }
      }
   }

   public fun getVehicleModuleDefinition(id: ResourceLocation): VehicleModuleDefinition? {
      return this.vehicleModuleStateService.getDefinition(id)
   }

   public fun getVehicleModuleState(id: ResourceLocation): VehicleModuleState? {
      return this.vehicleModuleStateService.getState(id)
   }

   public fun getVehicleModuleStates(): List<VehicleModuleState> {
      return this.vehicleModuleStateService.getStates()
   }

   public fun damageVehicleModule(id: ResourceLocation, damage: Double): VehicleModuleState? {
      return this.vehicleModuleStateService.damage(id, damage)
   }

   public fun setVehicleModuleHealth(id: ResourceLocation, health: Double): VehicleModuleState? {
      return this.vehicleModuleStateService.setHealth(id, health)
   }

   public fun setVehicleModuleState(id: ResourceLocation, health: Double, destroyed: Boolean): VehicleModuleState? {
      return AircraftDamageSections.writeModuleState(
         this,
         id,
         health,
         destroyed,
         (
            Function3<ResourceLocation, java.lang.Double, java.lang.Boolean, VehicleModuleState>(this.vehicleModuleStateService) {
               {
                  super(
                     3,
                     receiver,
                     VehicleModuleStateService::class.java,
                     "setState",
                     "setState(Lnet/minecraft/resources/ResourceLocation;DZ)Lcom/atsuishio/superbwarfare/api/vehicle/module/VehicleModuleState;",
                     0
                  )
               }

               public final VehicleModuleState invoke(ResourceLocation p0, double p1, boolean p2) {
                  return (this.receiver as VehicleModuleStateService).setState(p0, p1, p2)
               }
            }
         ) as (ResourceLocation?, java.lang.Double?, java.lang.Boolean?) -> VehicleModuleState
      )
   }

   public fun handlePartDamaged(obbEntity: OBBEntity) {
      for (OBB obb : obbEntity.getOBBs()) {
         val pos: Vec3 = VectorToolKt.toVec3(obb.center)
         switch (VehicleEntity.WhenMappings.$EnumSwitchMapping$3[obb.part.ordinal()]) {
            case 1:
               if (this.getTurretDamaged()) {
                  this.onTurretDamaged(pos)
               }
               break
            case 2:
               if (this.getLeftWheelDamaged()) {
                  this.onLeftWheelDamaged(pos)
               }
               break
            case 3:
               if (this.getRightWheelDamaged()) {
                  this.onRightWheelDamaged(pos)
               }
               break
            case 4:
               if (this.getMainEngineDamaged()) {
                  this.onEngine1Damaged(pos)
               }
               break
            case 5:
               if (this.getSubEngineDamaged()) {
                  this.onEngine2Damaged(pos)
               }
            default:
         }
      }
   }

   public fun handlePartHealth() {
      val policy: VehicleRepairPolicy = VehicleRepairPolicies.resolve(this)
      val criticalHull: Boolean = this.getHealth() < 0.05 * this.getMaxHealth()
      switch (VehicleEntity.WhenMappings.$EnumSwitchMapping$4[policy.getCriticalPartFailureMode().ordinal()]) {
         case 1:
            if (this.hasTurret()
               && (this.getVehicleType() === VehicleType.AA || this.getVehicleType() === VehicleType.APC || this.getVehicleType() === VehicleType.TANK)
               && criticalHull) {
               this.setTurretHealth(0.0F)
               this.setMainEngineHealth(0.0F)
               this.setSubEngineHealth(0.0F)
            }

            if ((this.getVehicleType() === VehicleType.HELICOPTER || this.getVehicleType() === VehicleType.AIRPLANE) && criticalHull) {
               this.setMainEngineHealth(0.0F)
               this.setSubEngineHealth(0.0F)
            }
            break
         case 2:
            if (criticalHull) {
               if (this.hasTurret()) {
                  this.setTurretHealth(0.0F)
               }

               this.setMainEngineHealth(0.0F)
               this.setSubEngineHealth(0.0F)
            }
         case 3:
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      val recoverDamaged: Boolean = policy.getDamagedRecoveryMode() === VehicleDamagedRecoveryMode.HEALTH_THRESHOLD
      val recoveryThreshold: Float = policy.getDamagedRecoveryThreshold()
      if (this.getTurretHealth() <= 0.0F) {
         this.setTurretDamaged(true)
      } else if (recoverDamaged && this.getTurretHealth() > recoveryThreshold * this.getTurretMaxHealth()) {
         this.setTurretDamaged(false)
      }

      if (this.getLeftWheelHealth() <= 0.0F) {
         this.setLeftWheelDamaged(true)
      } else if (recoverDamaged && this.getLeftWheelHealth() > recoveryThreshold * this.getWheelMaxHealth()) {
         this.setLeftWheelDamaged(false)
      }

      if (this.getRightWheelHealth() <= 0.0F) {
         this.setRightWheelDamaged(true)
      } else if (recoverDamaged && this.getRightWheelHealth() > recoveryThreshold * this.getWheelMaxHealth()) {
         this.setRightWheelDamaged(false)
      }

      if (this.getMainEngineHealth() <= 0.0F) {
         this.setMainEngineDamaged(true)
      } else if (recoverDamaged && this.getMainEngineHealth() > recoveryThreshold * this.getEngineMaxHealth()) {
         this.setMainEngineDamaged(false)
      }

      if (this.getSubEngineHealth() <= 0.0F) {
         this.setSubEngineDamaged(true)
      } else if (recoverDamaged && this.getSubEngineHealth() > recoveryThreshold * this.getEngineMaxHealth()) {
         this.setSubEngineDamaged(false)
      }

      val passiveRepairFraction: Float = policy.getPassiveModuleRepairFractionPerTick()
      if (!this.isWreck() && passiveRepairFraction > 0.0F) {
         this.setTurretHealth(Math.min(this.getTurretHealth() + passiveRepairFraction * this.getTurretMaxHealth(), this.getTurretMaxHealth()))
         this.setLeftWheelHealth(Math.min(this.getLeftWheelHealth() + passiveRepairFraction * this.getWheelMaxHealth(), this.getWheelMaxHealth()))
         this.setRightWheelHealth(Math.min(this.getRightWheelHealth() + passiveRepairFraction * this.getWheelMaxHealth(), this.getWheelMaxHealth()))
         this.setMainEngineHealth(Math.min(this.getMainEngineHealth() + passiveRepairFraction * this.getEngineMaxHealth(), this.getEngineMaxHealth()))
         this.setSubEngineHealth(Math.min(this.getSubEngineHealth() + passiveRepairFraction * this.getEngineMaxHealth(), this.getEngineMaxHealth()))
      }
   }

   public fun addRandomParticle(particleOptions: ParticleOptions, pos: Vec3, randomPos: Float, level: Level, speed: Float, count: Int) {
      for (int var7 = 0; var7 < count; var7++) {
         val randomX: Float = 2 * (this.random.nextFloat() - 0.5F)
         val randomY: Float = 2 * (this.random.nextFloat() - 0.5F)
         val randomZ: Float = 2 * (this.random.nextFloat() - 0.5F)
         level.addParticle(
            particleOptions,
            pos.x + (randomPos * randomX).toDouble(),
            pos.y + (randomPos * randomY).toDouble(),
            pos.z + (randomPos * randomZ).toDouble(),
            (randomX * speed).toDouble(),
            (randomY * speed).toDouble(),
            (randomZ * speed).toDouble()
         )
      }
   }

   public fun addRandomParticle(particleOptions: ParticleOptions, pos: Vec3, randomPos: Float, level: Level, count: Int, vec3: Vec3) {
      for (int var7 = 0; var7 < count; var7++) {
         level.addParticle(
            particleOptions,
            pos.x + (double)(randomPos * (2.toFloat() * (this.random.nextFloat() - 0.5F))),
            pos.y + (double)(randomPos * (2.toFloat() * (this.random.nextFloat() - 0.5F))),
            pos.z + (double)(randomPos * (2.toFloat() * (this.random.nextFloat() - 0.5F))),
            vec3.x,
            vec3.y,
            vec3.z
         )
      }
   }

   public fun defaultPartDamageEffect(pos: Vec3) {
      if (this.level().isClientSide) {
         var var10001: Any = ModParticleTypes.FIRE_STAR.get()
         var10001 = var10001 as ParticleOptions
         var var10004: Level = this.level()
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.0F, var10004, 0.25F, 1)
         var10001 = ParticleTypes.LARGE_SMOKE
         var10001 = var10001 as ParticleOptions
         var10004 = this.level()
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.5F, var10004, 0.001F, 1)
      }
   }

   public fun onTurretDamaged(pos: Vec3) {
      this.defaultPartDamageEffect(pos)
   }

   public fun onLeftWheelDamaged(pos: Vec3) {
      this.defaultPartDamageEffect(pos)
   }

   public fun onRightWheelDamaged(pos: Vec3) {
      this.defaultPartDamageEffect(pos)
   }

   public open fun onEngine1Damaged(pos: Vec3) {
      this.defaultPartDamageEffect(pos)
   }

   public open fun onEngine2Damaged(pos: Vec3) {
      this.defaultPartDamageEffect(pos)
   }

   public fun clearArrow() {
      if (this.tickCount % 5 == 0) {
         val var7: java.lang.Iterable
         for (Object element$iv : var7) {
            (`element$iv` as Entity).discard()
         }
      }
   }

   public fun lowHealthWarning() {
      if (!this.isWreck()) {
         if (this.data().compute().getHasLowHealthWarning()) {
            if (this.getHealth() <= 0.4 * this.getMaxHealth()) {
               val var10001: SimpleParticleType = ParticleTypes.LARGE_SMOKE
               val var5: ParticleOptions = var10001 as ParticleOptions
               val var10002: Vec3 = this.lowHealthSmokeOrigin(0.7F)
               val var10003: Float = this.lowHealthSmokeSpread(0.35F)
               val var10004: Level = this.level()
               this.addRandomParticle(var5, var10002, var10003, var10004, 0.01F, 1)
            }

            if (this.getHealth() <= 0.25 * this.getMaxHealth()) {
               this.playLowHealthParticle()
            }

            if (this.getHealth() <= 0.15 * this.getMaxHealth()) {
               this.playLowHealthParticle()
            }

            if (this.getHealth() <= 0.1 * this.getMaxHealth()) {
               val random: Float = 2 * (this.random.nextFloat() - 0.5F)
               if (this.level().isClientSide) {
                  var var6: SimpleParticleType = ParticleTypes.LARGE_SMOKE
                  val var7: ParticleOptions = var6 as ParticleOptions
                  var var14: Vec3 = this.lowHealthSmokeOrigin(0.7F)
                  var var20: Float = this.lowHealthSmokeSpread(0.35F)
                  var var25: Level = this.level()
                  this.addRandomParticle(var7, var14, var20, var25, 0.01F, 2)
                  var6 = ParticleTypes.CAMPFIRE_COSY_SMOKE
                  val var9: ParticleOptions = var6 as ParticleOptions
                  var14 = this.lowHealthSmokeOrigin(0.7F)
                  var20 = this.lowHealthSmokeSpread(0.35F)
                  var25 = this.level()
                  this.addRandomParticle(var9, var14, var20, var25, 0.01F, 2)
                  val var10: ParticleOptions = CustomCloudOption(1.0F, 0.1F, 0.0F, (240 + 40 * random).toInt(), 2.5F + 0.5F * random, -0.07F, true, true)
                  var14 = this.lowHealthSmokeOrigin(0.85F)
                  var20 = this.lowHealthSmokeSpread(0.35F)
                  var25 = this.level()
                  this.addRandomParticle(var10, var14, var20, var25, 0.01F, 1)
                  val var11: ParticleOptions = CustomCloudOption(1.0F, 0.35F, 0.0F, (80 + 40 * random).toInt(), 1.5F + 0.5F * random, -0.07F, false, true)
                  var14 = this.lowHealthSmokeOrigin(0.85F)
                  var20 = this.lowHealthSmokeSpread(0.3F)
                  var25 = this.level()
                  this.addRandomParticle(var11, var14, var20, var25, 0.01F, 1)
               }

               if (this.computed().getDestroyInfo().getSympatheticDetonation()
                  && this.getHealth() < 0.05 * this.getMaxHealth()
                  && this.hasTurret()
                  && (this.getVehicleType() === VehicleType.AA || this.getVehicleType() === VehicleType.APC || this.getVehicleType() === VehicleType.TANK)
                  && !this.getSympatheticDetonated()
                  && !this.getTurretBurned()) {
                  this.setTurretBurned(true)
                  this.setTurretBurnTimer(400)
               }

               if (this.getTurretBurnTimer() > 0 && !this.getSympatheticDetonated() && this.getHealth() < 0.05 * this.getMaxHealth()) {
                  if (this.level().isClientSide) {
                     val pos: Vec3 = this.turretBurnEffectPos()
                     val dir: Vec3 = this.getUpVec(1.0F)
                     var var10000: Int = (12 + 10 * random).toInt()
                     var var12: Double = 0.05 * random
                     var var18: Level = this.level()
                     ParticleTool.spawnDirectionalParticles(
                        var10000, var12, var18, CannonMuzzleFlareOption(1.0F, 0.97F, 0.97F, 4, 0.5F, 1, 0.3F), dir, pos, 4.5 + random.toDouble()
                     )
                     var10000 = (4 + 4 * random).toInt()
                     var12 = 0.8 * random
                     var18 = this.level()
                     val var24: SimpleParticleType = ParticleTypes.FLAME
                     ParticleTool.spawnDirectionalParticles(var10000, var12, var18, var24 as ParticleOptions, dir, pos, 0.4 + random.toDouble())
                  }

                  if (this.getTurretBurnTimer() == 400) {
                     this.level()
                        .playSound(null, this.getOnPos(), ModSounds.TURRET_BURN_START.get() as SoundEvent, SoundSource.BLOCKS, 4.0F, 1.0F + 0.05F * random)
                  }

                  if (this.getTurretBurnTimer() % 5 == 0) {
                     this.level().playSound(null, this.getOnPos(), ModSounds.TURRET_BURN.get() as SoundEvent, SoundSource.BLOCKS, 1.5F, 1.0F + 0.05F * random)
                  }
               }

               if (this.getHealth() > 0.05 * this.getMaxHealth()) {
                  this.setTurretBurned(false)
                  this.setTurretBurnTimer(0)
               }

               if (this.tickCount % 15 == 0) {
                  this.level().playSound(null, this.getOnPos(), SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 1.0F, 1.0F)
               }
            }
         }
      }
   }

   public fun turretBurnEffectPos(): Vec3? {
      val pos: Vec3 = this.getTurretPos()
      val worldPosition: Vector4d = if (pos != null) this.transformPosition(this.getVehicleTransform(1.0F), pos.x, pos.y, pos.z) else null
      return if (worldPosition != null) Vec3(worldPosition.x, worldPosition.y, worldPosition.z) else null
   }

   public fun playLowHealthParticle() {
      if (this.level().isClientSide) {
         var var10001: SimpleParticleType = ParticleTypes.LARGE_SMOKE
         val var1: ParticleOptions = var10001 as ParticleOptions
         var var10002: Vec3 = this.lowHealthSmokeOrigin(0.7F)
         var var10003: Float = this.lowHealthSmokeSpread(0.35F)
         var var10004: Level = this.level()
         this.addRandomParticle(var1, var10002, var10003, var10004, 0.01F, 1)
         var10001 = ParticleTypes.CAMPFIRE_COSY_SMOKE
         val var3: ParticleOptions = var10001 as ParticleOptions
         var10002 = this.lowHealthSmokeOrigin(0.7F)
         var10003 = this.lowHealthSmokeSpread(0.35F)
         var10004 = this.level()
         this.addRandomParticle(var3, var10002, var10003, var10004, 0.01F, 1)
      }
   }

   private fun lowHealthSmokeOrigin(heightFactor: Float): Vec3 {
      if (this.getVehicleType() === VehicleType.AIRPLANE || this.getVehicleType() === VehicleType.HELICOPTER) {
         val var10000: Vec3 = this.airframePoint()
         if (var10000 != null) {
            return var10000
         }
      }

      return Vec3(this.getX(), this.getY() + heightFactor * this.getBbHeight(), this.getZ())
   }

   private fun lowHealthSmokeSpread(widthFactor: Float): Float {
      return if (this.getVehicleType() != VehicleType.AIRPLANE && this.getVehicleType() != VehicleType.HELICOPTER) widthFactor * this.getBbWidth() else 0.15F
   }

   private fun airframePoint(): Vec3? {
      val boxes: java.util.List = this.getOBBs()
      if (boxes.isEmpty()) {
         return null
      } else {
         var total: Double = 0.0

         for (OBB box : boxes) {
            total += box.extents().x * box.extents().y * box.extents().z
         }

         var var9: Double = this.random.nextDouble() * total
         var chosen: OBB = boxes.get(0) as OBB

         for (OBB box : boxes) {
            var9 -= box.extents().x * box.extents().y * box.extents().z
            if (var9 <= 0.0) {
               chosen = box
               break
            }
         }

         val var10: Vector3d = Vector3d(
            chosen.extents().x * 1.4 * (this.random.nextDouble() - 0.5),
            chosen.extents().y * 1.4 * (this.random.nextDouble() - 0.5),
            chosen.extents().z * 1.4 * (this.random.nextDouble() - 0.5)
         )
         chosen.rotation().transform(var10)
         return Vec3(chosen.center.x + var10.x, chosen.center.y + var10.y, chosen.center.z + var10.z)
      }
   }

   public fun adjustTurretAngle() {
      VehicleWeaponUtils.adjustTurretAngle(this)
   }

   public fun getSelectedWeapon(seatIndex: Int): Int {
      return this.vehicleWeaponRuntime.selectedWeaponIndex(seatIndex)
   }

   public fun captureVehicleWeaponGuidanceContext(controller: LivingEntity?, weaponName: String, data: GunData): VehicleWeaponGuidanceContext? {
      val seatIndex: Int = this.getSeatIndex(controller as Entity)
      val weaponIndex: Int = if (seatIndex < 0) -1 else this.getWeaponIds(seatIndex).indexOf(weaponName)
      if (seatIndex >= 0 && weaponIndex >= 0 && this.getGunName(seatIndex, weaponIndex) == weaponName) {
         val roundId: ResourceLocation = VehicleWeaponGuidance.atgmRoundId(data)
         val var10002: UUID = this.uuid
         return VehicleWeaponGuidanceContext(
            var10002,
            if (controller != null) controller.getUUID() else null,
            seatIndex,
            weaponIndex,
            weaponName,
            this.getVehicleType() === VehicleType.HELICOPTER && roundId != null && controller != null,
            roundId
         )
      } else {
         return null
      }
   }

   public fun resolveLaunchedWeaponGuidanceRay(controller: LivingEntity, launchContext: VehicleWeaponGuidanceContext): VehicleHudAimRay? {
      return if (launchContext.getLauncherVehicleUUID() == this.uuid
            && launchContext.getLauncherControllerUUID() == controller.getUUID()
            && controller.getVehicle() === this
            && controller.level() === this.level()
            && this.getSeatIndex(controller as Entity) == launchContext.getSeatIndex()
            && controller.isAlive()
            && !this.isRemoved()
            && !this.isWreck()
            && this.getGunName(launchContext.getSeatIndex(), launchContext.getWeaponIndex()) == launchContext.getWeaponName())
         this.resolveHelicopterAtgmGuidanceRay(controller, launchContext)
         else
         null
   }

   public fun resolveHelicopterAtgmGuidanceRay(controller: LivingEntity, launchContext: VehicleWeaponGuidanceContext): VehicleHudAimRay? {
      if (!(launchContext.getLauncherVehicleUUID() == this.uuid)
         || !(launchContext.getLauncherControllerUUID() == controller.getUUID())
         || controller.getVehicle() != this
         || controller.level() != this.level()
         || this.getSeatIndex(controller as Entity) != launchContext.getSeatIndex()
         || !controller.isAlive()
         || this.isRemoved()
         || this.isWreck()) {
         return null
      } else if (!(this.getGunName(launchContext.getSeatIndex(), launchContext.getWeaponIndex()) == launchContext.getWeaponName())) {
         return null
      } else {
         val var10000: ServerPlayer = controller as? ServerPlayer
         if ((controller as? ServerPlayer) == null) {
            return null
         } else if (var10000.isSpectator()) {
            return null
         } else {
            val var5: LinkedHashMap = this.getAcceptedHelicopterAtgmCameraRays()
            val var10003: UUID = (controller as ServerPlayer).getUUID()
            val var6: VehicleHelicopterAtgmCameraRayState = var5.get(HelicopterAtgmCameraRayKey(var10003, launchContext.getSeatIndex())) as VehicleHelicopterAtgmCameraRayState
            if (var6 == null) {
               return null
            } else {
               return if (var6.getControllerUuid() == (controller as ServerPlayer).getUUID()
                     && var6.getVehicleId() == this.getId()
                     && var6.getVehicleUuid() == this.uuid
                     && var6.getSeatIndex() == launchContext.getSeatIndex()
                     && var6.getDimension() == this.level().dimension().location()
                     && var6.getConnection() === var10000.connection.connection
                     && VehicleHelicopterAtgmCameraRayTransport.isFresh(var6, this.level().getGameTime()))
                  VehicleHudAimRay(var6.getOrigin(), var6.getDirection())
                  else
                  null
            }
         }
      }
   }

   public fun freshHelicopterCameraRay(controller: Entity, seatIndex: Int): VehicleHudAimRay? {
      val var10000: ServerPlayer = controller as? ServerPlayer
      if ((controller as? ServerPlayer) == null) {
         return null
      } else if (!var10000.isSpectator() && var10000.isAlive() && this.getSeatIndex(controller) == seatIndex) {
         val var5: LinkedHashMap = this.getAcceptedHelicopterAtgmCameraRays()
         val var10003: UUID = (controller as ServerPlayer).getUUID()
         val var6: VehicleHelicopterAtgmCameraRayState = var5.get(HelicopterAtgmCameraRayKey(var10003, seatIndex)) as VehicleHelicopterAtgmCameraRayState
         if (var6 == null) {
            return null
         } else {
            return if (var6.getControllerUuid() == (controller as ServerPlayer).getUUID()
                  && var6.getVehicleId() == this.getId()
                  && var6.getVehicleUuid() == this.uuid
                  && var6.getSeatIndex() == seatIndex
                  && var6.getDimension() == this.level().dimension().location()
                  && var6.getConnection() === var10000.connection.connection
                  && VehicleHelicopterAtgmCameraRayTransport.isFresh(var6, this.level().getGameTime()))
               VehicleHudAimRay(var6.getOrigin(), var6.getDirection())
               else
               null
         }
      } else {
         return null
      }
   }

   public fun aimProxySlot(channel: VehicleAimChannel): VehicleAimProxySlot? {
      val turret: Boolean = channel === VehicleAimChannel.TURRET
      if (if (channel === VehicleAimChannel.TURRET) !this.hasTurret() else !this.hasPassengerWeaponStation()) {
         return null
      } else {
         val seat: Int = if (turret) this.getTurretControllerIndex() else this.getPassengerWeaponStationControllerIndex()
         if (seat > 0 && seat < this.getMaxPassengers()) {
            val count: Int = this.getWeaponIds(seat).size()

            for (int index = 0; index < count; index++) {
               val var10000: VehicleAimProfile = this.resolveVehicleAimProfile(seat, index)
               if (var10000 != null) {
                  if (var10000.getChannel() === channel && var10000.getDefaultMode() != VehicleAimMode.INACTIVE) {
                     return VehicleAimProxySlot(seat, index)
                  }
               }
            }

            return null
         } else {
            return null
         }
      }
   }

   public open fun aimProxyAvailable(channel: VehicleAimChannel): Boolean {
      return false
   }

   public fun streamsPilotTurretAim(seatIndex: Int): Boolean {
      if (seatIndex == 0) {
         val `$this$any$iv`: java.lang.Iterable = VehicleAimChannel.getEntries() as java.lang.Iterable
         var var10000: Boolean
         if (`$this$any$iv` is java.util.Collection && (`$this$any$iv` as java.util.Collection).isEmpty()) {
            var10000 = false
         } else {
            val var4: java.util.Iterator = `$this$any$iv`.iterator()

            while (true) {
               if (!var4.hasNext()) {
                  var10000 = false
                  break
               }

               if (this.aimProxyAvailable(var4.next() as VehicleAimChannel)) {
                  var10000 = true
                  break
               }
            }
         }

         if (var10000) {
            return true
         }
      }

      return false
   }

   public fun acceptHelicopterAtgmCameraRay(state: VehicleHelicopterAtgmCameraRayState) {
      if (!this.level().isClientSide
         && state.getVehicleId() == this.getId()
         && state.getVehicleUuid() == this.uuid
         && state.getDimension() == this.level().dimension().location()) {
         this.getAcceptedHelicopterAtgmCameraRays().put(HelicopterAtgmCameraRayKey(state.getControllerUuid(), state.getSeatIndex()), state)

         while (this.getAcceptedHelicopterAtgmCameraRays().size() > 16) {
            val iterator: java.util.Iterator = this.getAcceptedHelicopterAtgmCameraRays().entrySet().iterator()
            if (iterator.hasNext()) {
               iterator.next()
               iterator.remove()
            }
         }
      }
   }

   public fun getVehicleWeaponPair(seatIndex: Int): VehicleWeaponPair? {
      if (seatIndex < 0) {
         return null
      } else {
         val var5: java.util.Iterator = this.computed().getWeaponPairs().list.iterator()

         var var10000: Any
         while (true) {
            if (var5.hasNext()) {
               val `element$iv`: Any = var5.next()
               if ((`element$iv` as VehicleWeaponPairData).getSeat() != seatIndex) {
                  continue
               }

               var10000 = `element$iv`
               break
            }

            var10000 = null
            break
         }

         val authored: VehicleWeaponPairData = var10000 as VehicleWeaponPairData
         if (var10000 as VehicleWeaponPairData != null) {
            val var10: VehicleEntity = this

            var var11: VehicleEntity
            try {
               var11 = var10
               var11 = (VehicleEntity)Result.constructor-impl(VehicleWeaponPair(authored.getPrimary(), authored.getSecondary()))
            } catch (var9: java.lang.Throwable) {
               var11 = (VehicleEntity)Result.constructor-impl(ResultKt.createFailure(var9))
            }

            return (if (Result.isFailure-impl(var11)) null else var11) as VehicleWeaponPair
         } else {
            return if ((this as? VehicleWeaponPairProvider) != null) (this as? VehicleWeaponPairProvider).getVehicleWeaponPair(seatIndex) else null
         }
      }
   }

   public fun getActiveVehicleWeaponPair(seatIndex: Int): ActiveVehicleWeaponPair? {
      var var10000: java.lang.String = this.getGunName(seatIndex, this.getSelectedWeapon(seatIndex))
      if (var10000 == null) {
         return null
      } else {
         val secondaryIndex: Int = this.getSecondaryWeaponIndex(seatIndex)
         var10000 = var10000
         val var10001: java.lang.String
         if (secondaryIndex != null) {
            var10001 = this.getGunName(seatIndex, secondaryIndex.intValue())
            var10000 = var10000
         } else {
            var10001 = null
         }

         return ActiveVehicleWeaponPair(var10000, var10001)
      }
   }

   public fun getPrimaryWeaponIndex(seatIndex: Int): Int {
      return this.getSelectedWeapon(seatIndex)
   }

   public fun getSecondaryWeaponIndex(seatIndex: Int): Int? {
      return this.vehicleWeaponRuntime.secondaryWeaponIndex(seatIndex)
   }

   public fun hasSecondaryWeapon(seatIndex: Int): Boolean {
      return this.getSecondaryWeaponIndex(seatIndex) != null
   }

   public fun secondaryWeaponContextToken(seatIndex: Int): String {
      val ordered: java.util.List = this.vehicleWeaponRuntime.validWeaponIndices(seatIndex)
      val primary: Int = this.vehicleWeaponRuntime.resolvedPrimaryIndex(seatIndex, ordered)
      val secondary: Int = this.vehicleWeaponRuntime.resolvedSecondaryIndex(seatIndex, ordered, primary)
      val ids: java.lang.String = CollectionsKt.joinToString$default(
         ordered, ",", null, null, 0, null, VehicleEntity::secondaryWeaponContextToken$lambda$79, 30, null
      )
      val var6: StringBuilder = StringBuilder()
      var6.append(this.uuid).append('|')
      var6.append(this.level().dimension().location()).append('|')
      var6.append(this.getId()).append('|').append(seatIndex).append('|')
      var6.append(ids).append('|').append(primary).append('|').append((secondary ?: -1).toInt())
      val var10000: java.lang.String = var6.toString()
      return var10000
   }

   public fun isSecondaryWeaponContextValid(controller: LivingEntity?, seatIndex: Int, token: String): Boolean {
      if (controller == null || controller.getVehicle() != this || controller.level() != this.level()) {
         return false
      } else if (this.getSeatIndex(controller as Entity) != seatIndex || !controller.isAlive() || this.isRemoved() || this.isWreck()) {
         return false
      } else {
         return this.hasSecondaryWeapon(seatIndex) && this.secondaryWeaponContextToken(seatIndex) == token
      }
   }

   private fun exactWeaponIndex(seatIndex: Int, weaponId: String): Int? {
      val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), seatIndex) as SeatInfo
      if (var10000 != null) {
         val var8: java.util.List = var10000.weapons()
         if (var8 != null) {
            val var5: Int = var8.indexOf(weaponId)
            val it: Int = var5.intValue()
            return if (it >= 0 && this.getGunData(seatIndex, it) != null) var5 else null
         }
      }

      return null
   }

   public open fun isVehicleAimChannelStowed(channel: VehicleAimChannel): Boolean {
      return false
   }

   public open fun isVehicleAimChannelReloadStowed(weaponIndex: Int = 0): Boolean {
      return false
   }

   public fun resolveVehicleAimProfile(seatIndex: Int, selectedWeaponIndex: Int): VehicleAimProfile? {
      val data: DefaultVehicleData = this.computed()
      if (this.getVehicleAimProfileDataOwner() != data) {
         this.setVehicleAimProfileDataOwner(data)
         this.getVehicleAimProfileCache().clear()
      }

      val key: Long = seatIndex.toLong() shl 32 or selectedWeaponIndex and 4294967295L
      val var6: VehicleAimProfile = this.getVehicleAimProfileCache().get(seatIndex.toLong() shl 32 or selectedWeaponIndex.toLong() and 4294967295L)
      if (var6 != null) {
         return var6
      } else if (this.getVehicleAimProfileCache().containsKey(key)) {
         return null
      } else {
         val it: VehicleAimProfile = if ((this as? VehicleAimProfileProvider) != null)
            (this as? VehicleAimProfileProvider).createVehicleAimProfile(seatIndex, selectedWeaponIndex)
            else
            null
         var var10000: VehicleAimProfile = it
         if (it == null) {
            var10000 = if (this !is VehicleAimProfileProvider
                  && this.hasTurret()
                  && this.getBarrelPosition() != null
                  && seatIndex == this.getTurretControllerIndex()
                  && VehicleLaserRangefinder.INSTANCE.enabled(this, seatIndex, selectedWeaponIndex))
               VehicleAimProfile.Companion
                  .builder(VehicleAimChannel.TURRET)
                  .rates(java.lang.Math.abs(this.getTurretTurnYSpeed()), java.lang.Math.abs(this.getTurretTurnXSpeed()))
                  .yawRange(-this.getTurretMaxYaw(), -this.getTurretMinYaw())
                  .pitchRange(-this.getTurretMaxPitch(), -this.getTurretMinPitch())
                  .build()
               else
               null
         }

         this.getVehicleAimProfileCache().put(key, var10000)
         return var10000
      }
   }

   public fun resolveVehicleAimCameraRay(controller: Entity, channel: VehicleAimChannel, partialTicks: Float): VehicleAimCameraRay? {
      if (!this.level().isClientSide
         && controller is Player
         && (controller as Player).getVehicle() === this
         && controller.level() === this.level()
         && (controller as Player).isAlive()
         && !this.isRemoved()
         && !this.isWreck()) {
         val seatIndex: Int = this.getSeatIndex(controller)
         if (seatIndex < 0) {
            return null
         } else {
            label32:
            if (this.resolveVehicleFlightStrategy() != null && !HelicopterTurretAim.gunner(this.getVehicleType(), channel, seatIndex)) {
               return null
            } else {
               val origin: VehicleAimProfile = this.resolveVehicleAimProfile(seatIndex, this.getSelectedWeapon(seatIndex))
               return if (origin != null
                     && (if (origin.getChannel() === channel && origin.getDefaultMode() === VehicleAimMode.PLAYER_LOOK_AIM) origin else null) != null)
                  VehicleAimCameraRay.Companion
                     .validated(
                        this.resolveGunnerSightOrigin(controller, partialTicks, this.vehicleAimController.sightZoomed(controller)),
                        VehicleAimController.Companion.serverAimLook$superbwarfare(controller)
                     )
                  else
                  null
            }
         }
      } else {
         return null
      }
   }

   public fun resolveGunnerSightOrigin(controller: Entity, partialTicks: Float, zoomed: Boolean): Vec3 {
      var seatIndex: Int
      var targetingSight: Boolean
      var var18: HelicopterWtGunnerView
      label110: {
         seatIndex = this.getSeatIndex(controller)
         targetingSight = if (this.level().isClientSide) AircraftArmamentClient.isSightActive(this) else AircraftArmamentManager.sightActive(this, seatIndex)
         val var10000: HelicopterWtSuite = HelicopterWtSuites.of(this)
         if (var10000 != null) {
            val var17: HelicopterWtViewData = var10000.wtViewData()
            if (var17 != null) {
               var18 = var17.getGunner()
               break label110
            }
         }

         var18 = null
      }

      if (targetingSight) {
         if (var18 != null) {
            val var14: Vector4d = this.transformPosition(
               this.getTransformFromString("Vehicle", partialTicks), var18.getSightX(), var18.getSightY(), var18.getSightZ()
            )
            return Vec3(var14.x, var14.y, var14.z)
         }

         val policy: Vec3 = this.sightEyePosition(partialTicks)
         if (policy != null) {
            return policy
         }
      }

      if (var18 == null || seatIndex != var18.getSeat() || this.level().isClientSide && !HelicopterWtCamera.gunnerView(controller as? Player, this)) {
         if (!zoomed) {
            var var22: Vec3 = this.serverSharedSightEye(controller, partialTicks, false)
            if (var22 == null) {
               var22 = this.getCameraPos(controller, partialTicks)
            }

            return var22
         } else {
            label91: {
               val var8: VehicleAimReticleProfileProvider = this as? VehicleAimReticleProfileProvider
               if ((this as? VehicleAimReticleProfileProvider) != null) {
                  val it: VehicleAimReticleRole = var8.getVehicleAimReticleRole(seatIndex, this.getSelectedWeapon(seatIndex))
                  if (it != null) {
                     val view: VehicleAimOpticalCameraPolicy = it.getOpticalCameraPolicy()
                     if (view != null) {
                        var19 = view
                        break label91
                     }
                  }
               }

               var19 = VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT
            }

            var var20: Vec3
            switch (VehicleEntity.WhenMappings.$EnumSwitchMapping$5[var19.ordinal()]) {
               case 1:
                  var20 = this.serverSharedSightEye(controller, partialTicks, false)
                  if (var20 == null) {
                     var20 = this.getCameraPos(controller, partialTicks)
                  }
                  break
               case 2:
                  val var21: GunData = this.getGunData(controller)
                  val var15: ShootPos = if (var21 != null) var21.get(GunProp.SHOOT_POS) else null
                  if (var15 != null) {
                     val var11: java.lang.CharSequence = var15.getViewAttachment()
                     if (var11 != null && !StringsKt.isBlank(var11) || var15.getViewPosition() != null) {
                        var20 = this.getViewPos(controller, partialTicks)
                        if (var20 == null) {
                           var20 = this.getZoomPos(controller, partialTicks)
                        }
                        break
                     }
                  }

                  var20 = this.serverSharedSightEye(controller, partialTicks, true)
                  if (var20 == null) {
                     var20 = this.getZoomPos(controller, partialTicks)
                  }
                  break
               case 3:
                  var20 = this.serverSharedSightEye(controller, partialTicks, true)
                  if (var20 == null) {
                     var20 = this.getZoomPos(controller, partialTicks)
                  }
                  break
               default:
                  throw NoWhenBranchMatchedException()
            }

            return var20
         }
      } else {
         val var12: Vector4d = this.transformPosition(
            this.getTransformFromString("Vehicle", partialTicks), var18.getSightX(), var18.getSightY(), var18.getSightZ()
         )
         return Vec3(var12.x, var12.y, var12.z)
      }
   }

   private fun serverSharedSightEye(controller: Entity, partialTicks: Float, zoomed: Boolean): Vec3? {
      if (this.level().isClientSide) {
         return null
      } else {
         val seatIndex: Int = this.getSeatIndex(controller)
         if (!VehicleSeatEyeRule.INSTANCE.applies(this, controller, seatIndex, this.getSelectedWeapon(seatIndex), zoomed)) {
            return null
         } else {
            val var5: VehicleSeatEyeRule.Eye = VehicleSeatEyeRule.INSTANCE
               .resolve(this, controller, seatIndex, zoomed, VehicleEntity::serverSharedSightEye$lambda$87)
            return if (var5 != null) var5.getEye() else null
         }
      }
   }

   public fun setVehicleGeometricZeroDistance(controller: Entity?, requestedDistanceBlocks: Int): Boolean {
      return this.vehicleAimController.setGeometricZeroDistance(controller, requestedDistanceBlocks)
   }

   public fun getVehicleGeometricZeroDistanceBlocks(): Int {
      return this.vehicleAimController.geometricZeroDistanceBlocks()
   }

   public fun requestVehicleFcsZero(controller: Entity?, requestSequence: Long): VehicleFcsZeroState {
      return this.vehicleAimController.requestFcsZero(controller, requestSequence)
   }

   public fun requestVehicleFcsZeroAsync(controller: Entity?, requestSequence: Long): CompletableFuture<VehicleFcsZeroState> {
      return this.vehicleAimController.requestFcsZeroAsync(controller, requestSequence)
   }

   public fun acceptVehicleAimOpticalZoom(controller: Entity, magnification: Float) {
      this.vehicleAimController.acceptOpticalZoom(controller, magnification)
   }

   public fun getVehicleFcsZeroState(): VehicleFcsZeroState {
      return this.vehicleAimController.fcsZeroState()
   }

   public open fun resolveVehicleAimYawRateDegreesPerSecond(channel: VehicleAimChannel, configuredRate: Float): Float {
      return if (channel === VehicleAimChannel.TURRET && this.getTurretDamaged()) configuredRate * 0.2F else configuredRate
   }

   public open fun resolveVehicleAimPitchRateDegreesPerSecond(channel: VehicleAimChannel, configuredRate: Float): Float {
      return if (channel === VehicleAimChannel.TURRET && this.getTurretDamaged()) configuredRate * 0.2F else configuredRate
   }

   public open fun resolveVehicleGunStabilizer(channel: VehicleAimChannel): VehicleGunStabilizerSpec? {
      return null
   }

   public open fun isVehicleGunStabilizerOperational(channel: VehicleAimChannel): Boolean {
      return channel != VehicleAimChannel.TURRET || !this.getTurretDamaged()
   }

   public fun resolveVehicleAimMinPitch(channel: VehicleAimChannel, authoredMinimum: Float): Float {
      return if (channel === VehicleAimChannel.TURRET) authoredMinimum + this.getCustomTurretMaxPitch() else authoredMinimum
   }

   public fun resolveVehicleAimMaxPitch(channel: VehicleAimChannel, authoredMaximum: Float): Float {
      return if (channel === VehicleAimChannel.TURRET) authoredMaximum - this.getCustomTurretMinPitch() else authoredMaximum
   }

   public fun getVehicleAimSnapshot(seatIndex: Int, selectedWeaponIndex: Int): VehicleAimSnapshot? {
      refreshClientAimPresentationFromSyncedData$superbwarfare$default(this, 0.0F, 1, null)
      return this.vehicleAimController.snapshot(seatIndex, selectedWeaponIndex)
   }

   public fun getVehicleAimSnapshot(channel: VehicleAimChannel): VehicleAimSnapshot? {
      refreshClientAimPresentationFromSyncedData$superbwarfare$default(this, 0.0F, 1, null)
      return this.vehicleAimController.snapshot(channel)
   }

   @OnlyIn(Dist.CLIENT)
   public fun getVehicleAimPresentationProfile(controller: Entity, channel: VehicleAimChannel): VehicleAimProfile? {
      return this.vehicleAimController.profileFor(controller, channel)
   }

   public fun getVehicleAimPresentationMode(seatIndex: Int, selectedWeaponIndex: Int): VehicleAimMode {
      val controller: VehicleAimSnapshot = this.getVehicleAimSnapshot(seatIndex, selectedWeaponIndex)
      if (controller != null) {
         return controller.getMode()
      } else if (seatIndex >= 0 && this.getSelectedWeapon(seatIndex) == selectedWeaponIndex) {
         val var7: Entity = this.getNthEntity(seatIndex)
         var var10000: VehicleAimProfile = this.vehicleAimController.profileFor(var7, VehicleAimChannel.TURRET)
         if (var10000 == null) {
            var10000 = this.vehicleAimController.profileFor(var7, VehicleAimChannel.PASSENGER_WEAPON)
         }

         if (var10000 != null) {
            val var8: VehicleAimMode = var10000.getDefaultMode()
            if (var8 != null) {
               return var8
            }
         }

         return VehicleAimMode.INACTIVE
      } else {
         return VehicleAimMode.INACTIVE
      }
   }

   public fun publishVehicleAimSnapshots(payload: String) {
      if (!this.level().isClientSide && !(this.entityData.get(VEHICLE_AIM_SNAPSHOT) == payload)) {
         NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "aim.snapshot.published", 0, 0, 0, 0, 0L, 62, null)
         if (NetworkTelemetry.INSTANCE.isAimPresentationTraceEnabled()) {
            if (VehicleAimSnapshots.decodeStrict(payload) != null) {
               val `$this$forEach$iv`: java.lang.Iterable
               for (Object element$iv : $this$forEach$iv) {
                  NetworkTelemetry.INSTANCE
                     .recordAimPresentationTrace(
                        AimPresentationTraceSample(
                           "PUBLISHED",
                           this.getId(),
                           -1,
                           0,
                           (`element$iv` as VehicleAimSnapshot).getChannel().ordinal(),
                           (`element$iv` as VehicleAimSnapshot).getSeatIndex(),
                           (`element$iv` as VehicleAimSnapshot).getSelectedWeaponIndex(),
                           (`element$iv` as VehicleAimSnapshot).getSequence(),
                           (`element$iv` as VehicleAimSnapshot).getSequence(),
                           (`element$iv` as VehicleAimSnapshot).getServerTick(),
                           (`element$iv` as VehicleAimSnapshot).toDouble().getServerTick(),
                           -1,
                           "SERVER_AUTHORITY",
                           false,
                           true,
                           false,
                           false,
                           1.0F,
                           true,
                           (`element$iv` as VehicleAimSnapshot).getActualYaw(),
                           (`element$iv` as VehicleAimSnapshot).getActualPitch(),
                           (`element$iv` as VehicleAimSnapshot).getActualYaw(),
                           (`element$iv` as VehicleAimSnapshot).getActualPitch()
                        )
                     )
               }
            }
         }
      }

      this.publishTextSnapshot(VEHICLE_AIM_SNAPSHOT, "vehicle_aim_snapshot", payload)
   }

   public fun requestVehicleActionInput(player: Player, vehicleId: Int, actionId: ResourceLocation, requestSequence: Int, held: Boolean): Boolean {
      return this.vehicleActionController.requestInput(player, vehicleId, actionId, requestSequence, held)
   }

   public fun getVehicleActionSnapshot(actionId: ResourceLocation): VehicleActionSnapshot? {
      if (this.level().isClientSide) {
         this.vehicleActionController.consumeClient(this.entityData.get(VEHICLE_ACTION_SNAPSHOT) as java.lang.String)
      }

      return this.vehicleActionController.snapshot(actionId)
   }

   public fun publishVehicleActionSnapshots(payload: String) {
      this.publishTextSnapshot(VEHICLE_ACTION_SNAPSHOT, "vehicle_action_snapshot", payload)
   }

   public fun turretAutoAimFromVector(shootVec: Vec3?) {
      VehicleWeaponUtils.turretAutoAimFromVector(this, shootVec)
   }

   public fun turretAutoAimFromUuid(uuid: String, pLiving: LivingEntity?) {
      VehicleWeaponUtils.turretAutoAimFromUuid(this, uuid, pLiving)
   }

   public fun sightSeatIndex(): Int {
      val seats: java.util.List = this.computed().seats()
      var index: Int = 0

      for (int var3 = seats.size(); index < var3; index++) {
         val var10000: CameraPos = (seats.get(index) as SeatInfo).getCameraPos()
         if ((if (var10000 != null) var10000.getPodMaxZoom() else null) != null) {
            return index
         }
      }

      return -1
   }

   public fun sightMaxZoom(): Double {
      val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), this.sightSeatIndex()) as SeatInfo
      if (var10000 != null) {
         val var1: CameraPos = var10000.getCameraPos()
         if (var1 != null) {
            val var2: java.lang.Double = var1.getPodMaxZoom()
            if (var2 != null) {
               return var2
            }
         }
      }

      return 1.0
   }

   public fun sightEyePosition(partialTicks: Float): Vec3? {
      val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), this.sightSeatIndex()) as SeatInfo
      if (var10000 != null) {
         val var18: CameraPos = var10000.getCameraPos()
         if (var18 != null) {
            label88: {
               val var19: java.lang.String = var18.getZoomEyeAttachment()
               if (var19 != null) {
                  var20 = if (!StringsKt.isBlank(var19)) var19 else null
                  if (var20 != null) {
                     break label88
                  }
               }

               val var21: java.lang.String = var18.getEyeAttachment()
               var20 = if (var21 != null) (if (!StringsKt.isBlank(var21)) var21 else null) else null
            }

            var var22: Vec3 = var18.getZoomPosition()
            if (var22 == null) {
               var22 = var18.getPosition()
            }

            if (var20 != null) {
               val world: Vec3 = this.getVehicleAttachmentSnapshot(partialTicks).point(var20, var22)
               if (world != null) {
                  return world
               }
            }

            val var11: Vector4d = this.transformPosition(this.getTransformFromString(var18.getTransform(), partialTicks), var22.x, var22.y, var22.z)
            val var12: Vec3 = Vec3(var11.x, var11.y, var11.z)
            var var15: Double = var12.x
            if (!java.lang.Double.isInfinite(var12.x) && !java.lang.Double.isNaN(var15)) {
               var15 = var12.y
               if (!java.lang.Double.isInfinite(var12.y) && !java.lang.Double.isNaN(var15)) {
                  var15 = var12.z
                  if (!java.lang.Double.isInfinite(var12.z) && !java.lang.Double.isNaN(var15)) {
                     return if (true) var12 else null
                  }
               }
            }

            return if (false) var12 else null
         }
      }

      return null
   }

   public fun alignRiderLookToHull(entity: Entity) {
      val forward: Vec3 = this.getTransformDirectionFromString(1.0F, entity, "Vehicle")
      entity.setYRot((float)(-VehicleVecUtils.getYRotFromVector(forward)))
      entity.setXRot((float)(-VehicleVecUtils.getXRotFromVector(forward)))
      entity.yRotO = entity.getYRot()
      entity.xRotO = entity.getXRot()
   }

   public open fun seatWeaponAuthorized(seatIndex: Int, weaponName: String): Boolean {
      return true
   }

   public open fun onPassengerTurned(entity: Entity) {
      val seatIndex: Int = this.getSeatIndex(entity)
      if (seatIndex >= 0 && this.clientSightSeat >= 0 && this.level().isClientSide) {
         this.clampZoomSightRotation(entity, this.clientSightSeat, true)
      } else if (seatIndex < 0 || this.level().isClientSide || this.sightSeatIndex() < 0 || !AircraftArmamentManager.sightActive(this, seatIndex)) {
         if (seatIndex >= 0) {
            clampZoomSightRotation$default(this, entity, seatIndex, false, 4, null)
            val weaponIndex: Int = this.getSelectedWeapon(seatIndex)
            val aimMode: VehicleAimMode = this.getVehicleAimPresentationMode(seatIndex, weaponIndex)
            if (VehicleCameraPoliciesKt.controlsPlayerLookAim(this, entity, seatIndex, weaponIndex, aimMode)) {
               return
            }

            val pose: VehicleSeatPoseSnapshot = this.resolveVehicleSeatPose(entity, 1.0F, false)
            if ((if (pose != null) pose.cameraMode(aimMode) else null) === VehicleCameraMode.PLAYER_LOOK_AIM) {
               return
            }
         }

         this.clampRotation(entity)
      }
   }

   private fun clampZoomSightRotation(entity: Entity, seatIndex: Int, sightView: Boolean = false) {
      if (this.level().isClientSide && entity === Minecraft.getInstance().player) {
         if (sightView || ClientEventHandler.zoomVehicle) {
            val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), seatIndex) as SeatInfo
            if (var10000 != null) {
               val var12: CameraPos = var10000.getCameraPos()
               if (var12 != null) {
                  val yawRange: Vec2 = var12.getZoomYawRange()
                  val pitchRange: Vec2 = var12.getZoomPitchRange()
                  if (yawRange == null && pitchRange == null) {
                     return
                  }

                  val forward: Vec3 = this.getTransformDirectionFromString(1.0F, entity, "Vehicle")
                  if (pitchRange != null && pitchRange.x <= pitchRange.y) {
                     val relative: Float = Mth.wrapDegrees.toFloat()((entity as LocalPlayer).toDouble().getXRot() - -VehicleVecUtils.getXRotFromVector(forward))
                     val clamped: Float = Mth.clamp(relative, -pitchRange.y, -pitchRange.x)
                     entity.xRotO += clamped - relative
                     (entity as LocalPlayer).setXRot((entity as LocalPlayer).getXRot() + clamped - relative)
                  }

                  if (yawRange != null && yawRange.x <= yawRange.y) {
                     val var10: Float = Mth.wrapDegrees.toFloat()((entity as LocalPlayer).toDouble().getYRot() - -VehicleVecUtils.getYRotFromVector(forward))
                     val var11: Float = Mth.clamp(var10, yawRange.x, yawRange.y)
                     entity.yRotO += var11 - var10
                     (entity as LocalPlayer).setYRot((entity as LocalPlayer).getYRot() + var11 - var10)
                  }

                  return
               }
            }
         }
      }
   }

   private fun clampRotation(entity: Entity) {
      val index: Int = this.getSeatIndex(entity)
      val seats: java.util.List = this.computed().seats()
      if (index >= 0 && index < seats.size()) {
         val seat: SeatInfo = seats.get(index) as SeatInfo
         var vec3: Vec3 = this.getTransformDirection(1.0F, entity)
         if (seat.transform == "Barrel" && this.getTurretControllerIndex() == this.getSeatIndex(entity)
            || seat.transform == "WeaponStationBarrel" && this.getPassengerWeaponStationControllerIndex() == this.getSeatIndex(entity)) {
            vec3 = this.getTransformDirectionFromString(
               1.0F, entity, if (seat.transform == "WeaponStationBarrel" && this.isHullParentedPassengerWeaponStation()) "Vehicle" else "Turret"
            )
         }

         val var16: Float = -seat.getMaxPitch() + this.getCustomTurretMaxPitch()
         val maxPitch: Float = -seat.getMinPitch() - this.getCustomTurretMinPitch()
         val f: Float = Mth.wrapDegrees.toFloat()(entity.getXRot().toDouble() - -VehicleVecUtils.getXRotFromVector(vec3))
         val f1: Float = Mth.clamp(f, var16, maxPitch)
         entity.xRotO += f1 - f
         entity.setXRot(entity.getXRot() + f1 - f)
         val minYaw: Float = seat.getMinYaw()
         val maxYaw: Float = seat.getMaxYaw()
         val f2: Float = Mth.wrapDegrees.toFloat()(entity.getYRot().toDouble() - -VehicleVecUtils.getYRotFromVector(vec3))
         val f3: Float = Mth.clamp(f2, minYaw, maxYaw)
         entity.yRotO += f3 - f2
         entity.setYRot(entity.getYRot() + f3 - f2)
         if (seat.transform == "Turret" && this.getTurretControllerIndex() == this.getSeatIndex(entity)) {
            if (!entity.level().isClientSide) {
               return
            }

            if (Minecraft.getInstance().options.getCameraType() != CameraType.FIRST_PERSON) {
               return
            }

            val f4: Float = Mth.wrapDegrees.toFloat()(entity.getYRot().toDouble() - -VehicleVecUtils.getYRotFromVector(vec3))
            val f5: Float = Mth.clamp(f2, -16.0F, 16.0F)
            entity.yRotO += f5 - f4
            entity.setYRot(entity.getYRot() + f5 - f4)
         }
      }
   }

   public fun copyEntityData(entity: Entity) {
      entity.setYRot(entity.getYRot() + this.destroyRot)
      val index: Int = this.getSeatIndex(entity)
      val seat: SeatInfo = this.computed().seats().get(index)
      val yaw: Float = -(VehicleVecUtils.getYRotFromVector.toFloat()(this.getTransformDirection(1.0F, entity)))
      if ((seat.transform == "Vehicle" || seat.transform == "VehicleFlat") && !seat.getCanRotateHead()) {
         val weaponIndex: Int = this.getSelectedWeapon(index)
         val aimMode: VehicleAimMode = this.getVehicleAimPresentationMode(index, weaponIndex)
         val controlsAim: Boolean = VehicleCameraPoliciesKt.controlsPlayerLookAim(this, entity, index, weaponIndex, aimMode)
         val var10000: VehicleCameraMode
         if (controlsAim) {
            var10000 = null
         } else {
            val var10: VehicleSeatPoseSnapshot = this.resolveVehicleSeatPose(entity, 1.0F, false)
            var10000 = if (var10 != null) var10.cameraMode(aimMode) else null
         }

         if (VehicleCameraPoliciesKt.shouldLockSeatHeadYawToVehicle(seat.transform, seat.getCanRotateHead(), controlsAim, var10000)) {
            entity.setYRot(yaw)
         }
      }

      if (!seat.getCanRotateBody()) {
         entity.setYBodyRot(yaw)
      }
   }

   public fun getTransformDirection(ticks: Float, entity: Entity): Vec3 {
      val seat: SeatInfo = this.computed().seats().get(this.getSeatIndex(entity))
      val transform: Matrix4d = this.getTransformFromString(seat.transform, ticks).rotate(Axis.YP.rotationDegrees(-seat.getOrientation()) as Quaternionfc)
      val posO: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val pos: Vector4d = this.transformPosition(transform, 0.0, 0.0, 1.0)
      val var10000: Vec3 = Vec3(posO.x, posO.y, posO.z).vectorTo(Vec3(pos.x, pos.y, pos.z))
      return var10000
   }

   public fun getTransformDirectionNoOrientation(ticks: Float, entity: Entity): Vec3 {
      val transform: Matrix4d = this.getTransformFromString(this.computed().seats().get(this.getSeatIndex(entity)).transform, ticks)
      val posO: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val pos: Vector4d = this.transformPosition(transform, 0.0, 0.0, 1.0)
      val var10000: Vec3 = Vec3(posO.x, posO.y, posO.z).vectorTo(Vec3(pos.x, pos.y, pos.z))
      return var10000
   }

   public fun getTransformDirectionFromString(ticks: Float, entity: Entity, string: String): Vec3 {
      val transform: Matrix4d = this.getTransformFromString(string, ticks)
         .rotate(Axis.YP.rotationDegrees(-this.computed().seats().get(this.getSeatIndex(entity)).getOrientation()) as Quaternionfc)
      val posO: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val pos: Vector4d = this.transformPosition(transform, 0.0, 0.0, 1.0)
      val var10000: Vec3 = Vec3(posO.x, posO.y, posO.z).vectorTo(Vec3(pos.x, pos.y, pos.z))
      return var10000
   }

   public fun resolveVehicleSeatPose(passenger: Entity, partialTicks: Float, zooming: Boolean): VehicleSeatPoseSnapshot? {
      return VehicleSeatPoseResolver.INSTANCE.resolve(this, passenger, partialTicks, zooming)
   }

   public open fun positionRider(passenger: Entity, callback: MoveFunction) {
      if (this.hasPassenger(passenger)) {
         val index: Int = this.getSeatIndex(passenger)
         val seats: java.util.List = this.computed().seats()
         if (index >= 0 && index < seats.size()) {
            val resolved: VehicleSeatPoseSnapshot = this.resolveVehicleSeatPose(passenger, 1.0F, false)
            if (resolved != null) {
               val var7: Vec3 = resolved.getBodyPosition()
               passenger.setPos(var7.x, var7.y, var7.z)
               callback.accept(passenger, var7.x, var7.y, var7.z)
               this.copyEntityData(passenger)
            } else if (this.level().isClientSide && this.resolveVehiclePoseProvider() != null && this.resolveVehicleFlightStrategy() == null) {
               callback.accept(passenger, passenger.getX(), passenger.getY(), passenger.getZ())
            } else {
               val seat: SeatInfo = seats.get(index) as SeatInfo
               this.passengerPos(passenger, callback, seat.getPosition(), seat.transform)
            }
         }
      }
   }

   public fun passengerPos(passenger: Entity, callback: MoveFunction, vec3: Vec3, string: String?) {
      val worldPosition: Vector4d = this.transformPosition(this.getTransformFromString(string), vec3.x, vec3.y, vec3.z)
      passenger.setPos(worldPosition.x, worldPosition.y, worldPosition.z)
      callback.accept(passenger, worldPosition.x, worldPosition.y, worldPosition.z)
      this.copyEntityData(passenger)
   }

   protected fun registerTransforms() {
      this.positionTransform.put("VehicleFlat", VehicleEntity::registerTransforms$lambda$94)
      this.positionTransform.put("Turret", VehicleEntity::registerTransforms$lambda$95)
      this.positionTransform.put("Barrel", VehicleEntity::registerTransforms$lambda$96)
      this.positionTransform.put("WeaponStation", VehicleEntity::registerTransforms$lambda$97)
      this.positionTransform.put("WeaponStationBarrel", VehicleEntity::registerTransforms$lambda$98)
      this.positionTransform.put("Default", VehicleEntity::registerTransforms$lambda$99)
      this.vectorTransform.put("Turret", VehicleEntity::registerTransforms$lambda$100)
      this.vectorTransform.put("Barrel", VehicleEntity::registerTransforms$lambda$101)
      this.vectorTransform.put("WeaponStationBarrel", VehicleEntity::registerTransforms$lambda$102)
      this.vectorTransform.put("DeltaMovement", VehicleEntity::registerTransforms$lambda$103)
      this.vectorTransform.put("Up", VehicleEntity::registerTransforms$lambda$104)
      this.vectorTransform.put("Default", VehicleEntity::registerTransforms$lambda$105)
      this.rotationTransform.put("WeaponStation", VehicleEntity::registerTransforms$lambda$106)
      this.rotationTransform.put("WeaponStationBarrel", VehicleEntity::registerTransforms$lambda$107)
      this.rotationTransform.put("Turret", VehicleEntity::registerTransforms$lambda$108)
      this.rotationTransform.put("Barrel", VehicleEntity::registerTransforms$lambda$109)
      this.rotationTransform.put("RotationsYaw", VehicleEntity::registerTransforms$lambda$110)
      this.rotationTransform.put("Default", VehicleEntity::registerTransforms$lambda$111)
   }

   public fun getTransformFromString(string: String?): Matrix4d {
      return this.getTransformFromString(string, 1.0F)
   }

   public fun getTransformFromString(string: String?, ticks: Float): Matrix4d {
      var var10000: Any = this.positionTransform.getOrDefault(string, this.positionTransform.get("Default"))
      var10000 = (var10000 as Function).apply(ticks)
      return var10000 as Matrix4d
   }

   public fun getVectorFromString(string: String?): Vec3 {
      return this.getVectorFromString(string, 0.0F)
   }

   public fun getVectorFromString(string: String?, ticks: Float): Vec3 {
      var var10000: Any = this.vectorTransform.getOrDefault(string, this.vectorTransform.get("Default"))
      var10000 = (var10000 as Function).apply(ticks)
      return var10000 as Vec3
   }

   public fun getVectorFromString(string: String, ticks: Float, seatIndex: Int): Vec3 {
      val entity: Entity = this.getNthEntity(seatIndex)
      switch (string.hashCode()) {
         case -1744063760:
            if (string.equals("ClientCamera")) {
               val var7: Vec3
               if (entity != null && entity.level().isClientSide) {
                  var7 = this.cameraDirection()
               } else {
                  var7 = this.getViewVector(ticks)
               }

               return var7
            }
            break
         case 2076354:
            if (string.equals("Bomb")) {
               val var10000: Vec3 = this.bombHitPos(this.getNthEntity(seatIndex)).subtract(this.getShootPosForHud(this.getNthEntity(seatIndex), 1.0F))
               return var10000
            }
            break
         case 1059157114:
            if (string.equals("Passenger")) {
               val var6: Vec3 = if (entity != null) entity.getViewVector(ticks) else this.getViewVector(ticks)
               return var6
            }
         default:
      }

      return this.getVectorFromString(string, ticks)
   }

   public fun cameraDirection(): Vec3 {
      return Vec3(Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector())
   }

   public fun getRotationFromString(string: String?): Quaterniond {
      return this.getRotationFromString(string, 0.0F)
   }

   public fun getRotationFromString(string: String?, ticks: Float): Quaterniond {
      var var10000: Any = this.rotationTransform.getOrDefault(string, this.rotationTransform.get("Default"))
      var10000 = (var10000 as Function).apply(ticks)
      return var10000 as Quaterniond
   }

   public fun getShootPos(seatIndex: Int, ticks: Float): Vec3 {
      return this.getShootPos(this.getNthEntity(seatIndex), ticks)
   }

   public fun bombHitPos(entity: Entity?): Vec3 {
      val gunData: GunData = this.getGunData(entity)
      val var10000: Vec3
      if (gunData != null && this.level().isClientSide) {
         val var5: Vec3 = this.getShootVec(entity, 1.0F).normalize().scale(gunData.get(GunProp.VELOCITY).doubleValue())
         val launchVelocity: Vec3 = if (gunData.get(GunProp.ADD_SHOOTER_DELTA_MOVEMENT)) var5.add(this.getDeltaMovement()) else var5
         val var6: Level = this.level()
         val var10001: Vec3 = this.getShootPosForHud(entity, 1.0F)
         val var10002: Vec3 = launchVelocity.normalize()
         var10000 = ProjectileCalculator.calculatePreciseImpactPoint(
            var6, var10001, var10002, launchVelocity.length(), -(this.getProjectileGravity(entity).toDouble())
         )
      } else {
         val baseVelocity: Vec3 = Vec3.ZERO
         var10000 = baseVelocity
      }

      return var10000
   }

   public fun getShootPos(entity: Entity?, ticks: Float): Vec3 {
      val seatIndex: Int = this.getSeatIndex(entity)
      val var10000: java.lang.String = this.getGunName(seatIndex)
      if (var10000 != null) {
         if (StringsKt.startsWith$default(var10000, "AircraftStore:", false, 2, null)) {
            val var8: Vec3 = AircraftArmamentManager.activeLaunchPosition(this, var10000, ticks)
            if (var8 != null) {
               return var8
            }
         }
      }

      val data: GunData = this.getGunData(seatIndex)
      if (data != null) {
         var vec3: Vec3 = this.attachmentPosition(data.firePositionAttachment(), ticks)
         if (vec3 != null) {
            return vec3
         } else {
            vec3 = data.firePosition()
            val var12: Vector4d = this.transformPosition(this.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), ticks), vec3.x, vec3.y, vec3.z)
            return Vec3(var12.x, var12.y, var12.z)
         }
      } else {
         val var14: Vec3 = this.getEyePosition(ticks)
         return var14
      }
   }

   public fun getShootPos(weaponName: String, ticks: Float): Vec3 {
      if (StringsKt.startsWith$default(weaponName, "AircraftStore:", false, 2, null)) {
         val data: Vec3 = AircraftArmamentManager.activeLaunchPosition(this, weaponName, ticks)
         if (data != null) {
            return data
         }
      }

      val var8: GunData = this.getGunData(weaponName)
      if (var8 != null) {
         var vec3: Vec3 = this.attachmentPosition(var8.firePositionAttachment(), ticks)
         if (vec3 != null) {
            return vec3
         } else {
            vec3 = var8.firePosition()
            val worldPosition: Vector4d = this.transformPosition(
               this.getTransformFromString(var8.get(GunProp.SHOOT_POS).getTransform(), ticks), vec3.x, vec3.y, vec3.z
            )
            return Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
         }
      } else {
         val var10000: Vec3 = this.getEyePosition(ticks)
         return var10000
      }
   }

   public fun resolveMuzzleFrame(entity: Entity?, partialTicks: Float): VehicleMuzzleFrame? {
      val seatIndex: Int = this.getSeatIndex(entity)
      val weaponIndex: Int = this.getSelectedWeapon(seatIndex)
      val var10000: java.lang.String = this.getGunName(seatIndex, weaponIndex)
      if (var10000 == null) {
         return null
      } else {
         val var11: GunData = this.getGunData(var10000)
         if (var11 == null) {
            return null
         } else if (this.computed().getPassengerWeaponStationBinding() != null
            && seatIndex == this.getPassengerWeaponStationControllerIndex()
            && !this.isPassengerWeaponStationWeapon(seatIndex, weaponIndex)
            && this.usesPassengerStationFrame(var11)) {
            if (STATION_FRAME_REUSE_REPORTED.add("${this.getType()}|$var10000")) {
               Mod.LOGGER
                  .error(
                     "Vehicle {} seat {}: weapon '{}' is authored on the weapon station's frame ({}) but is not the station's weapon; it cannot fire",
                     this.getType(),
                     seatIndex,
                     var10000,
                     var11.get(GunProp.SHOOT_POS).getTransform()
                  )
            }

            return null
         } else {
            return VehicleMuzzleFrame(
               var10000,
               this.getShootPos(entity, partialTicks),
               this.getShootVec(entity, partialTicks),
               this.getShootEffectPos(entity, partialTicks),
               this.getShootEffectVec(entity, partialTicks),
               this.resolveShotFrameReference(var10000, var11, partialTicks)
            )
         }
      }
   }

   private fun usesPassengerStationFrame(data: GunData): Boolean {
      val transform: java.lang.String = data.get(GunProp.SHOOT_POS).getTransform()
      return transform == "WeaponStation" || transform == "WeaponStationBarrel"
   }

   public fun resolveMuzzleFrame(weaponName: String, partialTicks: Float): VehicleMuzzleFrame? {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null)
         null
         else
         VehicleMuzzleFrame(
            weaponName,
            this.getShootPos(weaponName, partialTicks),
            this.getShootVec(weaponName, partialTicks),
            this.getShootEffectPos(weaponName, partialTicks),
            this.getShootEffectVec(weaponName, partialTicks),
            this.resolveShotFrameReference(weaponName, var10000, partialTicks)
         )
   }

   private fun resolveShotFrameReference(weaponName: String, data: GunData, partialTicks: Float): ShotFrameReference {
      val snapshot: VehicleAttachmentSnapshot = this.getVehicleAttachmentSnapshot(partialTicks)
      return ShotFrameReference(
         weaponName,
         data.firePositionSlot(),
         data.fireDirectionSlot(),
         data.firePositionAttachment(),
         data.fireDirectionAttachment(),
         data.fireEffectAttachment(),
         data.fireEffectDirectionAttachment(),
         snapshot.getSequence(),
         snapshot.getServerTick(),
         this.level().getGameTime()
      )
   }

   public fun getShootPosForHud(entity: Entity?, ticks: Float): Vec3 {
      val seatIndex: Int = this.getSeatIndex(entity)
      val var10000: java.lang.String = this.getGunName(seatIndex)
      if (var10000 != null) {
         if (StringsKt.startsWith$default(var10000, "AircraftStore:", false, 2, null)) {
            val var8: Vec3 = AircraftArmamentManager.activeLaunchPosition(this, var10000, ticks)
            if (var8 != null) {
               return var8
            }
         }
      }

      val data: GunData = this.getGunData(seatIndex)
      if (data != null) {
         var vec3: Vec3 = this.attachmentPosition(data.get(GunProp.SHOOT_POS).getHudOriginAttachment(), ticks)
         if (vec3 != null) {
            return vec3
         } else {
            vec3 = data.firePositionForHud()
            val var12: Vector4d = this.transformPosition(this.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), ticks), vec3.x, vec3.y, vec3.z)
            return Vec3(var12.x, var12.y, var12.z)
         }
      } else {
         val var14: Vec3 = this.getEyePosition(ticks)
         return var14
      }
   }

   public fun getShootDirectionForHud(entity: Entity, partialTicks: Float): Vec3 {
      val var10000: GunData = this.getGunData(this.getSeatIndex(entity))
      if (var10000 == null) {
         val var14: Vec3 = this.getViewVector(partialTicks)
         return var14
      } else {
         val stringOrVec3: Vec3 = this.attachmentDirection(var10000.get(GunProp.SHOOT_POS).getHudDirectionAttachment(), partialTicks)
         if (stringOrVec3 != null) {
            return stringOrVec3
         } else {
            val var10: StringOrVec3 = var10000.fireDirectionForHud()
            if (var10 == null) {
               return this.getViewVec(entity, partialTicks)
            } else if (var10.isString()) {
               val var10001: java.lang.String = var10.getString()
               return this.getVectorFromString(var10001, partialTicks, this.getSeatIndex(entity))
            } else {
               val var12: Vec3 = var10.getVec3()
               val worldPosition: Vector4d = this.transformPosition(
                  this.getTransformFromString(var10000.get(GunProp.SHOOT_POS).getTransform(), partialTicks),
                  var12.x + var10.getVec3().x,
                  var12.y + var10.getVec3().y,
                  var12.z + var10.getVec3().z
               )
               val worldPositionO: Vector4d = this.transformPosition(
                  this.getTransformFromString(var10000.get(GunProp.SHOOT_POS).getTransform(), partialTicks), var12.x, var12.y, var12.z
               )
               val var13: Vec3 = Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z)
                  .vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z))
                  .normalize()
               return var13
            }
         }
      }
   }

   public fun getShootVec(seatIndex: Int, ticks: Float): Vec3? {
      return this.getShootVec(this.getNthEntity(seatIndex), ticks)
   }

   public fun getShootVec(entity: Entity?, partialTicks: Float): Vec3 {
      val data: GunData = this.getGunData(this.getSeatIndex(entity))
      val var10000: Vec3 = this.attachmentDirection(if (data != null) data.fireDirectionAttachment() else null, partialTicks)
      return var10000 ?: VehicleVecUtils.INSTANCE.getShootVec(this, entity, partialTicks)
   }

   public fun getShootVec(weaponName: String, partialTicks: Float): Vec3 {
      val data: GunData = this.getGunData(weaponName)
      val var10000: Vec3 = this.attachmentDirection(if (data != null) data.fireDirectionAttachment() else null, partialTicks)
      return var10000 ?: VehicleVecUtils.INSTANCE.getShootVec(this, weaponName, partialTicks)
   }

   public fun getViewVec(entity: Entity, partialTicks: Float): Vec3 {
      label18: {
         var var6: java.lang.String
         label16: {
            val data: GunData = this.getGunData(this.getSeatIndex(entity))
            if (data != null) {
               val var10001: ShootPos = data.get(GunProp.SHOOT_POS)
               if (var10001 != null) {
                  var6 = var10001.getViewDirectionAttachment()
                  break label16
               }
            }

            var6 = null
         }

         val var10000: Vec3 = this.attachmentDirection(var6, partialTicks)
         return var10000 ?: VehicleVecUtils.INSTANCE.getViewVec(this, entity, partialTicks)
      }
   }

   public fun getViewPos(entity: Entity, partialTicks: Float): Vec3? {
      label18: {
         var var6: java.lang.String
         label16: {
            val data: GunData = this.getGunData(this.getSeatIndex(entity))
            if (data != null) {
               val var10001: ShootPos = data.get(GunProp.SHOOT_POS)
               if (var10001 != null) {
                  var6 = var10001.getViewAttachment()
                  break label16
               }
            }

            var6 = null
         }

         val var10000: Vec3 = this.attachmentPosition(var6, partialTicks)
         return var10000 ?: VehicleVecUtils.INSTANCE.getViewPos(this, entity, partialTicks)
      }
   }

   public fun getSeekVec(entity: Entity?, partialTicks: Float): Vec3? {
      label18: {
         var var6: java.lang.String
         label16: {
            val data: GunData = this.getGunData(this.getSeatIndex(entity))
            if (data != null) {
               val var10001: ShootPos = data.get(GunProp.SHOOT_POS)
               if (var10001 != null) {
                  var6 = var10001.getSeekDirectionAttachment()
                  break label16
               }
            }

            var6 = null
         }

         val var10000: Vec3 = this.attachmentDirection(var6, partialTicks)
         return var10000 ?: VehicleVecUtils.INSTANCE.getSeekVec(this, entity, partialTicks)
      }
   }

   public fun getSeekVec(seatIndex: Int, partialTicks: Float): Vec3? {
      return this.getSeekVec(this.getNthEntity(seatIndex), partialTicks)
   }

   public fun getShootEffectPos(entity: Entity?, partialTicks: Float): Vec3 {
      val data: GunData = this.getGunData(this.getSeatIndex(entity))
      var var10000: Vec3 = this.attachmentPosition(if (data != null) data.fireEffectAttachment() else null, partialTicks)
      if (var10000 == null) {
         var10000 = this.getShootPos(entity, partialTicks)
      }

      return var10000
   }

   public fun getShootEffectPos(weaponName: String, partialTicks: Float): Vec3 {
      val data: GunData = this.getGunData(weaponName)
      var var10000: Vec3 = this.attachmentPosition(if (data != null) data.fireEffectAttachment() else null, partialTicks)
      if (var10000 == null) {
         var10000 = this.getShootPos(weaponName, partialTicks)
      }

      return var10000
   }

   public fun getShootEffectVec(entity: Entity?, partialTicks: Float): Vec3 {
      val data: GunData = this.getGunData(this.getSeatIndex(entity))
      var var10000: Vec3 = this.attachmentDirection(if (data != null) data.fireEffectDirectionAttachment() else null, partialTicks)
      if (var10000 == null) {
         var10000 = this.getShootVec(entity, partialTicks)
      }

      return var10000
   }

   public fun getShootEffectVec(weaponName: String, partialTicks: Float): Vec3 {
      val data: GunData = this.getGunData(weaponName)
      var var10000: Vec3 = this.attachmentDirection(if (data != null) data.fireEffectDirectionAttachment() else null, partialTicks)
      if (var10000 == null) {
         var10000 = this.getShootVec(weaponName, partialTicks)
      }

      return var10000
   }

   public fun getSeekPos(entity: Entity?, partialTicks: Float): Vec3? {
      val var10000: GunData = this.getGunData(this.getSeatIndex(entity))
      return if (var10000 == null) null else this.attachmentPosition(var10000.get(GunProp.SHOOT_POS).getSeekAttachment(), partialTicks)
   }

   private fun attachmentPosition(name: String?, partialTicks: Float): Vec3? {
      if (name != null) {
         val var10000: java.lang.String = if (!StringsKt.isBlank(name)) name else null
         if (var10000 != null) {
            val var7: VehicleAttachmentSnapshot = this.getVehicleAttachmentSnapshot(partialTicks)
            val var10002: Vec3 = Vec3.ZERO
            return var7.point(var10000, var10002)
         }
      }

      return null
   }

   private fun attachmentDirection(name: String?, partialTicks: Float): Vec3? {
      if (name != null) {
         val var10000: java.lang.String = if (!StringsKt.isBlank(name)) name else null
         if (var10000 != null) {
            val var9: Vec3 = this.getVehicleAttachmentSnapshot(partialTicks).direction(var10000, Vec3(0.0, 0.0, 1.0))
            if (var9 == null) {
               return null
            }

            val var10: Vec3 = if (var9.lengthSqr() > 1.0E-12) var9 else null
            return if (var10 != null) var10.normalize() else null
         }
      }

      return null
   }

   public fun getPlayerLookAtEntityOnVehicle(shooter: Entity, entityReach: Double, partialTick: Float): Entity? {
      val eye: Vec3 = this.getShootPosForHud(shooter, partialTick)
      val distance: Double = entityReach * entityReach
      var hitResult: HitResult = TraceTool.pickNew(eye, 512.0, this)
      val viewVec: Vec3 = this.getViewVec(shooter, partialTick)
      val entityHitResult: EntityHitResult = ProjectileUtil.getEntityHitResult(
         this,
         eye,
         eye.add(viewVec.x * entityReach, viewVec.y * entityReach, viewVec.z * entityReach),
         this.getBoundingBox().expandTowards(viewVec.scale(entityReach)).inflate(1.0),
         VehicleEntity::getPlayerLookAtEntityOnVehicle$lambda$129,
         distance
      )
      if (entityHitResult != null) {
         hitResult = entityHitResult as HitResult
      }

      return if (hitResult.getType() === Type.ENTITY && entityHitResult != null) entityHitResult.getEntity() else null
   }

   public fun getProjectileVelocity(entity: Entity?): Float {
      return this.getProjectileVelocity(this.getGunData(this.getSeatIndex(entity)))
   }

   public fun getProjectileVelocity(seatIndex: Int): Float {
      return this.getProjectileVelocity(this.getGunData(seatIndex))
   }

   public fun getProjectileVelocity(weaponName: String): Float {
      return this.getProjectileVelocity(this.getGunData(weaponName))
   }

   public fun getProjectileVelocity(gunData: GunData?): Float {
      return if (gunData != null) gunData.get(GunProp.VELOCITY).doubleValue().toFloat() else 25.0F
   }

   public fun getProjectileGravity(entity: Entity?): Float {
      val var10000: GunData = this.getGunData(this.getSeatIndex(entity))
      return if (var10000 == null) 0.0F else var10000.get(GunProp.GRAVITY).doubleValue().toFloat()
   }

   public fun getProjectileGravity(seatIndex: Int): Float {
      val var10000: GunData = this.getGunData(seatIndex)
      return if (var10000 == null) 0.0F else var10000.get(GunProp.GRAVITY).doubleValue().toFloat()
   }

   public fun getProjectileGravity(weaponName: String): Float {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null) 0.0F else var10000.get(GunProp.GRAVITY).doubleValue().toFloat()
   }

   public fun getProjectileGravity(gunData: GunData?): Float {
      return if (gunData == null) 0.0F else gunData.get(GunProp.GRAVITY).doubleValue().toFloat()
   }

   public fun getProjectileSpread(entity: Entity?): Float {
      val var10000: GunData = this.getGunData(this.getSeatIndex(entity))
      return if (var10000 == null) 0.5F else var10000.get(GunProp.SPREAD).doubleValue().toFloat()
   }

   public fun getProjectileSpread(seatIndex: Int): Float {
      val var10000: GunData = this.getGunData(seatIndex)
      return if (var10000 == null) 0.5F else var10000.get(GunProp.SPREAD).doubleValue().toFloat()
   }

   public fun getProjectileSpread(weaponName: String): Float {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null) 0.5F else var10000.get(GunProp.SPREAD).doubleValue().toFloat()
   }

   public fun getProjectileSpread(gunData: GunData?): Float {
      return if (gunData == null) 0.5F else gunData.get(GunProp.SPREAD).doubleValue().toFloat()
   }

   public fun passengerWeaponAutoAimFormUuid(uuid: String?, pLiving: LivingEntity) {
      val var10000: Level = this.level()
      var target: Entity = EntityFindUtil.findEntity(var10000, uuid)
      if (target != null) {
         if (target.getVehicle() != null) {
            target = target.getVehicle()
         }

         val targetPos: Vec3 = target.getBoundingBox().getCenter()
         var targetVel: Vec3 = target.getDeltaMovement()
         if (target is LivingEntity) {
            targetVel = targetVel.add(0.0, (target as LivingEntity).getAttributeValue(ForgeMod.ENTITY_GRAVITY.get() as Attribute), 0.0)
         }

         if (target is Player) {
            targetVel = targetVel.multiply(2.0, 1.0, 2.0)
         }

         val var9: Vec3 = this.getShootPos(pLiving as Entity, 1.0F)
            .subtract(this.getShootVec(pLiving as Entity, 1.0F).scale(this.getShootPos(pLiving as Entity, 1.0F).distanceTo(pLiving.position())))
         this.passengerWeaponAutoAimFormVector(
            RangeTool.calculateFiringSolution(
               var9, targetPos, targetVel, this.getProjectileVelocity(pLiving as Entity).toDouble(), this.getProjectileGravity(pLiving as Entity).toDouble()
            )
         )
      }
   }

   public fun passengerWeaponAutoAimFormVector(shootVec: Vec3) {
      val ySpeed: Float = this.getPassengerWeaponYSpeed()
      val xSpeed: Float = this.getPassengerWeaponXSpeed()
      val diffY: Float = Mth.wrapDegrees.toFloat()(
         -VehicleVecUtils.getYRotFromVector(shootVec) + VehicleVecUtils.getYRotFromVector(this.getPassengerWeaponStationVector(1.0F))
      )
      val diffX: Float = Mth.wrapDegrees.toFloat()(
         -VehicleVecUtils.getXRotFromVector(shootVec) + VehicleVecUtils.getXRotFromVector(this.getPassengerWeaponStationVector(1.0F))
      )
      this.turretTurnSound(diffX, diffY, 0.95F)
      val stopped: FloatArray = this.stopPassengerWeaponSlew(
         this.gunYRot,
         this.gunXRot,
         Mth.clamp(this.gunYRot - Mth.clamp(diffY, -ySpeed, ySpeed), -this.getPassengerWeaponMaxYaw(), -this.getPassengerWeaponMinYaw()),
         Mth.clamp(this.gunXRot + Mth.clamp(diffX, -xSpeed, xSpeed), -this.getPassengerWeaponMaxPitch(), -this.getPassengerWeaponMinPitch())
      )
      this.gunXRot = stopped[1]
      this.gunYRot = stopped[0]
   }

   public fun adjustWeaponControllerAngle() {
      val entity: Entity = this.getNthEntity(this.getPassengerWeaponStationControllerIndex())
      val pos: Vec3 = this.getPassengerWeaponStationBarrelPosition()
      if (entity != null && pos != null) {
         val aimPos: Vec3 = this.getBoundingBox().getCenter().add(entity.getViewVector(1.0F).scale(512.0))
         val worldPosition: Vector4d = this.transformPosition(this.getGunTransform(1.0F), pos.x, pos.y, pos.z)
         val aimVec: Vec3 = Vec3(worldPosition.x, worldPosition.y, worldPosition.z).vectorTo(aimPos)
         this.passengerWeaponAutoAimFormVector(aimVec)
      }

      if (entity == null) {
         this.gunYRot = this.gunYRot + this.turretYRotLock
      }
   }

   public open fun destroy() {
      this.vehicleDestructionLifecycleService.destroyBase()
   }

   public open fun allowsTurretEjection(): Boolean {
      return true
   }

   public fun destroy(context: VehicleDestructionContext) {
      this.vehicleDestructionLifecycleService.destroy(context)
   }

   public fun deathFireball(): Boolean {
      return this.computed().getDeathChargeKg() > 0.0 && TntBlast.active(this.computed().getDeathChargeKg())
   }

   public fun defaultDestructionContext(): VehicleDestructionContext {
      val var10000: VehicleDestructionContext = VehicleDestructionContext.builder()
         .directSource(this)
         .attacker(this.getLastAttacker())
         .explosionCause(Mod.Companion.loc("vehicle_destruction"))
         .wreckVisual(ForgeRegistries.ENTITY_TYPES.getKey(this.getType()))
         .build()
      return var10000
   }

   public fun vehicleExplosion(destroyInfo: DestroyInfo) {
      this.vehicleDestructionLifecycleService.vehicleExplosion(destroyInfo)
   }

   public fun vehicleExplosion(destroyInfo: DestroyInfo, context: VehicleDestructionContext) {
      this.vehicleDestructionLifecycleService.vehicleExplosion(destroyInfo, context)
   }

   public fun createCustomExplosion(): Builder {
      return CustomExplosion.Builder(this).tntEquivalent(0.0).attacker(this.getLastAttacker())
   }

   public fun createCustomExplosion(context: VehicleDestructionContext): Builder {
      var var10000: Entity = context.directSource()
      if (var10000 == null) {
         var10000 = this
      }

      val var3: CustomExplosion.Builder = CustomExplosion.Builder(var10000).source(var10000).attacker(context.attacker())
      var var10001: Vec3 = context.gameplayPosition()
      if (var10001 == null) {
         var10001 = Vec3(this.getX(), this.getEyeY(), this.getZ())
      }

      return var3.position(var10001).tntEquivalent(0.0)
   }

   protected fun crashPassengers() {
      for (Entity entity : this.getPassengers()) {
         if (entity is LivingEntity) {
            var var10000: LivingEntity = (LivingEntity)VehicleConfig.AIR_CRASH_EXPLOSION_COUNT.get()
            val var3: Int = (var10000 as java.lang.Number).intValue()

            for (int var4 = 0; var4 < var3; var4++) {
               val tempAttacker: Entity = if (entity === this.getLastAttacker()) null else this.getLastAttacker()
               (entity as LivingEntity).invulnerableTime = 0
               var10000 = entity as LivingEntity
               val var10001: RegistryAccess = this.level().registryAccess()
               var10000.hurt(
                  ModDamageTypes.causeAirCrashDamage(var10001, null, tempAttacker),
                  (float)(VehicleConfig.AIR_CRASH_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue()
               )
            }
         }
      }
   }

   internal fun invokeCrashPassengers() {
      this.crashPassengers()
   }

   protected fun explodePassengers() {
      for (Entity entity : this.getPassengers()) {
         if (entity is LivingEntity) {
            var var10000: LivingEntity = (LivingEntity)VehicleConfig.SELF_EXPLOSION_COUNT.get()
            val var3: Int = (var10000 as java.lang.Number).intValue()

            for (int var4 = 0; var4 < var3; var4++) {
               val tempAttacker: Entity = if (entity === this.getLastAttacker()) null else this.getLastAttacker()
               (entity as LivingEntity).invulnerableTime = 0
               var10000 = entity as LivingEntity
               val var10001: RegistryAccess = this.level().registryAccess()
               var10000.hurt(
                  ModDamageTypes.causeVehicleExplosionDamage(var10001, null, tempAttacker),
                  (float)(VehicleConfig.SELF_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue()
               )
            }
         }
      }
   }

   internal fun invokeExplodePassengers() {
      this.explodePassengers()
   }

   internal fun sampleTurretWreckImpulseNoise(): Double {
      return this.random.triangle(0.0, 0.20673)
   }

   internal fun applyTrackGroundMotion(engineInfo: Track) {
      this.vehicleGroundMotionService.stepTrack(engineInfo)
   }

   internal fun applyWheelGroundMotion(engineInfo: Wheel) {
      this.vehicleGroundMotionService.stepWheel(engineInfo)
   }

   public open fun travel() {
      this.vehicleFlightController.beginTick()
      if (this.passengers.isEmpty()) {
         val computed: VehicleExternalDriver = VehicleExternalDriver.Companion.of(this)
         if (computed != null) {
            computed.applyControls(this)
         } else {
            this.processInput((short)0)
            this.setMouseMoveSpeedX(0.0F)
            this.setMouseMoveSpeedY(0.0F)
         }
      }

      val var7: DefaultVehicleData = this.computed()
      val engineType: EngineType = var7.getEngineType()
      val hadEngineInfo: Boolean = this.engineInfo != null
      val engineConfigurationChanged: Boolean = this.vehicleEngineRuntime.bind(var7, engineType, var7.getEngineInfo(), this.engineInfo)
      if (engineConfigurationChanged) {
         this.engineInfo = this.vehicleEngineRuntime.getEngine()
      }

      this.tickFixedWingLandingGear()
      this.tickFixedWingWingSweep()
      if (!this.isWreck()
         || this.getVehicleType() != VehicleType.AIRPLANE && this.getVehicleType() != VehicleType.HELICOPTER
         || !this.vehicleFlightController.apply(null)) {
         val fixedWingStrategy: FixedWingFlightStrategy = if ((this as? FixedWingFlightStrategyProvider) != null)
            (this as? FixedWingFlightStrategyProvider).createFixedWingFlightStrategy(this)
            else
            null
         if (fixedWingStrategy == null || !this.vehicleFlightController.apply(fixedWingStrategy)) {
            if (var7.getDriveAuthority() || engineType != EngineType.WHEEL && engineType != EngineType.TRACK && engineType != EngineType.WHEELCHAIR) {
               if (engineType === EngineType.EMPTY) {
                  this.vehicleFlightController.apply(null)
               } else if (engineType === EngineType.FIXED) {
                  this.vehicleFlightController.apply(null)
                  this.fixedEngine()
               } else if (!this.vehicleFlightController.apply(this.resolveVehicleFlightStrategy())) {
                  if (hadEngineInfo && !engineConfigurationChanged) {
                     if (this.engineInfo != null) {
                        this.engineInfo.work(this)
                     }
                  }
               }
            } else {
               this.setDeltaMovement(Vec3(0.0, this.getDeltaMovement().y, 0.0))
               this.setTargetSpeed(0.0)
               this.setPower(0.0F)
               this.vehicleFlightController.apply(null)
            }
         }
      }
   }

   public fun resolveVehicleFlightStrategy(): VehicleFlightStrategy? {
      val var10000: VehicleFlightStrategyProvider = this as? VehicleFlightStrategyProvider
      if ((this as? VehicleFlightStrategyProvider) != null) {
         val var1: VehicleFlightStrategy = var10000.createVehicleFlightStrategy(this)
         if (var1 != null) {
            return var1
         }
      }

      return if ((this as? FixedWingFlightStrategyProvider) != null) (this as? FixedWingFlightStrategyProvider).createFixedWingFlightStrategy(this) else null
   }

   public fun isFixedWingFlightVehicle(): Boolean {
      return this is FixedWingFlightStrategyProvider
   }

   public fun hasFixedWingLandingGear(): Boolean {
      if (!this.isFixedWingFlightVehicle()) {
         return false
      } else {
         val var10000: JsonElement = this.computed().getEngineInfo().get("HasGear")
         if (var10000 == null) {
            return false
         } else {
            return var10000.isJsonPrimitive() && var10000.getAsJsonPrimitive().isBoolean() && var10000.getAsBoolean()
         }
      }
   }

   public fun requestFixedWingLandingGearToggle(operator: Player): Boolean {
      if (!this.level().isClientSide
         && !this.isWreck()
         && operator.isAlive()
         && operator.getVehicle() === this
         && this.getSeatIndex(operator as Entity) == 0
         && this.hasFixedWingLandingGear()
         && this.vehicleActionController.allowsMovement()
         && this.vehicleActionController.allowsFire()
         && FixedWingLandingGear.canToggle(this.getSynchedGearRot(), this.onGround(), this.getGearUp())) {
         this.setGearUp(!this.getGearUp())
         return true
      } else {
         return false
      }
   }

   private fun tickFixedWingLandingGear() {
      if (this.isFixedWingFlightVehicle()) {
         val available: Boolean = this.hasFixedWingLandingGear()
         if (!this.level().isClientSide) {
            var var10000: Boolean
            label60: {
               var var3: Float = this.getSynchedGearRot()
               if (!java.lang.Float.isInfinite(var3) && !java.lang.Float.isNaN(var3)) {
                  var3 = this.getSynchedGearRot()
                  if (0.0F <= var3 && var3 <= 1.0F) {
                     var10000 = true
                     break label60
                  }
               }

               var10000 = false
            }

            if (!available || !var10000) {
               this.setGearUp(false)
            }

            this.setSynchedGearRot(if (available) FixedWingLandingGear.nextFraction(this.getSynchedGearRot(), this.getGearUp(), this.onGround()) else 0.0F)
         }

         var var10001: Float
         label49: {
            if (available) {
               val var4: Float = this.getSynchedGearRot()
               if (!java.lang.Float.isInfinite(var4) && !java.lang.Float.isNaN(var4)) {
                  var10001 = RangesKt.coerceIn(this.getSynchedGearRot(), 0.0F, 1.0F)
                  break label49
               }
            }

            var10001 = 0.0F
         }

         this.gearRot = var10001
      }
   }

   public fun fixedWingSweepProfile(): FixedWingSweepProfile? {
      val var1: VehicleFlightStrategy = this.resolveVehicleFlightStrategy()
      val var10000: FixedWingFlightStrategy = var1 as? FixedWingFlightStrategy
      if ((var1 as? FixedWingFlightStrategy) != null) {
         val var2: FixedWingHandlingProfile = var10000.getHandling()
         if (var2 != null) {
            return var2.getWingSweep()
         }
      }

      return null
   }

   public fun hasVariableWingSweep(): Boolean {
      return this.fixedWingSweepProfile() != null
   }

   public fun isWingSweepSwept(): Boolean {
      val var10000: Any = this.entityData.get(WING_SWEEP_SWEPT)
      return var10000 as java.lang.Boolean
   }

   public fun requestFixedWingWingSweepToggle(operator: Player): Boolean {
      val var10000: FixedWingSweepProfile = this.fixedWingSweepProfile()
      if (var10000 == null) {
         return false
      } else if (!this.level().isClientSide
         && !this.isWreck()
         && operator.isAlive()
         && operator.getVehicle() === this
         && this.getSeatIndex(operator as Entity) == 0
         && this.vehicleActionController.allowsMovement()
         && FixedWingWingSweep.canToggle(this.getSynchedWingSweep())) {
         val targetSwept: Boolean = !this.isWingSweepSwept()
         this.setWingSweepSwept(targetSwept)
         this.level().playSound(null, this, if (targetSwept) SoundEvents.PISTON_EXTEND else SoundEvents.PISTON_CONTRACT, this.getSoundSource(), 0.65F, 0.72F)
         val targetDegrees: Double = if (targetSwept) var10000.getMaxSweepDegrees() else var10000.getMinSweepDegrees()
         val var11: java.lang.String
         if (java.lang.Math.abs(targetDegrees - java.lang.Math.rint(targetDegrees)) < 0.05) {
            var11 = "${java.lang.Math.rint(targetDegrees).toInt()}°"
         } else {
            val var8: Locale = Locale.ROOT
            val var10: Array<Any> = new Object[]{targetDegrees}
            var11 = java.lang.String.format(var8, "%.1f°", Arrays.copyOf(var10, var10.length))
         }

         operator.displayClientMessage(Component.literal(if (targetSwept) "Wings sweeping back ($var11)" else "Wings extending ($var11)") as Component, true)
         return true
      } else {
         return false
      }
   }

   private fun tickFixedWingWingSweep() {
      if (this.isFixedWingFlightVehicle()) {
         val profile: FixedWingSweepProfile = this.fixedWingSweepProfile()
         val available: Boolean = profile != null
         if (!this.level().isClientSide) {
            val previous: Float = this.getSynchedWingSweep()
            val valid: Boolean = !java.lang.Float.isInfinite(previous) && !java.lang.Float.isNaN(previous) && 0.0F <= previous && previous <= 1.0F
            if (!available || !valid) {
               this.setWingSweepSwept(false)
            }

            val var10000: Float
            if (available) {
               val var10001: Boolean = this.isWingSweepSwept()
               var10000 = FixedWingWingSweep.nextFraction(previous, var10001, profile.getTravelPerTick().toFloat())
            } else {
               var10000 = 0.0F
            }

            this.setSynchedWingSweep(var10000)
            if (available && valid && !this.isWreck() && (previous < 1.0F && var10000 == 1.0F || previous > 0.0F && var10000 == 0.0F)) {
               this.level().playSound(null, this, SoundEvents.IRON_TRAPDOOR_CLOSE, this.getSoundSource(), 0.3F, 0.75F)
            }
         }

         var var7: Float
         label66: {
            if (available) {
               val var6: Float = this.getSynchedWingSweep()
               if (!java.lang.Float.isInfinite(var6) && !java.lang.Float.isNaN(var6)) {
                  var7 = RangesKt.coerceIn(this.getSynchedWingSweep(), 0.0F, 1.0F)
                  break label66
               }
            }

            var7 = 0.0F
         }

         this.wingSweep = var7
      }
   }

   public fun getVehicleFlightInstrumentSnapshot(partialTicks: Float): VehicleFlightInstrumentSnapshot {
      return this.vehicleFlightController.snapshot(partialTicks)
   }

   public fun getVehicleFlightPresentationSnapshot(partialTicks: Float): VehicleFlightInstrumentSnapshot {
      return this.vehicleFlightController.presentationSnapshot(partialTicks)
   }

   public fun getVehicleFlightControlSurfaceSnapshot(partialTicks: Float): FixedWingControlSurfaceSnapshot? {
      if (this.level().isClientSide && FarVehicleCopies.isCopy(this)) {
         val var3: FarVehiclePresentation = FarVehicleCopies.frame(this)
         if (var3 != null) {
            val var4: FarFixedWingVisualState = var3.getFixedWingControls()
            if (var4 != null) {
               return FixedWingControlSurfaceSnapshot(
                  var4.getServerTick(),
                  var4.getElevator(),
                  var4.getAileron(),
                  var4.getRudder(),
                  var4.getAirbrake(),
                  RangesKt.coerceIn(var4.getThrottle().toFloat(), 0.0F, 1.0F),
                  var4.getAfterburner(),
                  false,
                  128,
                  null
               )
            }
         }

         return null
      } else {
         return this.vehicleFlightController.controlSurfacePresentationSnapshot(partialTicks)
      }
   }

   public fun readVehicleFlightInstrumentPayload(): String {
      val var10000: Any = this.entityData.get(VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT)
      return var10000 as java.lang.String
   }

   public fun publishVehicleFlightInstrumentPayload(payload: String) {
      this.publishTextSnapshot(VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT, "vehicle_flight_snapshot", payload)
   }

   public fun applyVehicleFlightMotion(motion: Vec3, clientTelemetry: Boolean) {
      if (!this.isFixedWingFlightVehicle() || this.hasFiniteFixedWingMotion(motion)) {
         this.setDeltaMovement(motion)
         this.deltaMovementO = motion
         val horizontal: Double = motion.horizontalDistance()
         this.lastTickSpeed = horizontal
         this.lastTickVerticalSpeed = motion.y
         if (clientTelemetry) {
            this.absoluteSpeedO = horizontal
            this.absoluteSpeedLerp = horizontal
            this.absoluteSpeed = horizontal
         }
      }
   }

   public fun applyVehicleFlightAttitude(yaw: Float, pitch: Float, bodyRoll: Float) {
      if (java.lang.Float.isInfinite(yaw)
         || java.lang.Float.isNaN(yaw)
         || java.lang.Float.isInfinite(pitch)
         || java.lang.Float.isNaN(pitch)
         || java.lang.Float.isInfinite(bodyRoll)
         || java.lang.Float.isNaN(bodyRoll)) {
         throw IllegalArgumentException("Flight attitude must be finite".toString())
      } else {
         label127: {
            if (this.level().isClientSide) {
               this.yRotO = this.getYRot()
               this.xRotO = this.getXRot()
               this.prevRoll = this.roll
            }

            val var6: Int = this.boundsBatch++

            try {
               this.setYRot(yaw)
               this.setXRot(pitch)
               this.setZRot(bodyRoll)
               if (this.isFixedWingFlightVehicle() || this.getVehicleType() === VehicleType.HELICOPTER) {
                  this.setYRot(VehicleFlightAttitude.INSTANCE.wrap(this.getYRot()))
                  this.setXRot(VehicleFlightAttitude.INSTANCE.wrap(this.getXRot()))
                  this.setZRot(VehicleFlightAttitude.INSTANCE.wrap(this.roll))
                  this.yRotO = VehicleFlightAttitude.INSTANCE.alignedPrevious(this.yRotO, this.getYRot())
                  this.xRotO = VehicleFlightAttitude.INSTANCE.alignedPrevious(this.xRotO, this.getXRot())
                  this.prevRoll = VehicleFlightAttitude.INSTANCE.alignedPrevious(this.prevRoll, this.roll)
               }
            } catch (var8: java.lang.Throwable) {
               this.boundsBatch += -1
               if (this.boundsBatch == 0 && this.boundsPending) {
                  this.boundsPending = false
                  this.refreshPhysicalCollisionBounds()
               }
            }

            this.boundsBatch += -1
            if (this.boundsBatch == 0 && this.boundsPending) {
               this.boundsPending = false
               this.refreshPhysicalCollisionBounds()
            }
         }
      }
   }

   public open fun usesRotorCoupledHelicopterControls(): Boolean {
      return false
   }

   public fun helicopterEngineLoad(): Float {
      val p: Float = java.lang.Math.abs(this.getPower())
      return RangesKt.coerceIn(if (this.usesRotorCoupledHelicopterControls()) p / 0.12F else p, 0.0F, 1.0F)
   }

   public fun getRotorCoupledHelicopterControlEpoch(): Long {
      return this.rotorCoupledHelicopterControlEpoch
   }

   public fun getVehicleFlightControlBits(): Short {
      return this.getVehicleInputBits()
   }

   private fun clearFlightPilotControls() {
      this.clearFixedWingPilotControls()
      if (!this.level().isClientSide && this.usesRotorCoupledHelicopterControls()) {
         this.processInput((short)0)
         this.mouseInput(0.0, 0.0)
         this.setHoverMode(false)
         this.rotorCoupledHelicopterControlEpoch = if (this.rotorCoupledHelicopterControlEpoch == java.lang.Long.MAX_VALUE)
            0L
            else
            this.rotorCoupledHelicopterControlEpoch + 1L
      }
   }

   public fun prepareRotorCoupledHelicopterDrive(): Boolean {
      if (!this.level().isClientSide && this.usesRotorCoupledHelicopterControls()) {
         val var3: EngineInfo = this.engineInfo
         val var10000: EngineInfo.Helicopter = this.engineInfo as? EngineInfo.Helicopter
         if ((this.engineInfo as? EngineInfo.Helicopter) == null) {
            return false
         } else {
            if (var10000 !is EngineInfo.Aircraft) {
               val var2: Double = var10000.getEnergyCostRate()
               if (!java.lang.Double.isInfinite(var2)
                  && !java.lang.Double.isNaN(var2)
                  && !(var10000.getEnergyCostRate() < 0.0)
                  && !(var10000.getEnergyCostRate() > 2.147483647E9)) {
                  val var4: Float = var10000.getPitchSpeed()
                  if (!java.lang.Float.isInfinite(var4) && !java.lang.Float.isNaN(var4)) {
                     val var5: Float = var10000.getPitchSpeed()
                     if (0.0F <= var5 && var5 <= 1.0F) {
                        val var6: Float = var10000.getYawSpeed()
                        if (!java.lang.Float.isInfinite(var6) && !java.lang.Float.isNaN(var6)) {
                           val var7: Float = var10000.getYawSpeed()
                           if (0.0F <= var7 && var7 <= 1.0F) {
                              val var8: Float = var10000.getRollSpeed()
                              if (!java.lang.Float.isInfinite(var8) && !java.lang.Float.isNaN(var8)) {
                                 val var9: Float = var10000.getRollSpeed()
                                 if (0.0F <= var9 && var9 <= 1.0F) {
                                    if (this.isInFluidType() && this.tickCount % 4 == 0 && VehicleVecUtils.getSubmergedHeight(this) > 0.5 * this.getBbHeight()) {
                                       val var10001: RegistryAccess = this.level().registryAccess()
                                       val var10002: Entity = this
                                       var var10003: Entity = this.getNthEntity(0)
                                       if (var10003 == null) {
                                          var10003 = this
                                       }

                                       this.hurt(
                                          ModDamageTypes.causeVehicleStrikeDamage(var10001, var10002, var10003),
                                          6.0F + (float)(20.0 * (this.lastTickSpeed - 0.4) * (this.lastTickSpeed - 0.4))
                                       )
                                       this.crash = true
                                    }

                                    return !this.isWreck()
                                       && this.getHealth() > 0.1F * this.getMaxHealth()
                                       && this.hasOperationalPower(var10000.getEnergyCostRate().toInt())
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            return false
         }
      } else {
         return false
      }
   }

   public fun applyRotorCoupledHelicopterPresentation(rotorPower: Double, engineDriving: Boolean): Boolean {
      if (!this.level().isClientSide
         && this.usesRotorCoupledHelicopterControls()
         && !java.lang.Double.isInfinite(rotorPower)
         && !java.lang.Double.isNaN(rotorPower)
         && 0.0 <= rotorPower
         && rotorPower <= 1.0) {
         val startVolume: EngineInfo = this.engineInfo
         val var10000: EngineInfo.Helicopter = this.engineInfo as? EngineInfo.Helicopter
         if ((this.engineInfo as? EngineInfo.Helicopter) == null) {
            return false
         } else {
            if (var10000 !is EngineInfo.Aircraft) {
               val gain: Double = var10000.getEnergyCostRate()
               if (!java.lang.Double.isInfinite(gain)
                  && !java.lang.Double.isNaN(gain)
                  && !(var10000.getEnergyCostRate() < 0.0)
                  && !(var10000.getEnergyCostRate() > 2.147483647E9)) {
                  if (engineDriving && !this.engineStart) {
                     val var7: java.lang.Float = var10000.getEngineSoundVolume()
                     val it: Float = var7.floatValue()
                     val var13: java.lang.Float = if (!java.lang.Float.isInfinite(it) && !java.lang.Float.isNaN(it) && it >= 0.0F) var7 else null
                     val var12: Float = RangesKt.coerceAtMost((var13 ?: 0.0F) * 0.12F, 1.0F)
                     if (var12 > 0.0F) {
                        this.level().playSound(null, this, var10000.getEngineStartSound(), this.getSoundSource(), var12, 1.0F)
                     }
                  }

                  this.engineStart = engineDriving
                  this.engineStartOver = engineDriving && rotorPower > 0.0
                  this.setPower((rotorPower * 0.12).toFloat())
                  this.setSynchedPropellerRot(this.getPower())
                  this.advanceHelicopterRotorDegrees(225.0F * this.getSynchedPropellerRot())
                  if (engineDriving) {
                     this.consumeOperationalPower((int)(var10000.getEnergyCostRate() * rotorPower))
                  }

                  return true
               }
            }

            return false
         }
      } else {
         return false
      }
   }

   public fun advanceHelicopterRotorDegrees(stepDegrees: Float) {
      if (!java.lang.Float.isInfinite(stepDegrees) && !java.lang.Float.isNaN(stepDegrees)) {
         val next: Float = this.propellerRot + stepDegrees
         val wrapped: Float = Mth.positiveModulo(this.propellerRot + stepDegrees, 360.0F)
         this.propellerRotO += wrapped - next
         this.propellerRot = wrapped
      }
   }

   public fun applyHelicopterControlLifecycleForFlightStrategy(): Boolean {
      if (this.level().isClientSide) {
         return false
      } else {
         val var2: EngineInfo = this.engineInfo
         val var10000: EngineInfo.Helicopter = this.engineInfo as? EngineInfo.Helicopter
         if ((this.engineInfo as? EngineInfo.Helicopter) == null) {
            return false
         } else {
            VehicleEngineUtils.helicopterControlLifecycle(this, var10000)
            return true
         }
      }
   }

   public fun createVehicleFlightInputContext(): VehicleFlightInputContext {
      val fixedWing: Boolean = this.isFixedWingFlightVehicle()
      val var10002: Long = this.level().getGameTime()
      val var10003: Short = this.getVehicleInputBits()
      val var10004: Double = this.getMouseMoveSpeedX()
      val var10005: Double = this.getMouseMoveSpeedY()
      val var10006: Vec3 = this.deltaMovementO
      val var10007: Vec3 = this.getDeltaMovement()
      val var10008: Vec3 = this.getViewVector(1.0F)
      val var10009: Vec3 = this.getUpVec(1.0F)
      val var10010: Double = this.getPower()
      val var10011: ImmutableList = this.passengers
      val var2: Boolean = !(var10011 as java.util.Collection).isEmpty()
      val var10012: Boolean = this.isWreck()
      val var10013: Boolean = this.getHoverMode()
      val var10014: Double = this.computed().getGravity()
      val var10015: Vec3 = this.getDeltaMovement()
      return VehicleFlightInputContext(
         var10002,
         var10003,
         var10004,
         var10005,
         var10006,
         var10007,
         var10008,
         var10009,
         var10010,
         var2,
         var10012,
         var10013,
         var10014,
         var10015,
         if (this.forwardInputDown() && !this.backInputDown()) 1.0 else 0.0,
         -this.getMouseMoveSpeedY(),
         if (this.rightInputDown() && !this.leftInputDown()) 1.0 else (if (this.leftInputDown() && !this.rightInputDown()) -1.0 else 0.0),
         this.getMouseMoveSpeedX(),
         this.sprintInputDown(),
         this.downInputDown() || this.backInputDown(),
         this.onGround(),
         this.isInFluidType(),
         this.getYRot(),
         this.getXRot(),
         this.roll,
         this.currentFixedWingThrottleAxis(),
         if (fixedWing) 0.0 else -this.getMouseMoveSpeedY(),
         if (fixedWing) 0.0 else this.getMouseMoveSpeedX(),
         if (this.rightInputDown() && !this.leftInputDown()) 1.0 else (if (this.leftInputDown() && !this.rightInputDown()) -1.0 else 0.0),
         false,
         this.downInputDown(),
         !fixedWing && this.upInputDown()
      )
   }

   protected open fun applyUnoccupiedParkingBrake() {
      if (!this.isFixedWingFlightVehicle()) {
         if (!this.level().isClientSide && !this.isWreck()) {
            val var10000: ImmutableList = this.passengers
            if ((var10000 as java.util.Collection).isEmpty() && VehicleExternalDriver.Companion.of(this) == null) {
               if (!this.computed().getParkingBrakeWhenUnoccupied()) {
                  return
               }

               if (this.onGround() && !this.isInFluidType()) {
                  this.setForwardInputDown(false)
                  this.setBackInputDown(false)
                  this.setLeftInputDown(false)
                  this.setRightInputDown(false)
                  this.setTargetSpeed(0.0)
                  this.setPower(0.0F)
                  val motion: Vec3 = this.getDeltaMovement()
                  if (java.lang.Math.abs(motion.x) > 1.0E-4 || java.lang.Math.abs(motion.z) > 1.0E-4) {
                     this.setDeltaMovement(Vec3(0.0, motion.y, 0.0))
                  }

                  return
               }

               return
            }
         }
      }
   }

   public open fun getEngineSoundVolume(): Float {
      val computed: DefaultVehicleData = this.computed()
      if (!this.isFixedWingFlightVehicle()) {
         val var11: EngineType = computed.getEngineType()
         if (var11 === EngineType.EMPTY || var11 === EngineType.FIXED) {
            return 0.0F
         } else if (this.engineInfo == null) {
            return 0.0F
         } else {
            val var12: EngineInfo = this.engineInfo
            var var14: Float
            switch (VehicleEntity.WhenMappings.$EnumSwitchMapping$6[engineType.ordinal()]) {
               case 1:
                  var14 = Math.max(Mth.abs(this.getPower()), Mth.abs(1.4F * this.getDeltaRot())) * var12.getEngineSoundVolume()
                  break
               case 2:
                  var14 = this.getSynchedPropellerRot() * var12.getEngineSoundVolume()
                  break
               default:
                  var14 = Mth.abs(this.getPower()) * var12.getEngineSoundVolume()
            }

            return var14
         }
      } else {
         var var10000: Float
         label70: {
            val engineInfo: JsonElement = computed.getEngineInfo().get("EngineSoundVolume")
            if (engineInfo != null) {
               val var4: JsonElement = if (engineInfo.isJsonPrimitive() && engineInfo.getAsJsonPrimitive().isNumber()) engineInfo else null
               if (var4 != null) {
                  val var13: java.lang.Float = var4.getAsFloat()
                  val it: Float = var13.floatValue()
                  val itx: java.lang.Float = if (!java.lang.Float.isInfinite(it) && !java.lang.Float.isNaN(it) && it >= 0.0F) var13 else null
                  if (itx != null) {
                     var10000 = itx
                     break label70
                  }
               }
            }

            var10000 = 0.4F
         }

         return this.fixedWingEngineSoundPower() * var10000
      }
   }

   public fun getVehicleTransform(ticks: Float): Matrix4d {
      val transformV: Matrix4d = this.getVehicleYOffsetTransform(ticks)
      val worldPosition: Vector4d = this.transformPosition(Matrix4d(), 0.0, -this.getRotateOffsetHeight(), 0.0)
      transformV.translate(worldPosition.x, worldPosition.y, worldPosition.z)
      return this.applyVehiclePoseExtension(transformV, ticks)
   }

   public fun getVehicleTransformWithCustomPitch(ticks: Float): Matrix4d {
      val transformV: Matrix4d = this.getVehicleYOffsetTransform(ticks)
      val worldPosition: Vector4d = this.transformPosition(Matrix4d(), 0.0, -this.getRotateOffsetHeight(), 0.0)
      transformV.translate(worldPosition.x, worldPosition.y, worldPosition.z)
      transformV.rotate(Axis.XP.rotationDegrees(this.getTurretCustomPitch()) as Quaternionfc)
      return this.applyVehiclePoseExtension(transformV, ticks)
   }

   public fun getVehicleYOffsetTransform(partialTicks: Float): Matrix4d {
      return if (!this.getFlightStrategyOwnsAttitudeThisTick() && this.resolveVehiclePoseProvider() != null)
         this.getVehiclePoseSnapshot(partialTicks).applyBaseAttitude(VehicleVecUtils.INSTANCE.getVehicleYawOffsetTransform(this, partialTicks))
         else
         VehicleVecUtils.INSTANCE.getVehicleYOffsetTransform(this, partialTicks)
   }

   public fun getVehicleFlatTransform(partialTicks: Float): Matrix4d {
      return VehicleVecUtils.INSTANCE.getVehicleFlatTransform(this, partialTicks)
   }

   public fun getClientVehicleTransform(partialTicks: Float): Matrix4d {
      if (!this.getFlightStrategyOwnsAttitudeThisTick() && this.resolveVehiclePoseProvider() != null) {
         val pose: VehiclePoseSnapshot = this.getVehiclePoseSnapshot(partialTicks)
         val transform: Matrix4d = VehicleVecUtils.INSTANCE.getClientVehicleYawOffsetTransform(this, partialTicks)
         transform.rotate(Axis.XP.rotationDegrees((float)(pose.getBasePitchDegrees().toDouble() + ClientMouseHandler.freeCameraPitch)) as Quaternionfc)
         return pose.applyExtension(transform, this.getRotateOffsetHeight())
      } else {
         return VehicleVecUtils.INSTANCE.getClientVehicleTransform(this, partialTicks)
      }
   }

   private fun applyVehiclePoseExtension(transform: Matrix4d, partialTicks: Float): Matrix4d {
      if (this.getFlightStrategyOwnsAttitudeThisTick()) {
         return transform
      } else {
         return if (this.resolveVehiclePoseProvider() == null)
            transform
            else
            this.getVehiclePoseSnapshot(partialTicks).applyExtension(transform, this.getRotateOffsetHeight())
      }
   }

   public fun resolveVehiclePoseProvider(): VehiclePoseProvider? {
      var var10000: VehiclePoseProvider = this as? VehiclePoseProvider
      if ((this as? VehiclePoseProvider) == null) {
         var10000 = if (this.computed().getTerrainCompatFitPlane()) this.terrainSupportPose else null
      }

      return var10000
   }

   public fun getVehiclePoseSnapshot(partialTicks: Float): VehiclePoseSnapshot {
      return this.resolveChassisPresentation(partialTicks).getPose()
   }

   public fun getLegacyInterpolatedPosition(partialTicks: Float): Vec3 {
      return Vec3(
         Mth.lerp(partialTicks.toDouble(), this.xo, this.getX()),
         Mth.lerp(partialTicks.toDouble(), this.yo, this.getY()),
         Mth.lerp(partialTicks.toDouble(), this.zo, this.getZ())
      )
   }

   public fun resolveChassisPresentation(partialTicks: Float): VehicleChassisPresentation {
      val var10000: FarVehiclePresentation = FarVehicleCopies.frame(this)
      return if (var10000 != null) var10000.getChassis() else this.vehicleClientPresentationService.resolveChassisPresentation(partialTicks)
   }

   public fun resolveAimPresentationFrame(controller: Entity?, partialTicks: Float): VehicleAimPresentationFrame? {
      return this.vehicleClientPresentationService.resolveAimPresentationFrame(controller, partialTicks)
   }

   public fun resolveAimPresentationFrame(channel: VehicleAimChannel, seatIndex: Int, weaponIndex: Int, partialTicks: Float): VehicleAimPresentationFrame? {
      return this.vehicleClientPresentationService.resolveAimPresentationFrame(channel, seatIndex, weaponIndex, partialTicks)
   }

   internal fun recordAimPresentationFrameTrace(
      key: AimPresentationCacheKey,
      frame: VehicleAimPresentationFrame?,
      partialBits: Int,
      epoch: Int,
      cacheHit: Boolean
   ) {
      if (NetworkTelemetry.INSTANCE.isAimPresentationTraceEnabled()) {
         val aim: VehicleAimPresentationSample = if (frame != null) frame.getAim() else null
         val continuity: Boolean = frame != null && frame.getContinuityReprojected()
         var var10000: java.lang.String
         if (continuity) {
            var10000 = "CONTINUITY"
         } else {
            label159:
            if (frame != null) {
               val var66: AimPresentationAdmissionReason = this.getAimPresentationAdmissionReasons().get(key)
               if (var66 != null) {
                  var10000 = var66.name()
                  if (var10000 != null) {
                     break label159
                  }
               }

               var10000 = "RESOLVED"
            } else {
               label154: {
                  val var67: AimPresentationAdmissionReason = this.getAimPresentationAdmissionReasons().get(key)
                  if (var67 != null) {
                     var10000 = var67.name()
                     if (var10000 != null) {
                        break label154
                     }
                  }

                  var10000 = "NULL"
               }
            }
         }

         var var69: Long
         var var10001: java.lang.String
         var var10002: Int
         var var10003: Int
         var var10004: Int
         var var10005: Int
         var var10006: Int
         var var10007: Int
         var var10008: Int
         var var10009: Int
         label148: {
            var68 = NetworkTelemetry.INSTANCE
            var10001 = "RESOLVED"
            var10002 = this.getId()
            var10003 = this.tickCount
            var10004 = partialBits
            var10005 = key.getChannel().ordinal()
            var10006 = key.getSeatIndex()
            var10007 = key.getWeaponIndex()
            var10008 = if (aim != null) aim.getUpperSequence() else -1
            var10009 = if (aim != null) aim.getUpperSequence() else -1
            if (aim != null) {
               val var9: java.lang.Double = aim.getSourceServerTick()
               val it: Double = var9.doubleValue()
               val var25: Boolean = !java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it)
               var10001 = "RESOLVED"
               var10004 = partialBits
               val var10010: java.lang.Double = if (var25) var9 else null
               if ((if (var25) var9 else null) != null) {
                  var69 = var10010.doubleValue().toLong()
                  break label148
               }
            }

            var69 = -1L
         }

         var var70: Double
         label137: {
            if (aim != null) {
               val var53: java.lang.Double = aim.getSourceServerTick()
               val var54: Double = var53.doubleValue()
               val var27: Boolean = !java.lang.Double.isInfinite(var54) && !java.lang.Double.isNaN(var54)
               val var10011: java.lang.Double = if (var27) var53 else null
               if ((if (var27) var53 else null) != null) {
                  var70 = var10011
                  break label137
               }
            }

            var70 = -1.0
         }

         var68.recordAimPresentationTrace(
            AimPresentationTraceSample(
               var10001,
               var10002,
               var10003,
               var10004,
               var10005,
               var10006,
               var10007,
               var10008,
               var10009,
               var69,
               var70,
               epoch,
               var10000,
               cacheHit,
               frame != null && !continuity && (aim == null || !aim.getTailHeld()) && (aim == null || !aim.getContextRebound()),
               continuity,
               aim != null && aim.getTailHeld(),
               if (aim != null) aim.getAlpha() else 1.0F,
               frame != null,
               if (aim != null) aim.getActualYaw() else 0.0F,
               if (aim != null) aim.getActualPitch() else 0.0F,
               if (frame != null) frame.getPresentedTurretYaw() else 0.0F,
               if (frame != null) frame.getPresentedTurretPitch() else 0.0F
            )
         )
      }
   }

   internal fun recordAimPresentationAdmission(key: AimPresentationCacheKey, reason: AimPresentationAdmissionReason) {
      if (NetworkTelemetry.INSTANCE.isEnabled() && this.getAimPresentationAdmissionReasons().get(key) != reason) {
         if (!this.getAimPresentationAdmissionReasons().containsKey(key) && this.getAimPresentationAdmissionReasons().size() >= 8) {
            val `$this$recordAimPresentationAdmission_u24lambda_u24140`: java.util.Iterator = this.getAimPresentationAdmissionReasons().entrySet().iterator()
            if (`$this$recordAimPresentationAdmission_u24lambda_u24140`.hasNext()) {
               `$this$recordAimPresentationAdmission_u24lambda_u24140`.next()
               `$this$recordAimPresentationAdmission_u24lambda_u24140`.remove()
            }
         }

         this.getAimPresentationAdmissionReasons().put(key, reason)
         NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, reason.getMetricName(), 0, 0, 0, 0, 0L, 62, null)
      }
   }

   public fun reprojectAimPresentationContinuity(previous: VehicleAimPresentationFrame, partialTicks: Float): VehicleAimPresentationFrame? {
      if (this.isPassengerStationLocalAim(previous.getSeatIndex(), previous.getSelectedWeaponIndex())) {
         return null
      } else if (this.level().isClientSide
         && !this.isWreck()
         && this.resolveVehicleFlightStrategy() == null
         && previous.getVehicleUuid() == this.uuid
         && previous.getPresentationEpoch() == this.getAimPresentationEpoch()
         && this.getSelectedWeapon(previous.getSeatIndex()) == previous.getSelectedWeaponIndex()
         && this.getGunName(previous.getSeatIndex(), previous.getSelectedWeaponIndex()) == previous.getWeaponName()) {
         val var10000: GunData = this.getGunData(previous.getSeatIndex(), previous.getSelectedWeaponIndex())
         if (var10000 == null) {
            return null
         } else {
            label279: {
               val var64: java.lang.String = var10000.fireDirectionAttachment()
               if (var64 != null) {
                  var65 = if (!StringsKt.isBlank(var64)) var64 else null
                  if (var65 != null) {
                     break label279
                  }
               }

               var65 = if (previous.getChannel() === VehicleAimChannel.TURRET) "Barrel" else "WeaponStationBarrel"
            }

            if (this.vehicleAttachmentResolver.followsTurretPitch(var65)) {
               return null
            } else {
               val presentedChassis: VehicleChassisPresentation = this.resolveChassisPresentation(RangesKt.coerceIn(partialTicks, 0.0F, 1.0F))
               val var27: Int = this.tickCount - previous.getCapturedClientTick()
               if (0 > var27 || var27 >= 21) {
                  return null
               } else {
                  var presentedTurretYaw: Vec3
                  label265: {
                     presentedTurretYaw = previous.getAuthoritativeWorldDirection()
                     var presentedStationPitch: Double = presentedTurretYaw.x
                     if (!java.lang.Double.isInfinite(presentedTurretYaw.x) && !java.lang.Double.isNaN(presentedStationPitch)) {
                        presentedStationPitch = presentedTurretYaw.y
                        if (!java.lang.Double.isInfinite(presentedTurretYaw.y) && !java.lang.Double.isNaN(presentedStationPitch)) {
                           presentedStationPitch = presentedTurretYaw.z
                           if (!java.lang.Double.isInfinite(presentedTurretYaw.z)
                              && !java.lang.Double.isNaN(presentedStationPitch)
                              && presentedTurretYaw.lengthSqr() > 1.0E-12) {
                              var66 = true
                              break label265
                           }
                        }
                     }

                     var66 = false
                  }

                  val var28: Vec3 = if (var66) presentedTurretYaw else null
                  if ((if (var66) presentedTurretYaw else null) != null) {
                     presentedTurretYaw = var28.normalize()
                     if (presentedTurretYaw != null) {
                        val var67: VehicleTransformSnapshot = this.vehicleAttachmentResolver.resolveAimBaseTransform(this, presentedChassis)
                        if (var67 == null) {
                           return null
                        }

                        var var34: java.lang.Float = null
                        var var37: java.lang.Float = null
                        val var32: Float
                        val var33: Float
                        if (previous.getChannel() === VehicleAimChannel.TURRET) {
                           val presentedAttachments: Vec3 = var67.worldDirectionToLocal(presentedTurretYaw)
                           val positionFrameName: VehicleAimMath.DirectionAngles = VehicleAimMath.INSTANCE
                              .directionAngles(presentedAttachments.x, presentedAttachments.y, presentedAttachments.z)
                           var32 = positionFrameName.getYaw()
                           var33 = positionFrameName.getPitch()
                        } else {
                           var var39: Vec3 = previous.getAttachments().direction("Barrel", Vec3(0.0, 0.0, 1.0))
                           if (var39 == null) {
                              return null
                           }

                           label234: {
                              var frameReference: Double = var39.x
                              if (!java.lang.Double.isInfinite(var39.x) && !java.lang.Double.isNaN(frameReference)) {
                                 frameReference = var39.y
                                 if (!java.lang.Double.isInfinite(var39.y) && !java.lang.Double.isNaN(frameReference)) {
                                    frameReference = var39.z
                                    if (!java.lang.Double.isInfinite(var39.z) && !java.lang.Double.isNaN(frameReference) && var39.lengthSqr() > 1.0E-12) {
                                       var68 = true
                                       break label234
                                    }
                                 }
                              }

                              var68 = false
                           }

                           val muzzlePosition: Vec3 = if (var68) var39 else null
                           if ((if (var68) var39 else null) == null) {
                              return null
                           }

                           var presentedDirection: Vec3 = muzzlePosition.normalize()
                           if (presentedDirection == null) {
                              return null
                           }

                           var39 = var67.worldDirectionToLocal(presentedDirection)
                           val var42: VehicleAimMath.DirectionAngles = VehicleAimMath.INSTANCE.directionAngles(var39.x, var39.y, var39.z)
                           var32 = var42.getYaw()
                           var33 = var42.getPitch()
                           presentedDirection = var67.worldDirectionToLocal(presentedTurretYaw)
                           val effectPosition: VehicleAimMath.DirectionAngles = VehicleAimMath.INSTANCE
                              .directionAngles(presentedDirection.x, presentedDirection.y, presentedDirection.z)
                           var34 = effectPosition.getYaw()
                           var37 = effectPosition.getPitch()
                        }

                        val var69: VehicleAttachmentSnapshot = VehicleAttachmentResolver.resolveAimPresentation$default(
                           this.vehicleAttachmentResolver, this, presentedChassis, var32, var33, var34, var37, false, 64, null
                        )
                        if (var69 == null) {
                           return null
                        }

                        label208: {
                           val var70: java.lang.String = var10000.firePositionAttachment()
                           if (var70 != null) {
                              var71 = if (!StringsKt.isBlank(var70)) var70 else null
                              if (var71 != null) {
                                 break label208
                              }
                           }

                           var71 = var65
                        }

                        var var10002: Vec3 = Vec3.ZERO
                        val var72: Vec3 = var69.point(var71, var10002)
                        if (var72 == null) {
                           return null
                        }

                        val var47: Vec3 = var69.direction(var65, Vec3(0.0, 0.0, 1.0))
                        if (var47 != null) {
                           val var49: Vec3 = if (var47.lengthSqr() > 1.0E-12) var47 else null
                           if (var49 != null) {
                              val var55: Vec3 = var49.normalize()
                              if (var55 != null) {
                                 if (var55.dot(presentedTurretYaw) < 0.99999) {
                                    return null
                                 }

                                 label195: {
                                    val var50: java.lang.String = var10000.fireEffectAttachment()
                                    if (var50 != null) {
                                       val var56: java.lang.String = if (!StringsKt.isBlank(var50)) var50 else null
                                       if (var56 != null) {
                                          var10002 = Vec3.ZERO
                                          val it: Vec3 = var69.point(var56, var10002)
                                          if (it != null) {
                                             var73 = it
                                             break label195
                                          }
                                       }
                                    }

                                    var73 = var72
                                 }

                                 label188: {
                                    val var57: java.lang.String = var10000.fireEffectDirectionAttachment()
                                    if (var57 != null) {
                                       val var59: java.lang.String = if (!StringsKt.isBlank(var57)) var57 else null
                                       if (var59 != null) {
                                          val var60: Vec3 = var69.direction(var59, Vec3(0.0, 0.0, 1.0))
                                          if (var60 != null) {
                                             val var61: Vec3 = if (var60.lengthSqr() > 1.0E-12) var60 else null
                                             if (var61 != null) {
                                                val var63: Vec3 = var61.normalize()
                                                if (var63 != null) {
                                                   var74 = var63
                                                   break label188
                                                }
                                             }
                                          }
                                       }
                                    }

                                    var74 = var55
                                 }

                                 return VehicleAimPresentationFrame.copy$default(
                                    previous,
                                    null,
                                    0,
                                    null,
                                    0,
                                    0,
                                    null,
                                    null,
                                    VehicleAimPresentationSample.copy$default(
                                       previous.getAim(),
                                       null,
                                       0,
                                       0,
                                       null,
                                       0.0F,
                                       0.0F,
                                       presentedChassis.getPresentationServerTick(),
                                       0.0,
                                       true,
                                       false,
                                       0,
                                       0,
                                       0.0F,
                                       false,
                                       0.0F,
                                       24255,
                                       null
                                    ),
                                    null,
                                    presentedChassis,
                                    var32,
                                    var33,
                                    var34,
                                    var37,
                                    presentedTurretYaw,
                                    var69,
                                    VehicleMuzzleFrame(
                                       previous.getWeaponName(),
                                       var72,
                                       presentedTurretYaw,
                                       var73,
                                       var74,
                                       ShotFrameReference(
                                          previous.getWeaponName(),
                                          var10000.firePositionSlot(),
                                          var10000.fireDirectionSlot(),
                                          var10000.firePositionAttachment(),
                                          var10000.fireDirectionAttachment(),
                                          var10000.fireEffectAttachment(),
                                          var10000.fireEffectDirectionAttachment(),
                                          var69.getSequence(),
                                          var69.getServerTick(),
                                          this.level().getGameTime()
                                       )
                                    ),
                                    0,
                                    true,
                                    131455,
                                    null
                                 )
                              }
                           }
                        }

                        return null
                     }
                  }

                  return null
               }
            }
         }
      } else {
         return null
      }
   }

   private fun isLocallyOwnedAimPresentation(channel: VehicleAimChannel, seatIndex: Int): Boolean {
      if (!this.level().isClientSide) {
         return false
      } else {
         val var10000: LocalPlayer = Minecraft.getInstance().player
         if (var10000 == null) {
            return false
         } else if (var10000.level() === this.level() && var10000.getVehicle() === this) {
            val localSeat: Int = this.getSeatIndex(var10000 as Entity)
            if (localSeat == seatIndex) {
               return true
            } else {
               return channel === VehicleAimChannel.TURRET
                  && this.hasPassengerWeaponStation()
                  && localSeat == this.getPassengerWeaponStationControllerIndex()
                  && seatIndex == this.getTurretControllerIndex()
            }
         } else {
            return false
         }
      }
   }

   internal fun buildAimPresentationFrame(key: AimPresentationCacheKey, partialTicks: Float): VehicleAimPresentationFrame? {
      val channel: VehicleAimChannel = key.component1()
      val seatIndex: Int = key.component2()
      val weaponIndex: Int = key.component3()
      var var10000: java.lang.String = this.getGunName(seatIndex, weaponIndex)
      if (var10000 == null) {
         return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_WEAPON)
      } else {
         val var91: GunData = this.getGunData(seatIndex, weaponIndex)
         if (var91 == null) {
            return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_WEAPON)
         } else {
            val hullStation: Boolean = channel === VehicleAimChannel.PASSENGER_WEAPON && this.isHullParentedPassengerWeaponStation()
            val stationLocal: Boolean = hullStation && this.isPassengerStationLocalAim(seatIndex, weaponIndex)
            val stampedFlight: Boolean = this.usesStampedFlightPresentation()
            val providerBacked: Boolean = stampedFlight || this.resolveVehiclePoseProvider() != null && !stationLocal
            val presentedChassis: VehicleChassisPresentation = this.resolveChassisPresentation(partialTicks)
            val local: Boolean = !stampedFlight && this.isLocallyOwnedAimPresentation(channel, seatIndex)
            val presentedHullYaw: Float = presentedChassis.getChassisYawDegrees()
            val presentedHullPitch: Float = if (channel === VehicleAimChannel.TURRET && !providerBacked)
               presentedChassis.getPose().getBasePitchDegrees()
               else
               java.lang.Float.NaN
            val presentedHullRoll: Float = presentedChassis.getPose().getBaseRollDegrees()
            val exactAim: VehicleAimPresentationSample = if (providerBacked && !local)
               this.vehicleAimController
                  .resolveClientPresentationAt$superbwarfare(channel, seatIndex, weaponIndex, presentedChassis.getPresentationServerTick())
               else
               this.vehicleAimController
                  .resolveLatestClientPresentation$superbwarfare(
                     channel,
                     seatIndex,
                     weaponIndex,
                     partialTicks,
                     presentedChassis.getPresentationServerTick(),
                     if (channel === VehicleAimChannel.TURRET) presentedHullYaw else java.lang.Float.NaN,
                     presentedHullPitch,
                     presentedHullRoll,
                     this.getTurretCustomPitch()
                  )
            var var92: VehicleAimPresentationSample = exactAim
            if (exactAim == null) {
               val heldAim: VehicleEntity = this
               val var93: VehicleAimPresentationSample = if (providerBacked && !local)
                  this.vehicleAimController.resolveClientChannelPresentationAt$superbwarfare(channel, presentedChassis.getPresentationServerTick())
                  else
                  this.vehicleAimController
                     .resolveLatestClientChannelPresentation$superbwarfare(
                        channel,
                        partialTicks,
                        presentedChassis.getPresentationServerTick(),
                        if (channel === VehicleAimChannel.TURRET) presentedHullYaw else java.lang.Float.NaN,
                        presentedHullPitch,
                        presentedHullRoll,
                        this.getTurretCustomPitch()
                     )
               if (var93 == null) {
                  return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_AIM)
               }

               if (var93.getSeatIndex() != seatIndex
                  || !heldAim.sharesClientPhysicalAimSemantics$superbwarfare(seatIndex, var93.getSelectedWeaponIndex(), weaponIndex)) {
                  return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_AIM)
               }

               var92 = VehicleAimPresentationSample.copy$default(
                  var93, null, 0, weaponIndex, null, 0.0F, 0.0F, 0.0, 0.0, false, true, 0, 0, 0.0F, false, 0.0F, 24059, null
               )
            }

            if (var92.getMode() != this.getVehicleAimPresentationMode(seatIndex, weaponIndex)) {
               return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_MODE)
            } else {
               val var50: Boolean = var92.getTailHeld() || var92.getContextRebound()
               if (!stampedFlight || !var50 && !(java.lang.Math.abs(var92.getSourceServerTick() - presentedChassis.getPresentationServerTick()) > 1.0E-6)) {
                  val var94: VehicleChassisPresentation
                  if (providerBacked && !local && !var50) {
                     var94 = this.getVehicleChassisPresentationTimeline().resolveAuthoritativeAt(var92.getSourceServerTick())
                     if (var94 == null) {
                        return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_CHASSIS)
                     }
                  } else {
                     var94 = presentedChassis
                  }

                  var var51: VehicleChassisPresentation = var94
                  var var95: VehicleAimPresentationSample
                  switch (VehicleEntity.WhenMappings.$EnumSwitchMapping$7[channel.ordinal()]) {
                     case 1:
                        var95 = var92
                        break
                     case 2:
                        if (hullStation) {
                           var95 = var92
                        } else if (providerBacked) {
                           var95 = if (local)
                              VehicleAimController.resolveLatestClientChannelPresentation$superbwarfare$default(
                                 this.vehicleAimController,
                                 VehicleAimChannel.TURRET,
                                 partialTicks,
                                 presentedChassis.getPresentationServerTick(),
                                 0.0F,
                                 0.0F,
                                 0.0F,
                                 0.0F,
                                 120,
                                 null
                              )
                              else
                              this.vehicleAimController.resolveClientChannelPresentationAt$superbwarfare(VehicleAimChannel.TURRET, var92.getSourceServerTick())
                           if (var95 == null) {
                              var95 = if (var50)
                                 VehicleAimController.resolveLatestClientChannelPresentation$superbwarfare$default(
                                    this.vehicleAimController,
                                    VehicleAimChannel.TURRET,
                                    partialTicks,
                                    presentedChassis.getPresentationServerTick(),
                                    0.0F,
                                    0.0F,
                                    0.0F,
                                    0.0F,
                                    120,
                                    null
                                 )
                                 else
                                 null
                           }
                        } else {
                           var95 = VehicleAimController.resolveLatestClientChannelPresentation$superbwarfare$default(
                              this.vehicleAimController,
                              VehicleAimChannel.TURRET,
                              partialTicks,
                              presentedChassis.getPresentationServerTick(),
                              0.0F,
                              0.0F,
                              0.0F,
                              0.0F,
                              120,
                              null
                           )
                        }
                        break
                     default:
                        throw NoWhenBranchMatchedException()
                  }

                  if (var95 == null) {
                     return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_PARENT)
                  } else if (channel === VehicleAimChannel.PASSENGER_WEAPON
                     && !hullStation
                     && !var50
                     && !var95.getTailHeld()
                     && !var95.getContextRebound()
                     && java.lang.Math.abs(var95.getSourceServerTick() - var92.getSourceServerTick()) > 1.0E-6) {
                     return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_PARENT_TIME)
                  } else {
                     val eventBoundHeld: Boolean = var50 || var95.getTailHeld() || var95.getContextRebound()
                     if (stampedFlight && eventBoundHeld) {
                        return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_PARENT_TIME)
                     } else {
                        if (providerBacked && eventBoundHeld) {
                           var51 = presentedChassis
                        }

                        var sourceStationPitch: java.lang.Float = var92.getActualYaw()
                        val sourceTurretYaw: Float = sourceStationPitch.floatValue()
                        val sourceStationYaw: java.lang.Float = if (channel === VehicleAimChannel.PASSENGER_WEAPON) sourceStationPitch else null
                        val var54: java.lang.Float = var92.getActualPitch()
                        var itx: Float = var54.floatValue()
                        sourceStationPitch = if (channel === VehicleAimChannel.PASSENGER_WEAPON) var54 else null
                        val var55: Float = if (hullStation) 0.0F else var95.getActualYaw()
                        itx = if (hullStation) 0.0F else var95.getActualPitch()
                        val var96: VehicleAttachmentSnapshot = VehicleAttachmentResolver.resolveAimPresentation$default(
                           this.vehicleAttachmentResolver, this, var51, var55, itx, sourceStationYaw, sourceStationPitch, false, 64, null
                        )
                        if (var96 == null) {
                           return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_ATTACHMENTS)
                        } else {
                           label446: {
                              var10000 = var91.fireDirectionAttachment()
                              if (var10000 != null) {
                                 var10000 = if (!StringsKt.isBlank(var10000)) var10000 else null
                                 if (var10000 != null) {
                                    break label446
                                 }
                              }

                              var10000 = if (channel === VehicleAimChannel.TURRET) "Barrel" else "WeaponStationBarrel"
                           }

                           val var99: VehicleAttachmentSnapshot
                           if (providerBacked && var51 != presentedChassis) {
                              var99 = VehicleAttachmentResolver.resolveAimPresentation$default(
                                 this.vehicleAttachmentResolver, this, presentedChassis, var55, itx, sourceStationYaw, sourceStationPitch, false, 64, null
                              )
                              if (var99 == null) {
                                 return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_ATTACHMENTS)
                              }
                           } else {
                              var99 = var96
                           }

                           val var59: Vec3 = if (providerBacked)
                              var99.direction(var10000, Vec3(0.0, 0.0, 1.0))
                              else
                              var96.direction(var10000, Vec3(0.0, 0.0, 1.0))
                           if (var59 != null) {
                              label427: {
                                 var presentedAttachments: Double = var59.x
                                 if (!java.lang.Double.isInfinite(var59.x) && !java.lang.Double.isNaN(presentedAttachments)) {
                                    presentedAttachments = var59.y
                                    if (!java.lang.Double.isInfinite(var59.y) && !java.lang.Double.isNaN(presentedAttachments)) {
                                       presentedAttachments = var59.z
                                       if (!java.lang.Double.isInfinite(var59.z)
                                          && !java.lang.Double.isNaN(presentedAttachments)
                                          && var59.lengthSqr() > 1.0E-12) {
                                          var100 = true
                                          break label427
                                       }
                                    }
                                 }

                                 var100 = false
                              }

                              val presentedTurretPitch: Vec3 = if (var100) var59 else null
                              if ((if (var100) var59 else null) != null) {
                                 val var62: Vec3 = presentedTurretPitch.normalize()
                                 if (var62 != null) {
                                    var var60: Float = var55
                                    var var61: Float = itx
                                    var var63: java.lang.Float = sourceStationYaw
                                    var presentedStationPitch: java.lang.Float = sourceStationPitch
                                    val var101: VehicleAimPresentationFrame.Source
                                    if (!providerBacked) {
                                       var101 = VehicleAimPresentationFrame.Source.AUTHORITATIVE_LEGACY_CHASSIS
                                    } else {
                                       val var102: VehicleTransformSnapshot = this.vehicleAttachmentResolver.resolveAimBaseTransform(this, presentedChassis)
                                       if (var102 == null) {
                                          return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_ATTACHMENTS)
                                       }

                                       if (channel === VehicleAimChannel.TURRET) {
                                          val positionFrameName: VehicleAimMath.DirectionAngles = VehicleAimPresentationAxes.INSTANCE
                                             .turret(
                                                stampedFlight,
                                                this.vehicleAttachmentResolver.followsTurretPitch(var10000),
                                                var55,
                                                itx,
                                                var102.worldDirectionToLocal(var62)
                                             )
                                          var60 = positionFrameName.getYaw()
                                          var61 = positionFrameName.getPitch()
                                       } else if (!hullStation) {
                                          var muzzlePosition: Vec3 = var99.direction("Barrel", Vec3(0.0, 0.0, 1.0))
                                          if (muzzlePosition == null) {
                                             return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_DIRECTION)
                                          }

                                          val presentedDirection: Vec3 = muzzlePosition.normalize()
                                          if (presentedDirection == null) {
                                             return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_DIRECTION)
                                          }

                                          muzzlePosition = var102.worldDirectionToLocal(presentedDirection)
                                          val var72: VehicleAimMath.DirectionAngles = VehicleAimMath.INSTANCE
                                             .directionAngles(muzzlePosition.x, muzzlePosition.y, muzzlePosition.z)
                                          var60 = var72.getYaw()
                                          var61 = var72.getPitch()
                                          val effectPosition: Vec3 = var102.worldDirectionToLocal(var62)
                                          val effectDirection: VehicleAimMath.DirectionAngles = VehicleAimMath.INSTANCE
                                             .directionAngles(effectPosition.x, effectPosition.y, effectPosition.z)
                                          var63 = effectDirection.getYaw()
                                          presentedStationPitch = effectDirection.getPitch()
                                       }

                                       var101 = if (local)
                                          VehicleAimPresentationFrame.Source.AUTHORITATIVE_LOCAL_REPROJECTED
                                          else
                                          VehicleAimPresentationFrame.Source.AUTHORITATIVE_REMOTE
                                    }

                                    val var103: VehicleAttachmentSnapshot
                                    if (var51 === presentedChassis
                                       && var60 == var55
                                       && var61 == itx
                                       && var63 == sourceStationYaw
                                       && presentedStationPitch == sourceStationPitch) {
                                       var103 = var96
                                    } else {
                                       var103 = VehicleAttachmentResolver.resolveAimPresentation$default(
                                          this.vehicleAttachmentResolver, this, presentedChassis, var60, var61, var63, presentedStationPitch, false, 64, null
                                       )
                                       if (var103 == null) {
                                          return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_ATTACHMENTS)
                                       }
                                    }

                                    label384: {
                                       var10000 = var91.firePositionAttachment()
                                       if (var10000 != null) {
                                          var10000 = if (!StringsKt.isBlank(var10000)) var10000 else null
                                          if (var10000 != null) {
                                             break label384
                                          }
                                       }

                                       var10000 = var10000
                                    }

                                    var var10002: Vec3 = Vec3.ZERO
                                    val var106: Vec3 = var103.point(var10000, var10002)
                                    if (var106 == null) {
                                       return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_MUZZLE)
                                    }

                                    val var75: Vec3 = var103.direction(var10000, Vec3(0.0, 0.0, 1.0))
                                    if (var75 != null) {
                                       val var77: Vec3 = if (var75.lengthSqr() > 1.0E-12) var75 else null
                                       if (var77 != null) {
                                          val var80: Vec3 = var77.normalize()
                                          if (var80 != null) {
                                             if (var80.dot(var62) < 0.99999) {
                                                return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_DIRECTION)
                                             }

                                             label371: {
                                                val var78: java.lang.String = var91.fireEffectAttachment()
                                                if (var78 != null) {
                                                   val var81: java.lang.String = if (!StringsKt.isBlank(var78)) var78 else null
                                                   if (var81 != null) {
                                                      var10002 = Vec3.ZERO
                                                      val muzzle: Vec3 = var103.point(var81, var10002)
                                                      if (muzzle != null) {
                                                         var107 = muzzle
                                                         break label371
                                                      }
                                                   }
                                                }

                                                var107 = var106
                                             }

                                             label364: {
                                                val var82: java.lang.String = var91.fireEffectDirectionAttachment()
                                                if (var82 != null) {
                                                   val var84: java.lang.String = if (!StringsKt.isBlank(var82)) var82 else null
                                                   if (var84 != null) {
                                                      val var86: Vec3 = var103.direction(var84, Vec3(0.0, 0.0, 1.0))
                                                      if (var86 != null) {
                                                         val var88: Vec3 = if (var86.lengthSqr() > 1.0E-12) var86 else null
                                                         if (var88 != null) {
                                                            val var90: Vec3 = var88.normalize()
                                                            if (var90 != null) {
                                                               var108 = var90
                                                               break label364
                                                            }
                                                         }
                                                      }
                                                   }
                                                }

                                                var108 = var80
                                             }

                                             val var85: VehicleMuzzleFrame = VehicleMuzzleFrame(
                                                var10000,
                                                var106,
                                                var62,
                                                var107,
                                                var108,
                                                ShotFrameReference(
                                                   var10000,
                                                   var91.firePositionSlot(),
                                                   var91.fireDirectionSlot(),
                                                   var91.firePositionAttachment(),
                                                   var91.fireDirectionAttachment(),
                                                   var91.fireEffectAttachment(),
                                                   var91.fireEffectDirectionAttachment(),
                                                   var103.getSequence(),
                                                   var103.getServerTick(),
                                                   this.level().getGameTime()
                                                )
                                             )
                                             val var87: VehicleAimPresentationSample = if (eventBoundHeld)
                                                VehicleAimPresentationSample.copy$default(
                                                   var92, null, 0, 0, null, 0.0F, 0.0F, 0.0, 0.0, false, false, 0, 0, 0.0F, false, 0.0F, 24575, null
                                                )
                                                else
                                                var92
                                             this.recordAimPresentationAdmission$superbwarfare(
                                                key,
                                                if (!var92.getContextRebound() && !var95.getContextRebound())
                                                   (
                                                      if ((var92.getTailHeld() || var95.getTailHeld()) && var92.getAlpha() < 1.0F)
                                                         AimPresentationAdmissionReason.ADMIT_BLEND
                                                         else
                                                         (
                                                            if (!var92.getTailHeld() && !var95.getTailHeld())
                                                               AimPresentationAdmissionReason.ADMIT_EXACT
                                                               else
                                                               AimPresentationAdmissionReason.ADMIT_HELD
                                                         )
                                                   )
                                                   else
                                                   AimPresentationAdmissionReason.ADMIT_REBOUND
                                             )
                                             val var110: UUID = this.uuid
                                             return VehicleAimPresentationFrame(
                                                var110,
                                                this.vehicleAimController.getClientPresentationEpoch$superbwarfare(),
                                                channel,
                                                seatIndex,
                                                weaponIndex,
                                                var10000,
                                                var101,
                                                var87,
                                                var51,
                                                presentedChassis,
                                                var60,
                                                var61,
                                                var63,
                                                presentedStationPitch,
                                                var62,
                                                var103,
                                                var85,
                                                this.tickCount,
                                                providerBacked && eventBoundHeld
                                             )
                                          }
                                       }
                                    }

                                    return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_DIRECTION)
                                 }
                              }
                           }

                           return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_DIRECTION)
                        }
                     }
                  }
               } else {
                  return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_AIM)
               }
            }
         }
      }
   }

   internal fun sharesClientPhysicalAimSemantics(seatIndex: Int, previousWeaponIndex: Int, selectedWeaponIndex: Int): Boolean {
      if (previousWeaponIndex == selectedWeaponIndex) {
         return true
      } else {
         var var10000: VehicleAimProfile = this.resolveVehicleAimProfile(seatIndex, previousWeaponIndex)
         if (var10000 == null) {
            return false
         } else {
            var10000 = this.resolveVehicleAimProfile(seatIndex, selectedWeaponIndex)
            if (var10000 == null) {
               return false
            } else {
               return var10000.getChannel() === var10000.getChannel()
                  && var10000.getDirectionFrame() === var10000.getDirectionFrame()
                  && var10000.getYawRateDegreesPerSecond() == var10000.getYawRateDegreesPerSecond()
                  && var10000.getPitchRateDegreesPerSecond() == var10000.getPitchRateDegreesPerSecond()
                  && var10000.getMinYaw() == var10000.getMinYaw()
                  && var10000.getMaxYaw() == var10000.getMaxYaw()
                  && var10000.getMinPitch() == var10000.getMinPitch()
                  && var10000.getMaxPitch() == var10000.getMaxPitch()
                  && var10000.getSoftYawLimitDegrees() == var10000.getSoftYawLimitDegrees()
                  && var10000.getSoftPitchLimitDegrees() == var10000.getSoftPitchLimitDegrees()
                  && var10000.getDefaultMode() === var10000.getDefaultMode()
                  && var10000.getSnapToNeutralWhenInactive() == var10000.getSnapToNeutralWhenInactive()
                  && var10000.getNeutralYaw() == var10000.getNeutralYaw()
                  && var10000.getNeutralPitch() == var10000.getNeutralPitch()
            }
         }
      }
   }

   public fun getAimPresentationEpoch(): Int {
      refreshClientAimPresentationFromSyncedData$superbwarfare$default(this, 0.0F, 1, null)
      this.prepareClientAimPresentationContext(VehicleAimChannel.TURRET, this.getTurretControllerIndex())
      if (this.hasPassengerWeaponStation()) {
         this.prepareClientAimPresentationContext(VehicleAimChannel.PASSENGER_WEAPON, this.getPassengerWeaponStationControllerIndex())
      }

      return this.vehicleAimController.getClientPresentationEpoch$superbwarfare()
   }

   private fun prepareClientAimPresentationContext(channel: VehicleAimChannel, seatIndex: Int) {
      if (this.level().isClientSide && seatIndex >= 0) {
         val weaponIndex: Int = this.getSelectedWeapon(seatIndex)
         if (weaponIndex >= 0) {
            val mode: VehicleAimProfile = this.resolveVehicleAimProfile(seatIndex, weaponIndex)
            if (mode != null) {
               val var6: VehicleAimProfile = if (mode.getChannel() === channel) mode else null
               if (var6 != null) {
                  var var11: VehicleAimMode
                  label30: {
                     val var10000: VehicleAimSnapshot = this.vehicleAimController.snapshot(seatIndex, weaponIndex)
                     if (var10000 != null) {
                        var11 = var10000.getMode()
                        if (var11 != null) {
                           break label30
                        }
                     }

                     var11 = var6.getDefaultMode()
                  }

                  this.vehicleAimController
                     .rebindCompatibleClientPresentation$superbwarfare(
                        channel, seatIndex, weaponIndex, var11, VehicleEntity::prepareClientAimPresentationContext$lambda$164
                     )
                  return
               }
            }
         }
      }
   }

   public fun getResolvedChassisPosition(partialTicks: Float): Vec3 {
      return this.resolveChassisPresentation(partialTicks).getAnchor()
   }

   public fun getResolvedChassisYaw(partialTicks: Float): Float {
      return this.resolveChassisPresentation(partialTicks).getChassisYawDegrees()
   }

   public fun getResolvedChassisRenderOffset(partialTicks: Float): Vec3 {
      val var10000: Vec3 = this.getResolvedChassisPosition(partialTicks).subtract(this.getLegacyInterpolatedPosition(partialTicks))
      return var10000
   }

   public fun getResolvedChassisWorldY(partialTicks: Float): Double {
      val sample: VehicleChassisPresentation = this.resolveChassisPresentation(partialTicks)
      return if (!this.getFlightStrategyOwnsAttitudeThisTick() && this.resolveVehiclePoseProvider() != null)
         sample.getResolvedWorldY()
         else
         sample.getAnchor().y
   }

   public fun getVehiclePoseReceiptTick(): Int {
      return this.getVehiclePoseClientUpdateTick()
   }

   public fun getVehiclePositionTarget(): Vec3 {
      return Vec3(this.xO, this.yO, this.zO)
   }

   public fun getVehiclePositionInterpolationSteps(): Int {
      return this.interpolationSteps
   }

   public fun getVehicleTransformSnapshot(partialTicks: Float): VehicleTransformSnapshot {
      val pose: VehiclePoseSnapshot = this.getVehiclePoseSnapshot(partialTicks)
      return VehicleTransformSnapshot("Vehicle", pose.getSequence(), pose.getServerTick(), this.getVehicleTransform(partialTicks))
   }

   public fun vehicleLocalToWorld(localPoint: Vec3, partialTicks: Float): Vec3 {
      return this.getVehicleTransformSnapshot(partialTicks).localToWorld(localPoint)
   }

   public fun worldToVehicleLocal(worldPoint: Vec3, partialTicks: Float): Vec3 {
      return this.getVehicleTransformSnapshot(partialTicks).worldToLocal(worldPoint)
   }

   public fun worldDirectionToVehicleLocal(worldDirection: Vec3, partialTicks: Float): Vec3 {
      return this.getVehicleTransformSnapshot(partialTicks).worldDirectionToLocal(worldDirection)
   }

   public fun getTurretBaseTransformSnapshot(partialTicks: Float): VehicleTransformSnapshot {
      val pose: VehiclePoseSnapshot = this.getVehiclePoseSnapshot(partialTicks)
      return VehicleTransformSnapshot("TurretBase", pose.getSequence(), pose.getServerTick(), this.getVehicleTransformWithCustomPitch(partialTicks))
   }

   public fun worldDirectionToTurretBaseLocal(worldDirection: Vec3, partialTicks: Float): Vec3 {
      return this.getTurretBaseTransformSnapshot(partialTicks).worldDirectionToLocal(worldDirection)
   }

   public fun getVehicleAttachmentSnapshot(partialTicks: Float): VehicleAttachmentSnapshot {
      if (this.hasStampedFlightBody()) {
         var var2: VehicleAttachmentSnapshot = this.resolveStampedFlightAttachments(partialTicks)
         if (var2 != null) {
            return var2
         }

         var2 = this.vehicleAttachmentResolver.resolveChassisPresentation(this, this.resolveChassisPresentation(partialTicks))
         if (var2 != null) {
            return var2
         }
      }

      return this.vehicleAttachmentResolver.resolve(this, partialTicks)
   }

   public fun resolveStampedFlightAttachments(partialTicks: Float): VehicleAttachmentSnapshot? {
      val var10000: java.lang.Double = this.stampedFlightPresentationTime(partialTicks)
      if (var10000 != null) {
         val time: Double = var10000
         if (!this.level().isClientSide) {
            return this.vehicleAttachmentResolver.resolve(this, partialTicks)
         } else {
            this.refreshClientAimPresentationFromSyncedData$superbwarfare(partialTicks)
            val var11: VehicleAimPresentationSample
            if (this.hasTurret()) {
               val station: VehicleAimPresentationSample = this.vehicleAimController
                  .resolveClientChannelPresentationAt$superbwarfare(VehicleAimChannel.TURRET, time)
               var11 = if (station != null) (if (StampedFlightPresentation.INSTANCE.certifies(station, time)) station else null) else null
            } else {
               var11 = null
            }

            val var12: VehicleAimPresentationSample
            if (this.hasPassengerWeaponStation()) {
               val var6: VehicleAimPresentationSample = this.vehicleAimController
                  .resolveClientChannelPresentationAt$superbwarfare(VehicleAimChannel.PASSENGER_WEAPON, time)
               var12 = if (var6 != null) (if (StampedFlightPresentation.INSTANCE.certifies(var6, time)) var6 else null) else null
            } else {
               var12 = null
            }

            return this.vehicleAttachmentResolver
               .resolveAimPresentation(
                  this,
                  this.resolveChassisPresentation(partialTicks),
                  if (var11 != null) var11.getActualYaw() else 0.0F,
                  if (var11 != null) var11.getActualPitch() else 0.0F,
                  if (var12 != null) var12.getActualYaw() else null,
                  if (var12 != null) var12.getActualPitch() else null,
                  var11 != null
               )
         }
      } else {
         return null
      }
   }

   public fun resolveStampedFlightAttachments(partialTicks: Float, requiredTransform: String): VehicleAttachmentSnapshot? {
      val var10000: VehicleAttachmentSnapshot = this.resolveStampedFlightAttachments(partialTicks)
      return if (var10000 != null) (if (var10000.transform(requiredTransform) != null) var10000 else null) else null
   }

   private fun usesCoherentCameraAttachmentTimeline(controller: Entity): Boolean {
      if (this.level().isClientSide
         && (this.resolveVehicleFlightStrategy() == null || this.usesStampedFlightPresentation() || this.isPassengerStationLocalAimController(controller))) {
         if (this.usesStampedFlightPresentation()) {
            return true
         } else if (this.resolveVehiclePoseProvider() != null) {
            return true
         } else {
            val var10000: Player = controller as? Player
            if ((controller as? Player) == null) {
               return false
            } else {
               val seatIndex: Int = this.getSeatIndex(var10000 as Entity)
               if (seatIndex < 0) {
                  return false
               } else {
                  val weaponIndex: Int = this.getSelectedWeapon(seatIndex)
                  return weaponIndex >= 0 && this.resolveVehicleAimProfile(seatIndex, weaponIndex) != null
               }
            }
         }
      } else {
         return false
      }
   }

   public fun resolveCameraAttachmentSnapshot(controller: Entity, partialTicks: Float): VehicleAttachmentSnapshot? {
      if (this.hasStampedFlightBody()) {
         return this.getVehicleAttachmentSnapshot(partialTicks)
      } else if (!this.usesCoherentCameraAttachmentTimeline(controller)) {
         return this.getVehicleAttachmentSnapshot(partialTicks)
      } else {
         val var3: VehicleAimPresentationFrame = this.resolveAimPresentationFrame(controller, partialTicks)
         if (var3 != null) {
            val var4: VehicleAimPresentationFrame = if (var3.getPresentationEpoch() == this.getAimPresentationEpoch()) var3 else null
            if (var4 != null) {
               val var5: VehicleAttachmentSnapshot = var4.getAttachments()
               if (var5 != null) {
                  return var5
               }
            }
         }

         return this.vehicleAttachmentResolver.resolveChassisPresentation(this, this.resolveChassisPresentation(partialTicks))
      }
   }

   public fun resolveChassisCameraAttachmentSnapshot(controller: Entity, partialTicks: Float): VehicleAttachmentSnapshot? {
      return if (!this.usesCoherentCameraAttachmentTimeline(controller))
         null
         else
         this.vehicleAttachmentResolver.resolveChassisPresentation(this, this.resolveChassisPresentation(partialTicks))
   }

   public fun hasTurret(): Boolean {
      return this.getTurretPos() != null
   }

   public fun hasPassengerWeaponStation(): Boolean {
      val data: DefaultVehicleData = this.computed()
      val binding: PassengerWeaponStationBinding = data.getPassengerWeaponStationBinding()
      if (data.getPassengerWeaponStationPos() == null) {
         return false
      } else if (binding == null) {
         return true
      } else if (!binding.hasTypedIdentity()) {
         return false
      } else if (binding.getParent() != PassengerWeaponStationParent.HULL) {
         return true
      } else {
         var var10000: java.lang.String = binding.getCameraAttachment()
         if (var10000 != null) {
            var10000 = if (!StringsKt.isBlank(var10000)) var10000 else null
            if (var10000 != null) {
               var10000 = binding.getMuzzleAttachment()
               if (var10000 != null) {
                  var10000 = if (!StringsKt.isBlank(var10000)) var10000 else null
                  if (var10000 != null) {
                     val var16: VehicleAttachmentInfo = data.getAttachments().get(var10000)
                     if (var16 == null) {
                        return false
                     }

                     val var17: VehicleAttachmentInfo = data.getAttachments().get(var10000)
                     if (var17 == null) {
                        return false
                     }

                     return (var16.getParent() == "WeaponStation" || var16.getParent() == "WeaponStationBarrel")
                        && (var17.getParent() == "WeaponStation" || var17.getParent() == "WeaponStationBarrel")
                  }
               }

               return false
            }
         }

         return false
      }
   }

   public fun isHullParentedPassengerWeaponStation(): Boolean {
      val var10000: PassengerWeaponStationBinding = this.computed().getPassengerWeaponStationBinding()
      if (var10000 == null) {
         return false
      } else {
         return this.hasPassengerWeaponStation() && var10000.getParent() === PassengerWeaponStationParent.HULL
      }
   }

   public fun stopPassengerWeaponSlew(previousYaw: Float, previousPitch: Float, yaw: Float, pitch: Float): FloatArray {
      val binding: PassengerWeaponStationBinding = this.computed().getPassengerWeaponStationBinding()
      if (binding != null && !binding.getSlewStops().isEmpty() && this.isHullParentedPassengerWeaponStation()) {
         val authored: FloatArray = new float[]{-Mth.wrapDegrees(yaw), -pitch}
         val var9: FloatArray = binding.stopSlew(-Mth.wrapDegrees(previousYaw), -previousPitch, authored[0], authored[1])
         return if (Arrays.equals(var9, authored)) new float[]{yaw, pitch} else new float[]{-var9[0], -var9[1]}
      } else {
         return new float[]{yaw, pitch}
      }
   }

   public fun isPassengerStationLocalAim(seatIndex: Int, weaponIndex: Int): Boolean {
      if (seatIndex > 0 && this.isHullParentedPassengerWeaponStation() && this.isPassengerWeaponStationWeapon(seatIndex, weaponIndex)) {
         val var10000: VehicleAimProfile = this.resolveVehicleAimProfile(seatIndex, weaponIndex)
         if (var10000 == null) {
            return false
         } else {
            return var10000.getChannel() === VehicleAimChannel.PASSENGER_WEAPON
               && var10000.getDirectionFrame() === VehicleAimDirectionFrame.PASSENGER_STATION_LOCAL
         }
      } else {
         return false
      }
   }

   public fun isPassengerStationLocalAimController(controller: Entity?): Boolean {
      if (controller != null
         && controller.getVehicle() === this
         && !this.isRemoved()
         && !this.isWreck()
         && controller.isAlive()
         && controller.level() === this.level()) {
         val seat: Int = this.getSeatIndex(controller)
         return seat >= 0 && this.isPassengerStationLocalAim(seat, this.getSelectedWeapon(seat))
      } else {
         return false
      }
   }

   public fun getPassengerStationAimBase(partialTicks: Float): Matrix4d? {
      label11:
      if (!this.isHullParentedPassengerWeaponStation()) {
         return null
      } else {
         val var10000: Vec3 = this.getPassengerWeaponStationPosition()
         return if (var10000 == null)
            null
            else
            VehiclePassengerStationFrame.base(this.getVehicleTransform(partialTicks), var10000, this.getPassengerWeaponStationBaseYawDegrees())
      }
   }

   public fun isPassengerWeaponStationWeapon(seatIndex: Int, weaponIndex: Int): Boolean {
      if (this.hasPassengerWeaponStation() && seatIndex == this.getPassengerWeaponStationControllerIndex()) {
         val var10000: java.lang.String = this.getGunName(seatIndex, weaponIndex)
         if (var10000 == null) {
            return false
         } else {
            val binding: PassengerWeaponStationBinding = this.computed().getPassengerWeaponStationBinding()
            return if (binding == null) var10000 == "PassengerMachineGun" else binding.containsWeapon(var10000)
         }
      } else {
         return false
      }
   }

   public fun isPassengerWeaponStationHeavyMachineGun(seatIndex: Int, weaponIndex: Int): Boolean {
      if (!this.isPassengerWeaponStationWeapon(seatIndex, weaponIndex)) {
         return false
      } else {
         val binding: PassengerWeaponStationBinding = this.computed().getPassengerWeaponStationBinding()
         return binding == null || binding.getWeaponKind() === PassengerWeaponStationWeaponKind.HEAVY_MACHINE_GUN
      }
   }

   public fun isTankMountedHeavyMachineGun(seatIndex: Int, weaponIndex: Int): Boolean {
      return this.getVehicleType() === VehicleType.TANK && this.isPassengerWeaponStationHeavyMachineGun(seatIndex, weaponIndex)
   }

   public fun isTankMountedHeavyMachineGun(data: GunData): Boolean {
      if (this.getVehicleType() != VehicleType.TANK) {
         return false
      } else {
         if (data.vehicleWeaponIdentity != null) {
            val var5: java.lang.String = data.vehicleWeaponIdentity
            val var10000: java.lang.String = if (!StringsKt.isBlank(data.vehicleWeaponIdentity)) var5 else null
            if (var10000 != null) {
               val identity: java.lang.String = var10000
               val seats: java.util.List = this.computed().seats()
               var seatIndex: Int = 0

               for (int var8 = seats.size(); seatIndex < var8; seatIndex++) {
                  val weaponIndex: Int = (seats.get(seatIndex) as SeatInfo).weapons().indexOf(identity)
                  if (weaponIndex >= 0 && this.isTankMountedHeavyMachineGun(seatIndex, weaponIndex)) {
                     return true
                  }
               }

               return false
            }
         }

         return false
      }
   }

   public fun getTurretTransform(partialTicks: Float): Matrix4d {
      return VehicleVecUtils.INSTANCE.getTurretTransform(this, partialTicks)
   }

   public fun getTurretVector(pPartialTicks: Float): Vec3 {
      return VehicleVecUtils.INSTANCE.getTurretVector(this, pPartialTicks)
   }

   public fun getBarrelTransform(partialTicks: Float): Matrix4d {
      return VehicleVecUtils.INSTANCE.getBarrelTransform(this, partialTicks)
   }

   public fun getGunTransform(partialTicks: Float): Matrix4d {
      return VehicleVecUtils.INSTANCE.getGunTransform(this, partialTicks)
   }

   public fun getPassengerWeaponStationBarrelTransform(partialTicks: Float): Matrix4d {
      return VehicleVecUtils.INSTANCE.getPassengerWeaponStationBarrelTransform(this, partialTicks)
   }

   public fun getPassengerWeaponStationVector(partialTicks: Float): Vec3 {
      return VehicleVecUtils.INSTANCE.getPassengerWeaponStationVector(this, partialTicks)
   }

   public fun transformPosition(transform: Matrix4d, x: Double, y: Double, z: Double): Vector4d {
      val var10000: Vector4d = transform.transform(Vector4d(x, y, z, 1.0))
      return var10000
   }

   private fun updateVehiclePoseLifecycle() {
      if (this.level().isClientSide) {
         this.consumeSyncedVehiclePose()
         if (!this.getFlightStrategyOwnsAttitudeThisTick() && this.resolveVehiclePoseProvider() != null && this.isControlledByLocalInstance()) {
            val var5: VehicleChassisPresentationTimeline = this.getVehicleChassisPresentationTimeline()
            val var8: Long = this.level().getGameTime()
            val var10: Vec3 = this.position()
            var5.recordLocalPrediction(var8, var10, this.getYRot())
            this.getVehicleChassisPresentationTimeline().advanceLocal()
            this.invalidateChassisPresentationCache()
         }
      } else {
         val var2: VehiclePoseSnapshot
         if (this.usesStampedFlightPresentation()) {
            val var10000: VehiclePoseComposition = VehiclePoseComposition.INSTANCE
            val var10001: Vec3 = this.position()
            var2 = var10000.flightSample(var10001, this.getYRot(), this.getXRot(), this.roll)
         } else {
            val var3: VehiclePoseComposition = VehiclePoseComposition.INSTANCE
            val var6: VehiclePoseSnapshot = this.getVehiclePoseCurrent()
            val var10002: VehiclePoseProvider = this.resolveVehiclePoseProvider()
            val var10003: Boolean = this.getFlightStrategyOwnsAttitudeThisTick()
            val var10004: Float = this.getXRot()
            val var10005: Float = this.roll
            val var10006: Vec3 = this.position()
            var2 = var3.sample(var6, var10002, var10003, var10004, var10005, var10006, this.getYRot())
            if (var2 == null) {
               return
            }
         }

         this.setVehiclePoseSequence(this.getVehiclePoseSequence() + 1)
         this.setVehiclePosePrevious(this.getVehiclePoseCurrent())
         this.setVehiclePoseCurrent(var2.withAuthority(this.getVehiclePoseSequence(), this.level().getGameTime()))
         this.setVehiclePosePayload(this.getVehiclePoseCurrent().encode())
         this.publishTextSnapshot(VEHICLE_POSE_SNAPSHOT, "vehicle_pose_snapshot", this.getVehiclePosePayload())
         val var4: NetworkTelemetry = NetworkTelemetry.INSTANCE
         val var7: Int = this.getId()
         val var9: Long = this.getVehiclePoseCurrent().getServerTick()
         val var11: Int = this.getVehiclePoseCurrent().getSequence()
         val var12: Double = this.getLastRequestedMovement().y
         val var13: Double = this.getLastResolvedMovement().y
         val var14: Double = this.getLastCollisionStepCandidateDeltaY()
         val var10007: Double = this.getLastCollisionStepAppliedDeltaY()
         val var10008: Vec3 = this.position()
         val var10013: java.lang.Double = this.getVehiclePoseCurrent().resolvedChassisWorldY()
         var4.recordChassisTrace(
            var7,
            var9,
            var11,
            var12,
            var13,
            var14,
            var10007,
            var10008,
            this.getVehiclePoseCurrent().getChassisYawDegrees(),
            this.getVehiclePoseCurrent().getGroundBias(),
            this.getVehiclePoseCurrent().getCollisionStepOffset(),
            this.getVehiclePoseCurrent().getCollisionStepVelocity(),
            var10013 ?: this.getY()
         )
         this.invalidateAttachmentSnapshot()
      }
   }

   private fun consumeSyncedVehiclePose() {
      if (this.level().isClientSide) {
         val payload: java.lang.String = this.entityData.get(VEHICLE_POSE_SNAPSHOT) as java.lang.String
         if (!(payload == this.getVehiclePosePayload())) {
            this.setVehiclePosePayload(payload)
            val var10000: VehiclePoseSnapshot = VehiclePoseSnapshot.Companion.decode(payload)
            if (var10000 != null) {
               var recoveryBaseline: Boolean = false
               if (this.getVehiclePoseCurrent().getSequence() == 0 && this.getVehiclePosePrevious().getSequence() == 0) {
                  this.setVehiclePosePrevious(var10000)
                  this.setVehiclePoseCurrent(var10000)
                  this.setVehiclePoseAbsolutePending(null)
                  recoveryBaseline = true
               } else {
                  if (!var10000.isNewerThan(this.getVehiclePoseCurrent())) {
                     return
                  }

                  var followsAbsolute: Boolean
                  label48: {
                     val absolutePending: PendingVehiclePoseAbsolute = this.getVehiclePoseAbsolutePending()
                     followsAbsolute = absolutePending != null
                        && var10000.getSequence() != absolutePending.getAfterSequence()
                        && var10000.getSequence() - absolutePending.getAfterSequence() > 0
                     if (followsAbsolute) {
                        if (absolutePending.getHardDiscontinuity()
                           || VehicleChassisPresentationTimeline.Companion.isSpatialDiscontinuity(this.getVehiclePoseCurrent(), var10000)) {
                           var7 = true
                           break label48
                        }
                     }

                     var7 = false
                  }

                  if (var7) {
                     this.getVehicleChassisPresentationTimeline().clear()
                     this.vehicleAimController.clearClientPresentation$superbwarfare()
                     this.setVehiclePosePrevious(var10000)
                     this.setVehiclePoseCurrent(var10000)
                     recoveryBaseline = true
                  } else {
                     this.setVehiclePosePrevious(this.getVehiclePoseCurrent())
                     this.setVehiclePoseCurrent(var10000)
                  }

                  if (followsAbsolute) {
                     this.setVehiclePoseAbsolutePending(null)
                  }
               }

               this.setVehiclePoseClientUpdateTick(this.tickCount)
               if (this.usesStampedFlightPresentation()) {
                  this.getVehicleChassisPresentationTimeline().offerFlight(var10000, this.getDeltaMovement().length(), recoveryBaseline)
               } else {
                  this.getVehicleChassisPresentationTimeline().offer(var10000, recoveryBaseline)
               }
            }
         }
      }
   }

   private fun invalidateAttachmentSnapshot() {
      this.vehicleAttachmentResolver.invalidate()
   }

   private fun updateClientAimPresentationControllerEpoch() {
      var var10000: Entity = this.getNthEntity(this.getTurretControllerIndex())
      val turretController: UUID = if (var10000 != null) var10000.getUUID() else null
      val var5: UUID
      if (this.hasPassengerWeaponStation()) {
         var10000 = this.getNthEntity(this.getPassengerWeaponStationControllerIndex())
         var5 = if (var10000 != null) var10000.getUUID() else null
      } else {
         var5 = null
      }

      if (this.getAimPresentationControllerEpochInitialized()) {
         val changedChannels: EnumSet = EnumSet.noneOf(VehicleAimChannel.class)
         if (!(turretController == this.getAimPresentationTurretControllerUuid())) {
            changedChannels.add(VehicleAimChannel.TURRET)
         }

         if (!(var5 == this.getAimPresentationStationControllerUuid())) {
            changedChannels.add(VehicleAimChannel.PASSENGER_WEAPON)
         }

         if (!changedChannels.isEmpty()) {
            this.vehicleAimController.beginClientControllerEpoch$superbwarfare(changedChannels)
            this.getAimPresentationCache().clear()
            this.setAimPresentationCacheTick(Integer.MIN_VALUE)
         }
      }

      this.setAimPresentationControllerEpochInitialized(true)
      this.setAimPresentationTurretControllerUuid(turretController)
      this.setAimPresentationStationControllerUuid(var5)
   }

   internal fun refreshClientAimPresentationFromSyncedData(receiptPartialTicks: Float = ...) {
      if (this.level().isClientSide) {
         this.vehicleAimController
            .consumeClient(this.entityData.get(VEHICLE_AIM_SNAPSHOT) as java.lang.String, RangesKt.coerceIn(receiptPartialTicks, 0.0F, 1.0F))
         this.updateClientAimPresentationControllerEpoch()
      }
   }

   private fun clientAimPresentationPartialTicks(): Float {
      return if (this.level().isClientSide) RangesKt.coerceIn(Minecraft.getInstance().getFrameTime(), 0.0F, 1.0F) else 0.0F
   }

   internal fun shouldApplyClientAimChannel(channel: VehicleAimChannel): Boolean {
      return (this.resolveVehiclePoseProvider() == null || this.resolveVehicleFlightStrategy() != null)
         && !VehicleAimPresentationController.isPredicting(this, channel)
   }

   private fun invalidateChassisPresentationCache() {
      this.vehicleClientPresentationService.invalidateChassisCache()
      this.getAimPresentationCache().clear()
      this.getAimPresentationResolvedSequences().clear()
      this.getAimPresentationAdmissionReasons().clear()
      this.setAimPresentationCacheTick(Integer.MIN_VALUE)
      this.invalidateAttachmentSnapshot()
   }

   public fun handleClientSync() {
      if (this.level().isClientSide && this.usesStampedFlightPresentation()) {
         this.consumeSyncedVehiclePose()
         if (this.getVehicleChassisPresentationTimeline().beginRemote(this.tickCount)) {
            this.vehicleAimController.clearClientPresentation$superbwarfare()
         }

         this.getVehicleChassisPresentationTimeline().advanceRemote(this.tickCount)
         this.invalidateChassisPresentationCache()
      }

      if (this.level() is ServerLevel && this.tickCount % 2 == 0) {
         this.setServerYaw(this.getYRot())
         this.setServerPitch(this.getXRot())
      }

      if (this.isControlledByLocalInstance()) {
         this.interpolationSteps = 0
         this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ())
      }

      if (this.level().isClientSide && this.resolveVehicleFlightStrategy() == null && this.resolveVehiclePoseProvider() != null) {
         this.consumeSyncedVehiclePose()
         if (this.isControlledByLocalInstance()) {
            val var12: VehicleChassisPresentationTimeline = this.getVehicleChassisPresentationTimeline()
            val var10001: Vec3 = this.position()
            if (var12.beginLocal(var10001, this.getYRot())) {
               this.vehicleAimController.clearClientPresentation$superbwarfare()
               this.invalidateChassisPresentationCache()
            }
         } else {
            this.interpolationSteps = 0
            if (this.getVehicleChassisPresentationTimeline().beginRemote(this.tickCount)) {
               this.vehicleAimController.clearClientPresentation$superbwarfare()
            }

            this.getVehicleChassisPresentationTimeline().advanceRemote(this.tickCount)
            val var10000: VehicleChassisPresentation = this.getVehicleChassisPresentationTimeline().resolveRemote(0.0F)
            if (var10000 != null) {
               this.setPos(var10000.getAnchor().x, var10000.getAnchor().y, var10000.getAnchor().z)
               this.setRot(var10000.getChassisYawDegrees(), this.getXRot())
               this.invalidateChassisPresentationCache()
            }
         }
      } else {
         if (this.level().isClientSide && !this.usesStampedFlightPresentation()) {
            this.setVehiclePoseAbsolutePending(null)
            if (this.getVehicleChassisPresentationTimeline().suspendClientOwnership()) {
               this.vehicleAimController.clearClientPresentation$superbwarfare()
               this.invalidateChassisPresentationCache()
            }
         }

         if (this.level().isClientSide
            && this.resolveVehicleFlightStrategy() == null
            && (this.engineInfo is EngineInfo.Track || this.engineInfo is EngineInfo.Wheel)) {
            this.setYRot(
               GroundRestPolicy.INSTANCE
                  .reconcileYaw(
                     this.getYRot(),
                     this.getServerYaw(),
                     GroundRestPolicy.INSTANCE
                           .isAtRest(
                              this.onGround(),
                              this.isInFluidType(),
                              this.getDeltaMovement().horizontalDistanceSqr(),
                              this.forwardInputDown() || this.backInputDown() || this.leftInputDown() || this.rightInputDown()
                           )
                        && java.lang.Math.abs(this.getDeltaRot()) <= 0.015F
                  )
            )
         }

         if (this.interpolationSteps > 0) {
            val var10: Boolean = this.level().isClientSide
               && this.resolveVehicleFlightStrategy() != null
               && this.vehicleFlightController.hasClientInstrumentSnapshot()
            val interpolatedX: Double = this.getX() + (this.xO - this.getX()) / this.interpolationSteps
            val interpolatedY: Double = this.getY() + (this.yO - this.getY()) / this.interpolationSteps
            val interpolatedZ: Double = this.getZ() + (this.zO - this.getZ()) / this.interpolationSteps
            if (!var10) {
               val diffX: Float = Mth.wrapDegrees(this.getServerPitch() - this.getXRot())
               this.setYRot(this.getYRot() + 0.1F * Mth.wrapDegrees(this.getServerYaw() - this.getYRot()))
               this.setXRot(this.getXRot() + 0.1F * diffX)
            }

            this.setPos(interpolatedX, interpolatedY, interpolatedZ)
            this.interpolationSteps += -1
         }
      }
   }

   public open fun lerpTo(x: Double, y: Double, z: Double, yaw: Float, pitch: Float, interpolationSteps: Int, teleport: Boolean) {
      val clientFlight: Boolean = this.level().isClientSide && this.resolveVehicleFlightStrategy() != null
      val smoothFlightAbsolute: Boolean = teleport
         && clientFlight
         && this.vehicleFlightController.hasClientInstrumentSnapshot()
         && !FlightPositionCorrection.INSTANCE.shouldSnap(this.position().distanceToSqr(Vec3(x, y, z)), this.getDeltaMovement().length())
      if (smoothFlightAbsolute) {
         this.syncPacketPositionCodec(x, y, z)
      }

      if (teleport && !smoothFlightAbsolute) {
         val target: Vec3 = Vec3(x, y, z)
         val usesProviderTimeline: Boolean = this.level().isClientSide
            && this.resolveVehiclePoseProvider() != null
            && this.resolveVehicleFlightStrategy() == null
         val poseAlreadyMatches: Boolean = usesProviderTimeline && this.poseMatchesVanillaAbsolute(this.getVehiclePoseCurrent(), target, yaw)
         val hardDiscontinuity: Boolean = usesProviderTimeline
            && !poseAlreadyMatches
            && VehicleChassisPresentationTimeline.Companion
               .isSpatialDiscontinuity(
                  this.getVehiclePoseCurrent(),
                  VehiclePoseSnapshot.copy$default(this.getVehiclePoseCurrent(), 0, 0L, yaw, 0.0F, 0.0F, 0.0F, 0.0F, 0.0, 0.0, 0.0, target, 1019, null)
               )
         this.syncPacketPositionCodec(x, y, z)
         this.interpolationSteps = 0
         if (usesProviderTimeline && !hardDiscontinuity) {
            if (poseAlreadyMatches) {
               this.setVehiclePosePrevious(this.getVehiclePoseCurrent())
               this.setVehiclePoseClientUpdateTick(this.tickCount)
               this.setVehiclePoseAbsolutePending(null)
            } else {
               this.setVehiclePoseAbsolutePending(PendingVehiclePoseAbsolute(target, yaw, this.getVehiclePoseCurrent().getSequence(), false))
            }

            this.invalidateChassisPresentationCache()
         } else {
            if (usesProviderTimeline) {
               this.getVehicleChassisPresentationTimeline().clear()
               this.vehicleAimController.clearClientPresentation$superbwarfare()
               this.setVehiclePoseAbsolutePending(PendingVehiclePoseAbsolute(target, yaw, this.getVehiclePoseCurrent().getSequence(), true))
            } else {
               this.setVehiclePoseAbsolutePending(null)
            }

            val stationaryGroundRefresh: Boolean = this.level().isClientSide
               && !clientFlight
               && !usesProviderTimeline
               && (this.engineInfo is EngineInfo.Track || this.engineInfo is EngineInfo.Wheel)
            if (stationaryGroundRefresh && this.engineInfo !is EngineInfo.WheelChair) {
               val var20: java.lang.Float = GroundRotationRefresh.INSTANCE.refreshAngle(this.getYRot(), yaw, this.getServerYaw())
               val var21: java.lang.Float = GroundRotationRefresh.INSTANCE.refreshAngle(this.getXRot(), pitch, this.getServerPitch())
               this.xO = x
               this.yO = y
               this.zO = z
               this.setPos(x, y, z)
               if (var20 != null) {
                  this.setYRot(var20 % 360.0F)
                  this.yRotO = var20
               }

               if (var21 != null) {
                  this.setXRot(var21 % 360.0F)
                  this.xRotO = var21
               }

               this.interpolationSteps = 10
               this.invalidateChassisPresentationCache()
            } else {
               val refreshYawx: Float = GroundRotationRefresh.INSTANCE.angle(yaw, this.getServerYaw(), stationaryGroundRefresh)
               val refreshPitchx: Float = GroundRotationRefresh.INSTANCE.angle(pitch, this.getServerPitch(), stationaryGroundRefresh)
               this.xO = x
               this.yO = y
               this.zO = z
               this.setPos(x, y, z)
               this.setRot(refreshYawx, refreshPitchx)
               this.yRotO = refreshYawx
               this.xRotO = refreshPitchx
               this.invalidateChassisPresentationCache()
            }
         }
      } else {
         this.xO = x
         this.yO = y
         this.zO = z
         this.interpolationSteps = if (this.level().isClientSide && this.resolveVehiclePoseProvider() != null && !clientFlight)
            0
            else
            (if (clientFlight) RangesKt.coerceAtLeast(interpolationSteps, 1) else 10)
         if (clientFlight) {
            this.vehicleFlightController.beginClientPositionInterpolation(this.interpolationSteps)
         }
      }
   }

   private fun poseMatchesVanillaAbsolute(pose: VehiclePoseSnapshot, target: Vec3, wireYaw: Float): Boolean {
      val decodedPoseYaw: Float = (byte)(pose.getChassisYawDegrees() * 256.0F / 360.0F) * 360 / 256.0F
      val var10000: Vec3 = pose.getAnchor()
      return var10000 != null && var10000.distanceToSqr(target) < 1.0E-6 && decodedPoseYaw == wireYaw
   }

   public open fun getDismountLocationForPassenger(passenger: LivingEntity): Vec3 {
      val index: Int = this.getTagSeatIndex(passenger as Entity)
      val var10000: Vec3
      if (index < 0) {
         val var3: Vec3 = super.getDismountLocationForPassenger(passenger)
         var10000 = var3
      } else {
         var10000 = this.getDismountLocationForIndex(passenger, index)
      }

      return var10000
   }

   public fun getDismountLocationForIndex(passenger: LivingEntity, index: Int): Vec3 {
      val seats: java.util.List = this.computed().seats()
      var var10000: Vec3
      if (0 <= index && index < seats.size()) {
         val fallbackCandidate: DismountInfo = (seats.get(index) as SeatInfo).getDismountInfo()
         val solved: Vec3 = if (fallbackCandidate != null) fallbackCandidate.getPosition() else null
         if (fallbackCandidate != null && solved != null) {
            val worldPosition: Vector4d = this.transformPosition(this.getTransformFromString(fallbackCandidate.getTransform()), solved.x, solved.y, solved.z)
            var10000 = Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
         } else {
            var10000 = null
         }
      } else {
         var10000 = null
      }

      val var8: Vec3 = this.legacyDismountCandidate(passenger)
      if (!this.obb.isEmpty()) {
         this.updateOBB()
      }

      val var10: Vec3 = this.position()
      val var10001: Float = this.getYRot()
      val var10002: AABB = this.getBoundingBox()
      val var9: Vec3 = VehicleDismountSolver.solve(
         var10,
         var10001,
         var10002,
         this.getOBBs(),
         this.onGround(),
         passenger.getBbWidth().toDouble(),
         passenger.getBbHeight().toDouble(),
         var10000,
         var8,
         VehicleEntity::getDismountLocationForIndex$lambda$178,
         VehicleEntity::getDismountLocationForIndex$lambda$180
      )
      var10000 = var9
      if (var9 == null) {
         var10000 = super.getDismountLocationForPassenger(passenger)
      }

      return var10000
   }

   public fun resolveStepOutLocation(passenger: LivingEntity, exitPoint: Vec3): Vec3 {
      if (!this.obb.isEmpty()) {
         this.updateOBB()
      }

      val var10000: Vec3 = this.position()
      val var10001: Float = this.getYRot()
      val var10002: AABB = this.getBoundingBox()
      return VehicleDismountSolver.solveStepOut(
         var10000,
         var10001,
         var10002,
         this.getOBBs(),
         this.onGround(),
         passenger.getBbWidth().toDouble(),
         passenger.getBbHeight().toDouble(),
         exitPoint,
         VehicleEntity::resolveStepOutLocation$lambda$181,
         VehicleEntity::resolveStepOutLocation$lambda$183
      )
   }

   private fun legacyDismountCandidate(passenger: LivingEntity): Vec3? {
      val vec3d: Vec3 = VehicleMiscUtils.getDismountOffset(
         this, (double)(this.getBbWidth() * Mth.SQRT_OF_TWO), (double)(passenger.getBbWidth() * Mth.SQRT_OF_TWO)
      )
      val ox: Double = this.getX() - vec3d.x
      val oz: Double = this.getZ() + vec3d.z
      val exitPos: BlockPos = BlockPos(Mth.floor(ox), Mth.floor(this.getY()), Mth.floor(oz))
      val floorPos: BlockPos = exitPos.below()
      if (!this.level().isWaterAt(floorPos)) {
         val list: java.util.List = ArrayList()
         val exitHeight: Double = this.level().getBlockFloorHeight(exitPos)
         if (DismountHelper.isBlockFloorValid(exitHeight)) {
            list.add(Vec3(ox, exitPos.getY().toDouble() + exitHeight, oz))
         }

         val floorHeight: Double = this.level().getBlockFloorHeight(floorPos)
         if (DismountHelper.isBlockFloorValid(floorHeight)) {
            list.add(Vec3(ox, floorPos.getY().toDouble() + floorHeight, oz))
         }

         val var10000: UnmodifiableIterator = passenger.getDismountPoses().iterator()
         val var14: UnmodifiableIterator = var10000

         while (var14.hasNext()) {
            val entityPose: Pose = var14.next() as Pose

            for (Vec3 vec3d2 : list) {
               if (DismountHelper.canDismountTo(this.level() as CollisionGetter, vec3d2, passenger, entityPose)) {
                  passenger.setPose(entityPose)
                  return vec3d2
               }
            }
         }
      }

      return null
   }

   public fun dismount(passenger: LivingEntity): Vec3 {
      val fallback: Vec3 = this.legacyDismountCandidate(passenger)
      if (!this.obb.isEmpty()) {
         this.updateOBB()
      }

      var var10000: Vec3 = this.position()
      val var10001: Float = this.getYRot()
      val var10002: AABB = this.getBoundingBox()
      val solved: Vec3 = VehicleDismountSolver.solve(
         var10000,
         var10001,
         var10002,
         this.getOBBs(),
         this.onGround(),
         passenger.getBbWidth().toDouble(),
         passenger.getBbHeight().toDouble(),
         fallback,
         null,
         VehicleEntity::dismount$lambda$184,
         VehicleEntity::dismount$lambda$186
      )
      var10000 = solved
      if (solved == null) {
         var10000 = super.getDismountLocationForPassenger(passenger)
      }

      return var10000
   }

   public fun getEjectionPosition(passenger: LivingEntity, index: Int): Vec3 {
      val seats: java.util.List = this.computed().seats()
      if (index >= seats.size()) {
         val var9: Vec3 = passenger.position()
         return var9
      } else {
         val dismountInfo: DismountInfo = (seats.get(index) as SeatInfo).getDismountInfo()
         if (dismountInfo != null) {
            var var7: Vec3 = dismountInfo.getEjectPosition()
            if (var7 == null) {
               var7 = passenger.position()
               return var7
            } else {
               val worldPosition: Vector4d = this.transformPosition(this.getTransformFromString(dismountInfo.getTransform()), var7.x, var7.y, var7.z)
               return Vec3(worldPosition.x, worldPosition.y, worldPosition.z)
            }
         } else {
            val var10000: Vec3 = passenger.position()
            return var10000
         }
      }
   }

   public fun allowEjection(seatIndex: Int): Boolean {
      val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), seatIndex) as SeatInfo
      if (var10000 != null) {
         val var2: DismountInfo = var10000.getDismountInfo()
         if (var2 != null) {
            return var2.getCanEject()
         }
      }

      return false
   }

   public fun removeSeatIndexTag(entity: Entity) {
      entity.getPersistentData().remove("SBWSeatIndex")
   }

   public fun getEjectionMovement(entity: LivingEntity?, index: Int): Vec3 {
      val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), index) as SeatInfo
      if (var10000 != null) {
         val var12: DismountInfo = var10000.getDismountInfo()
         if (var12 != null) {
            val force: Double = var12.getEjectForce()
            val stringOrVec3: StringOrVec3 = var12.getEjectDirection()
            if (stringOrVec3 == null) {
               val var18: Vec3 = this.getDeltaMovement().add(this.getUpVec(1.0F).scale(force))
               return var18
            }

            if (stringOrVec3.isString()) {
               val var16: Vec3 = this.getDeltaMovement()
               val var10002: java.lang.String = stringOrVec3.getString()
               val var17: Vec3 = var16.add(this.getVectorFromString(var10002, 1.0F, this.getSeatIndex(entity as Entity)).scale(force))
               return var17
            }

            val var14: Vec3 = stringOrVec3.getVec3()
            val worldPosition: Vector4d = this.transformPosition(
               this.getTransformFromString(var12.getTransform()),
               var14.x + stringOrVec3.getVec3().x,
               var14.y + stringOrVec3.getVec3().y,
               var14.z + stringOrVec3.getVec3().z
            )
            val worldPositionO: Vector4d = this.transformPosition(this.getTransformFromString(var12.getTransform()), var14.x, var14.y, var14.z)
            val var15: Vec3 = this.getDeltaMovement()
               .add(
                  Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z)
                     .vectorTo(Vec3(worldPosition.x, worldPosition.y, worldPosition.z))
                     .normalize()
                     .scale(force)
               )
            return var15
         }
      }

      val var13: Vec3 = this.getDeltaMovement()
      return var13
   }

   public fun allowFreeCam(): Boolean {
      return this.computed().getAllowFreeCam()
   }

   public fun getUpVec(ticks: Float): Vec3 {
      val transform: Matrix4d = this.getVehicleTransform(ticks)
      val force0: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val force1: Vector4d = this.transformPosition(transform, 0.0, 1.0, 0.0)
      val var10000: Vec3 = Vec3(force0.x, force0.y, force0.z).vectorTo(Vec3(force1.x, force1.y, force1.z))
      return var10000
   }

   public fun getRightVec(ticks: Float): Vec3 {
      val transform: Matrix4d = this.getVehicleTransform(ticks)
      val force0: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val force1: Vector4d = this.transformPosition(transform, -1.0, 0.0, 0.0)
      val var10000: Vec3 = Vec3(force0.x, force0.y, force0.z).vectorTo(Vec3(force1.x, force1.y, force1.z))
      return var10000
   }

   public open fun push(pX: Double, pY: Double, pZ: Double) {
   }

   public fun getBarrelVector(pPartialTicks: Float): Vec3 {
      val transform: Matrix4d = this.getBarrelTransform(pPartialTicks)
      val rootPosition: Vector4d = this.transformPosition(transform, 0.0, 0.0, 0.0)
      val targetPosition: Vector4d = this.transformPosition(transform, 0.0, 0.0, 1.0)
      val var10000: Vec3 = Vec3(rootPosition.x, rootPosition.y, rootPosition.z).vectorTo(Vec3(targetPosition.x, targetPosition.y, targetPosition.z))
      return var10000
   }

   public fun getBarrelXRot(pPartialTicks: Float): Float {
      return Mth.lerp(pPartialTicks, this.getTurretXRotO() - this.xRotO, this.getTurretXRot() - this.getXRot())
   }

   public fun getBarrelYRot(pPartialTick: Float): Float {
      return -Mth.wrapDegrees(Mth.rotLerp(pPartialTick, this.getTurretYRotO() - this.yRotO, this.getTurretYRot() - this.getYRot()))
   }

   public fun getGunXRot(pPartialTicks: Float): Float {
      return Mth.lerp(pPartialTicks, this.gunXRotO - this.xRotO, this.gunXRot - this.getXRot())
   }

   public fun getGunYRot(pPartialTick: Float): Float {
      return -Mth.wrapDegrees(Mth.rotLerp(pPartialTick, this.gunYRotO - this.yRotO, this.gunYRot - this.getYRot()))
   }

   public fun getTurretYaw(pPartialTick: Float): Float {
      return Mth.rotLerp(pPartialTick, this.getTurretYRotO(), this.getTurretYRot())
   }

   public fun getTurretPitch(pPartialTick: Float): Float {
      return Mth.lerp(pPartialTick, this.getTurretXRotO(), this.getTurretXRot())
   }

   public fun getCameraPos(entity: Entity, partialTicks: Float): Vec3 {
      val var10000: VehicleSeatPoseSnapshot = this.resolveVehicleSeatPose(entity, partialTicks, false)
      return if (var10000 != null) var10000.getEyePosition() else VehicleVecUtils.INSTANCE.getCameraPos(this, entity, partialTicks)
   }

   public fun cameraDirection(entity: Entity, partialTicks: Float): Vec3 {
      val var10000: VehicleSeatPoseSnapshot = this.resolveVehicleSeatPose(entity, partialTicks, false)
      if (var10000 != null) {
         val var5: Vec3 = var10000.getDirection()
         if (var5 != null) {
            return var5
         }
      }

      return VehicleVecUtils.INSTANCE.getCameraDirection(this, entity, partialTicks)
   }

   public fun getZoomPos(entity: Entity, partialTicks: Float): Vec3 {
      val var10000: VehicleSeatPoseSnapshot = this.resolveVehicleSeatPose(entity, partialTicks, true)
      return if (var10000 != null) var10000.getEyePosition() else VehicleVecUtils.INSTANCE.getZoomPos(this, entity, partialTicks)
   }

   public open fun getZoomDirection(entity: Entity, partialTicks: Float): Vec3 {
      val var10000: VehicleSeatPoseSnapshot = this.resolveVehicleSeatPose(entity, partialTicks, true)
      if (var10000 != null) {
         val var5: Vec3 = var10000.getDirection()
         if (var5 != null) {
            return var5
         }
      }

      return VehicleVecUtils.INSTANCE.getZoomDirection(this, entity, partialTicks)
   }

   public fun gearRot(tickDelta: Float): Float {
      val var10000: FarVehiclePresentation = FarVehicleCopies.frame(this)
      if (var10000 != null) {
         val var2: FarVehicleSnapshot = var10000.getSnapshot()
         if (var2 != null) {
            return var2.getGear()
         }
      }

      return Mth.lerp(tickDelta, this.gearRotO, this.gearRot)
   }

   public fun wingSweep(partialTick: Float): Float {
      val var10000: FarVehiclePresentation = FarVehicleCopies.frame(this)
      if (var10000 != null) {
         val var2: FarFixedWingVisualState = var10000.getFixedWingControls()
         if (var2 != null) {
            return var2.getWingSweep()
         }
      }

      return Mth.lerp(partialTick, this.wingSweepO, this.wingSweep)
   }

   private fun hasFiniteFixedWingMotion(motion: Vec3): Boolean {
      var var2: Double = motion.x
      if (!java.lang.Double.isInfinite(motion.x) && !java.lang.Double.isNaN(var2)) {
         var2 = motion.y
         if (!java.lang.Double.isInfinite(motion.y) && !java.lang.Double.isNaN(var2)) {
            var2 = motion.z
            if (!java.lang.Double.isInfinite(motion.z) && !java.lang.Double.isNaN(var2)) {
               var2 = motion.lengthSqr() * 400.0
               if (!java.lang.Double.isInfinite(var2) && !java.lang.Double.isNaN(var2)) {
                  return true
               }
            }
         }
      }

      return false
   }

   public open fun setDeltaMovement(pDeltaMovement: Vec3) {
      if (this.isFixedWingFlightVehicle()) {
         if (this.hasFiniteFixedWingMotion(pDeltaMovement)) {
            super.setDeltaMovement(pDeltaMovement)
         }
      } else {
         val currentMomentum: Vec3 = this.getDeltaMovement()
         if (pDeltaMovement.lengthSqr() > currentMomentum.lengthSqr()) {
            val acceleration: Vec3 = pDeltaMovement.subtract(currentMomentum)
            if (acceleration.lengthSqr() > 8.0) {
               val finalMomentum: Vec3 = currentMomentum.add(acceleration.normalize().scale(0.125))
               super.setDeltaMovement(this.limitGroundSpeed(finalMomentum))
               return
            }
         }

         super.setDeltaMovement(this.limitGroundSpeed(pDeltaMovement))
      }
   }

   private fun limitGroundSpeed(motion: Vec3): Vec3 {
      val var10000: VehicleType = this.getVehicleType()
      switch (var10000 == null ? -1 : VehicleEntity.WhenMappings.$EnumSwitchMapping$8[var10000.ordinal()]) {
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
            val horizontalSq: Double = motion.x * motion.x + motion.z * motion.z
            if (motion.x * motion.x + motion.z * motion.z <= 3.0 * 3.0) {
               return motion
            }

            val scale: Double = 3.0 / java.lang.Math.sqrt(horizontalSq)
            return Vec3(motion.x * scale, motion.y, motion.z * scale)
         default:
            return motion
      }
   }

   public open fun addDeltaMovement(pAddend: Vec3) {
      if (this.isFixedWingFlightVehicle()) {
         if (this.hasFiniteFixedWingMotion(pAddend)) {
            val var5: Vec3 = this.getDeltaMovement().add(pAddend)
            if (this.hasFiniteFixedWingMotion(var5)) {
               super.setDeltaMovement(var5)
            }
         }
      } else {
         var pAddendx: Vec3 = pAddend
         val length: Double = pAddend.length()
         if (length > 0.1) {
            pAddendx = pAddend.scale(0.1 / length)
         }

         super.addDeltaMovement(pAddendx)
      }
   }

   public open fun getSensitivity(original: Double, zoom: Boolean, seatIndex: Int, isOnGround: Boolean): Double {
      val sensitivity: Vec3 = this.computed().seats().get(seatIndex).getSensitivity()
      return if (zoom)
         sensitivity.x * original
         else
         (if (Minecraft.getInstance().options.getCameraType().isFirstPerson()) sensitivity.y * original else sensitivity.z * original)
   }

   public fun isEnclosed(index: Int): Boolean {
      val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), index) as SeatInfo
      if (var10000 == null) {
         return false
      } else if (var10000.isEnclosed() == null) {
         return var10000.getHidePassenger()
      } else {
         val var4: java.lang.Boolean = var10000.isEnclosed()
         return var4
      }
   }

   public fun isEnclosed(passenger: Entity?): Boolean {
      return this.isEnclosed(this.getSeatIndex(passenger))
   }

   public fun exposesPassengerToFire(passenger: Entity?): Boolean {
      val var10000: SeatInfo = this.getSeat(passenger)
      return var10000 != null && var10000.getExposedToFire() && !this.isEnclosed(passenger)
   }

   public fun banHand(entity: LivingEntity?): Boolean {
      val index: Int = this.getSeatIndex(entity as Entity)
      val gunData: GunData = this.getGunData(index)
      val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), index) as SeatInfo
      if (var10000 == null) {
         return false
      } else {
         return gunData != null || var10000.getBanHand()
      }
   }

   public fun hidePassenger(index: Int): Boolean {
      val seats: java.util.List = this.computed().seats()
      return index >= 0 && index < seats.size() && (seats.get(index) as SeatInfo).getHidePassenger()
   }

   public fun hidePassenger(passenger: Entity?): Boolean {
      return this.hidePassenger(this.getSeatIndex(passenger))
   }

   public fun getAmmoCount(living: LivingEntity?): Int {
      val var10000: GunData = this.getGunData(this.getSeatIndex(living as Entity))
      return if (var10000 == null) 0 else this.getAmmo(var10000)
   }

   public fun getAmmoCount(seatIndex: Int): Int {
      val var10000: GunData = this.getGunData(seatIndex)
      return if (var10000 == null) 0 else this.getAmmo(var10000)
   }

   public fun getAmmoCount(weaponName: String): Int {
      val var10000: GunData = this.getGunData(weaponName)
      return if (var10000 == null) 0 else this.getAmmo(var10000)
   }

   public fun getAmmo(data: GunData): Int {
      return if (data.useBackpackAmmo()) data.backupAmmoCount.get() else data.ammo.get()
   }

   public fun createVehicleItemState(): CompoundTag {
      val var10000: ResourceLocation = ForgeRegistries.ENTITY_TYPES.getKey(this.getType())
      if (var10000 == null) {
         return CompoundTag()
      } else {
         val full: CompoundTag = CompoundTag()
         this.addAdditionalSaveData(full)
         val state: CompoundTag = CompoundTag()
         state.putInt("Schema", 1)
         state.putString("EntityType", var10000.toString())
         state.merge(VehicleItemDurableState.INSTANCE.project(full))
         val var6: CompoundTag = this.armamentForVehicleItem()
         if (var6 != null) {
            state.put("AircraftArmament", var6 as Tag)
         }

         return state
      }
   }

   private fun armamentForVehicleItem(): CompoundTag? {
      val it: Tag = this.getPersistentData().get("BvpAircraftArmament")
      val var10000: CompoundTag = it as? CompoundTag
      if ((it as? CompoundTag) == null) {
         return null
      } else {
         val var2: CompoundTag = var10000.copy()
         var2.remove("LastFire")
         return if (!var2.isEmpty()) var2 else null
      }
   }

   public fun restoreVehicleItemState(state: CompoundTag): Boolean {
      if (!this.level().isClientSide && !this.isRemoved() && !this.isWreck()) {
         val var10000: ImmutableList = this.passengers
         if ((var10000 as java.util.Collection).isEmpty()) {
            if (!this.isValidVehicleItemState(state)) {
               return false
            }

            val durable: CompoundTag = VehicleItemDurableState.INSTANCE.forRestore(state, this.armsGunsOnFirstBoarding())

            var var3: Boolean
            try {
               this.readAdditionalSaveData(durable)
               val var4: Tag = state.get("AircraftArmament")
               val var9: CompoundTag = var4 as? CompoundTag
               if ((var4 as? CompoundTag) != null) {
                  this.getPersistentData().put("BvpAircraftArmament", var9.copy() as Tag)
               }

               label51: {
                  this.setWreck(false)
                  AircraftDamageSections.clearKillRoll(this)
                  this.setAircraftWreckStart(-1L)
                  this.setAircraftWreckMotionX(0.0F)
                  this.setAircraftWreckMotionY(0.0F)
                  this.setAircraftWreckMotionZ(0.0F)
                  this.setAircraftWreckWings(-1)
                  this.setAircraftWreckImpactTime(-1L)
                  this.aircraftWreckBounces = 0
                  this.setSympatheticDetonated(false)
                  this.setTurretBurned(false)
                  this.setTurretBurnTimer(0)
                  val var10001: Vec3 = Vec3.ZERO
                  this.setDeltaMovement(var10001)
                  this.deltaMovementO = Vec3.ZERO
                  this.setPower(0.0F)
                  this.setServerYaw(this.getYRot())
                  this.setServerPitch(this.getXRot())
                  this.getAcceptedHelicopterAtgmCameraRays().clear()
                  if (!this.isWreck() && this.passengers.isEmpty()) {
                     val var8: Float = this.getHealth()
                     if (!java.lang.Float.isInfinite(var8) && !java.lang.Float.isNaN(var8) && this.getHealth() >= 0.0F) {
                        var10 = true
                        break label51
                     }
                  }

                  var10 = false
               }

               var3 = var10
            } catch (var7: RuntimeException) {
               var3 = false
            }

            return var3
         }
      }

      return false
   }

   private fun isValidVehicleItemState(state: CompoundTag): Boolean {
      val var10000: ResourceLocation = ForgeRegistries.ENTITY_TYPES.getKey(this.getType())
      if (var10000 != null) {
         val var19: java.lang.String = var10000.toString()
         if (var19 != null) {
            if (state.getInt("Schema") == 1 && state.getString("EntityType") == var19) {
               val var20: java.util.Set = state.getAllKeys()
               val healthFields: java.lang.Iterable = var20
               var var21: Boolean
               if (var20 is java.util.Collection && (var20 as java.util.Collection).isEmpty()) {
                  var21 = false
               } else {
                  val var5: java.util.Iterator = healthFields.iterator()

                  while (true) {
                     if (!var5.hasNext()) {
                        var21 = false
                        break
                     }

                     val key: java.lang.String = var5.next() as java.lang.String
                     if (!(key == "Schema")
                        && !(key == "EntityType")
                        && !(key == "AircraftArmament")
                        && !VehicleItemDurableState.INSTANCE.getKeys().contains(key)) {
                        var21 = true
                        break
                     }
                  }
               }

               if (!var21) {
                  val var12: Array<Pair>
                  for (Pair var16 : var12) {
                     val var17: java.lang.String = var16.component1() as java.lang.String
                     val var18: Float = (var16.component2() as java.lang.Number).floatValue()
                     if (!state.contains(var17, 5)) {
                        return false
                     }

                     val value: Float = state.getFloat(var17)
                     if (java.lang.Float.isInfinite(var18)
                        || java.lang.Float.isNaN(var18)
                        || var18 < 0.0F
                        || java.lang.Float.isInfinite(value)
                        || java.lang.Float.isNaN(value)
                        || value < 0.0F
                        || value > var18 + 0.001F) {
                        return false
                     }
                  }

                  if (!VehicleItemDurableState.INSTANCE.validBoardingMarker(state)) {
                     return false
                  }

                  if (state.contains("Override") && !state.contains("Override", 8)) {
                     return false
                  }

                  if (state.contains("WeaponState") && state.get("WeaponState") !is CompoundTag) {
                     return false
                  }

                  if (state.contains("Inventory") && state.get("Inventory") !is CompoundTag) {
                     return false
                  }

                  if (state.contains("Energy") && state.get("Energy") !is IntTag) {
                     return false
                  }

                  if (state.contains("SBWModuleStates") && !this.validVehicleItemModuleState(state.get("SBWModuleStates"))) {
                     return false
                  }

                  if (state.contains("DogTagIcon") && !this.validVehicleItemDogTag(state.get("DogTagIcon"))) {
                     return false
                  }

                  if (state.contains("BvpSpentEraBricks") && state.get("BvpSpentEraBricks") !is CompoundTag) {
                     return false
                  }

                  if (state.contains("AircraftArmament") && state.get("AircraftArmament") !is CompoundTag) {
                     return false
                  }

                  val var14: Boolean = this.getMaxPassengers() == 0
                  if (this.validVehicleItemWeaponIndices(state.get("SelectedWeapon"), var14)
                     && this.validVehicleItemWeaponIndices(state.get("SecondaryWeapon"), var14)) {
                     return true
                  }

                  return false
               }
            }

            return false
         }
      }

      return false
   }

   private fun validVehicleItemWeaponIndices(tag: Tag?, allowMissing: Boolean): Boolean {
      if (tag == null) {
         return allowMissing
      } else if (tag is IntArrayTag && (tag as IntArrayTag).getAsIntArray().length == this.getMaxPassengers()) {
         var seatIndex: Int = 0

         for (int var4 = ((IntArrayTag)tag).getAsIntArray().length; seatIndex < var4; seatIndex++) {
            val weaponCount: Int = this.getWeaponIds(seatIndex).size()
            val index: Int = (tag as IntArrayTag).getAsIntArray()[seatIndex]
            if (index < -1 || index >= weaponCount) {
               return false
            }
         }

         return true
      } else {
         return false
      }
   }

   private fun validVehicleItemModuleState(tag: Tag?): Boolean {
      if (tag !is CompoundTag) {
         return false
      } else {
         for (java.lang.String id : ((CompoundTag)tag).getAllKeys()) {
            if (ResourceLocation.tryParse(id) == null) {
               return false
            }

            val health: Tag = (tag as CompoundTag).get(id)
            val var10000: CompoundTag = health as? CompoundTag
            if ((health as? CompoundTag) == null) {
               return false
            }

            val maximum: Float = var10000.getFloat("MaxHealth")
            val var8: Float = var10000.getFloat("Health")
            if (java.lang.Float.isInfinite(maximum)
               || java.lang.Float.isNaN(maximum)
               || maximum <= 0.0F
               || java.lang.Float.isInfinite(var8)
               || java.lang.Float.isNaN(var8)
               || var8 < 0.0F
               || var8 > maximum) {
               return false
            }
         }

         return true
      }
   }

   private fun validVehicleItemDogTag(tag: Tag?): Boolean {
      if (tag !is ListTag) {
         return false
      } else {
         val `$this$all$iv`: java.lang.Iterable = tag as java.lang.Iterable
         var var10000: Boolean
         if (tag as java.lang.Iterable is java.util.Collection && ((tag as java.lang.Iterable) as java.util.Collection).isEmpty()) {
            var10000 = true
         } else {
            val var4: java.util.Iterator = `$this$all$iv`.iterator()

            while (true) {
               if (!var4.hasNext()) {
                  var10000 = true
                  break
               }

               val entry: Tag = var4.next() as Tag
               if (entry !is IntArrayTag || (entry as IntArrayTag).getAsIntArray().length > 16) {
                  var10000 = false
                  break
               }
            }
         }

         return var10000
      }
   }

   public open fun getPickResult(): ItemStack? {
      val var1: ItemStack = VehicleItemLifecycleProviders.createFromEntity(this)
      if (var1 != null) {
         return var1
      } else if (!this.getRetrieveItems().isEmpty()) {
         return CollectionsKt.firstOrNull(this.getRetrieveItems()) as ItemStack
      } else {
         val var10000: ContainerBlockItem.Companion = ContainerBlockItem.Companion
         val var10001: EntityType = this.getType()
         return var10000.createInstance(var10001)
      }
   }

   public open fun useAircraftCamera(seatIndex: Int): Boolean {
      val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), seatIndex) as SeatInfo
      if (var10000 != null) {
         val var2: CameraPos = var10000.getCameraPos()
         if (var2 != null) {
            return var2.getUseAircraftCamera()
         }
      }

      return false
   }

   @OnlyIn(Dist.CLIENT)
   public open fun getCameraRotation(partialTicks: Float, player: Player, zoom: Boolean, isFirstPerson: Boolean): Vec2? {
      return VehicleCameraResolver.INSTANCE.rotation(VehicleCameraRequest(this, player, partialTicks, zoom, isFirstPerson))
   }

   @OnlyIn(Dist.CLIENT)
   public open fun getCameraPosition(partialTicks: Float, player: Player, zoom: Boolean, isFirstPerson: Boolean): Vec3? {
      return VehicleCameraResolver.INSTANCE.position(VehicleCameraRequest(this, player, partialTicks, zoom, isFirstPerson))
   }

   @OnlyIn(Dist.CLIENT)
   public fun useFixedCameraPos(entity: Entity?): Boolean {
      val var10000: SeatInfo = CollectionsKt.getOrNull(this.computed().seats(), this.getSeatIndex(entity)) as SeatInfo
      if (var10000 != null) {
         val var2: CameraPos = var10000.getCameraPos()
         if (var2 != null) {
            return var2.getUseFixedCameraPos()
         }
      }

      return false
   }

   public open fun <T> getCapability(cap: Capability<T?>, side: Direction?): LazyOptional<T?> {
      if (cap === ForgeCapabilities.ENERGY && this.hasEnergyStorage()) {
         val var4: LazyOptional = this.inventoryEnergyService.energyCapability().cast()
         return var4
      } else if (cap === ForgeCapabilities.ITEM_HANDLER && this.hasContainer()) {
         val var3: LazyOptional = this.inventoryEnergyService.itemCapability().cast()
         return var3
      } else {
         val var10000: LazyOptional = super.getCapability(cap, side)
         return var10000
      }
   }

   public open fun <T> getCapability(cap: Capability<T?>): LazyOptional<T?> {
      return this.getCapability(cap, null)
   }

   public open fun invalidateCaps() {
      super.invalidateCaps()
      if (this.hasContainer()) {
         this.inventoryEnergyService.invalidateItemCapability()
      }

      if (this.hasEnergyStorage()) {
         this.inventoryEnergyService.invalidateEnergyCapability()
      }
   }

   public open fun reviveCaps() {
      super.reviveCaps()
      if (this.hasContainer()) {
         this.inventoryEnergyService.reviveItemCapability()
      }

      if (this.hasEnergyStorage()) {
         this.inventoryEnergyService.reviveEnergyCapability()
      }
   }

   public fun getDefaultZoom(entity: Entity?): Double {
      val gunData: GunData = this.getGunData(this.getSeatIndex(entity))
      return if (gunData != null) gunData.get(GunProp.DEFAULT_ZOOM).doubleValue() else 1.0
   }

   public open fun canCrushEntities(): Boolean {
      return true
   }

   public fun fixedEngine() {
      this.move(MoverType.SELF, Vec3(0.0, this.getDeltaMovement().y, 0.0))
      if (this.onGround()) {
         val var10001: Vec3 = Vec3.ZERO
         this.setDeltaMovement(var10001)
      } else {
         this.setDeltaMovement(Vec3(0.0, this.getDeltaMovement().y, 0.0))
      }
   }

   public fun releaseSmokeDecoy(vec3: Vec3) {
      VehicleWeaponUtils.releaseSmokeDecoy(this, vec3)
   }

   public fun releaseDecoy() {
      if (AircraftCountermeasures.Companion.definition(this) == null) {
         VehicleWeaponUtils.releaseDecoy(this)
      }
   }

   public fun getFlareLevel(): Int {
      return (this.entityData.get(AIRCRAFT_COUNTERMEASURE_LEVELS) as java.lang.Number).intValue() and 255
   }

   public fun getChaffLevel(): Int {
      val var10000: AircraftCountermeasureWire = AircraftCountermeasureWire.INSTANCE
      val var10001: Any = this.entityData.get(AIRCRAFT_COUNTERMEASURE_LEVELS)
      return var10000.chaff((var10001 as java.lang.Number).intValue())
   }

   public fun getAircraftThreatLevel(): Int {
      val var10000: AircraftCountermeasureWire = AircraftCountermeasureWire.INSTANCE
      val var10001: Any = this.entityData.get(AIRCRAFT_COUNTERMEASURE_LEVELS)
      return var10000.threat((var10001 as java.lang.Number).intValue())
   }

   public fun isChaffEmitting(): Boolean {
      val var10000: AircraftCountermeasureWire = AircraftCountermeasureWire.INSTANCE
      val var10001: Any = this.entityData.get(AIRCRAFT_COUNTERMEASURE_LEVELS)
      return var10000.emitting((var10001 as java.lang.Number).intValue())
   }

   public fun isRadarEmitting(): Boolean {
      val var10000: AircraftCountermeasureWire = AircraftCountermeasureWire.INSTANCE
      val var10001: Any = this.entityData.get(AIRCRAFT_COUNTERMEASURE_LEVELS)
      return var10000.radarEmitting((var10001 as java.lang.Number).intValue())
   }

   public fun getIncomingMissileWarning(): Int {
      val var10000: AircraftCountermeasureWire = AircraftCountermeasureWire.INSTANCE
      val var10001: Any = this.entityData.get(AIRCRAFT_COUNTERMEASURE_LEVELS)
      return var10000.incoming((var10001 as java.lang.Number).intValue())
   }

   public fun getFlareCooldownTicks(): Int {
      val var10000: AircraftCountermeasureWire = AircraftCountermeasureWire.INSTANCE
      val var10001: Any = this.entityData.get(AIRCRAFT_COUNTERMEASURE_TIMERS)
      return var10000.flareCooldown((var10001 as java.lang.Number).intValue())
   }

   public fun getChaffCooldownTicks(): Int {
      val var10000: AircraftCountermeasureWire = AircraftCountermeasureWire.INSTANCE
      val var10001: Any = this.entityData.get(AIRCRAFT_COUNTERMEASURE_TIMERS)
      return var10000.chaffCooldown((var10001 as java.lang.Number).intValue())
   }

   public fun getCountermeasureProgram(): Program {
      val var10000: AircraftCountermeasures.Program.Companion = AircraftCountermeasures.Program.Companion
      val var10001: AircraftCountermeasureWire = AircraftCountermeasureWire.INSTANCE
      val var10002: Any = this.entityData.get(AIRCRAFT_COUNTERMEASURE_TIMERS)
      return var10000.fromCode(var10001.program((var10002 as java.lang.Number).intValue()))
   }

   public fun getChaffBurstSeq(): Int {
      val var10000: AircraftCountermeasureWire = AircraftCountermeasureWire.INSTANCE
      val var10001: Any = this.entityData.get(AIRCRAFT_COUNTERMEASURE_TIMERS)
      return var10000.chaffBurstSeq((var10001 as java.lang.Number).intValue())
   }

   public fun getFlareBurstSeq(): Int {
      val var10000: AircraftCountermeasureWire = AircraftCountermeasureWire.INSTANCE
      val var10001: Any = this.entityData.get(AIRCRAFT_COUNTERMEASURE_TIMERS)
      return var10000.flareBurstSeq((var10001 as java.lang.Number).intValue())
   }

   public fun cycleCountermeasureProgram(player: ServerPlayer) {
      this.aircraftCountermeasures.cycleProgram(player)
   }

   public fun acceptCrewCountermeasureInput(player: ServerPlayer, keys: Short) {
      if (player.getVehicle() === this && !player.isSpectator() && player.isAlive()) {
         this.aircraftCountermeasures.acceptCrewInput(this.level().getGameTime(), (keys and 64) != 0, (keys and 512) != 0)
      }
   }

   public fun getCountermeasureCartridges(): Pair<Int, Int>? {
      val it: Int = this.entityData.get(AIRCRAFT_COUNTERMEASURE_TIMERS) as Int
      val var10000: AircraftCountermeasureWire = AircraftCountermeasureWire.INSTANCE
      return if (var10000.hasCounts(it))
         TuplesKt.to(AircraftCountermeasureWire.INSTANCE.flareCount(it), AircraftCountermeasureWire.INSTANCE.chaffCount(it))
         else
         null
   }

   internal fun publishAircraftCountermeasures(levels: Int, timers: Int) {
      if (!this.level().isClientSide) {
         this.entityData.set(AIRCRAFT_COUNTERMEASURE_LEVELS, levels)
         this.entityData.set(AIRCRAFT_COUNTERMEASURE_TIMERS, timers)
      }
   }

   public fun terrainCompact(positions: MutableList<Vec3>) {
      VehicleMotionUtils.INSTANCE.terrainCompact(this, positions)
   }

   public fun getWheelsTransform(partialTicks: Float): Matrix4d {
      return VehicleMotionUtils.INSTANCE.getWheelsTransform(this, partialTicks)
   }

   public fun moveOnDragonTeeth() {
      if (!this.usesAircraftTerrainContact()) {
         if (this !is DeckSurfaceEntity) {
            VehicleMotionUtils.INSTANCE.handleVehicleMoveOnDragonTeeth(this)
         }
      }
   }

   public fun collideBlocks() {
      if (!this.usesAircraftTerrainContact()) {
         if (this !is DeckSurfaceEntity) {
            if (this.tickCount % 4 == 0) {
               if (this.computed().getEngineType() != EngineType.FIXED) {
                  if (!(this.getDeltaMovement().lengthSqr() < 0.01)) {
                     VehicleMotionUtils.INSTANCE.collideBlocks(this)
                  }
               }
            }
         }
      }
   }

   public open fun fitEntityCollisionBounds(nativeBounds: AABB): AABB {
      return nativeBounds
   }

   public override fun usesDetailedProjectileCollision(): Boolean {
      return this.isInitialized && !this.computed().getAircraftSurfaceModules().isEmpty()
   }

   public override fun clipProjectile(start: Vec3, end: Vec3): Hit? {
      return AircraftSurfaceModules.clipProjectile(this, start, end)
   }

   public open fun usesAircraftHitMesh(): Boolean {
      return false
   }

   public open fun aircraftHitModules(start: Vec3, end: Vec3): List<ResourceLocation> {
      return CollectionsKt.emptyList()
   }

   public open fun aircraftHitMeshOutline(): Map<ResourceLocation, FloatArray>? {
      return null
   }

   public open fun detailedProjectileRadius(): Double {
      return 0.0
   }

   protected open fun makeBoundingBox(): AABB {
      if (this.isInitialized && !this.level().isClientSide) {
         AircraftSurfaceProjectileIndex.INSTANCE.update(this)
      }

      if (this.level().isClientSide) {
         val physical: AABB = FarVehicleCopies.INSTANCE.visualBounds(this)
         if (physical != null) {
            return physical
         }
      }

      val var4: AircraftCollisionSnapshot = this.getAircraftCollisionSnapshot(1.0F)
      if (var4 != null) {
         AircraftCollisionIndex.INSTANCE.update(this, var4.getQueryBounds())
         return var4.getQueryBounds()
      } else {
         if (this.isInitialized) {
            AircraftCollisionIndex.INSTANCE.remove(this)
         }

         val var10001: AABB = super.makeBoundingBox()
         return this.fitEntityCollisionBounds(var10001)
      }
   }

   public fun getAircraftCollisionSnapshot(partialTicks: Float): AircraftCollisionSnapshot? {
      if (this.isInitialized && this.usesAircraftTerrainContact()) {
         val var10000: AircraftTerrainContact = this.computed().getAircraftTerrainContact()
         if (var10000 == null) {
            return null
         } else {
            val mask: Int = AircraftWreckBreakup.mask(this)
            val impacted: Boolean = this.getAircraftWreckImpactTime() >= 0L
            if (this.sectionCollisionTick != this.tickCount) {
               this.sectionCollisionTick = this.tickCount
               val memoable: java.util.List = AircraftDamageSections.goneBoxes(this)
               if (memoable.size() != this.goneSectionBoxes.size()) {
                  this.collisionMemo = null
               }

               this.goneSectionBoxes = memoable
            }

            val var20: Boolean = partialTicks == 1.0F
            if (partialTicks == 1.0F) {
               val snapshot: AircraftCollisionSnapshot = this.collisionMemo
               if (this.collisionMemo != null
                  && this.collisionMemoTick == this.tickCount
                  && this.collisionMemoX == this.getX()
                  && this.collisionMemoY == this.getY()
                  && this.collisionMemoZ == this.getZ()
                  && this.collisionMemoYaw == this.getYRot()
                  && this.collisionMemoPitch == this.getXRot()
                  && this.collisionMemoRoll == this.roll
                  && this.collisionMemoGear == this.getSynchedGearRot()
                  && this.collisionMemoMask == mask
                  && this.collisionMemoImpact == impacted
                  && this.collisionMemoDefinition === var10000) {
                  return snapshot
               }
            }

            val var22: AircraftCollisionSnapshot.Companion = AircraftCollisionSnapshot.Companion
            val var10002: Matrix4d = this.getVehicleTransform(partialTicks)
            val var10003: Float = this.getSynchedGearRot()
            val `$this$any$iv`: java.lang.Iterable = var10000.bodyVolumes()
            var var23: Boolean
            if (`$this$any$iv` is java.util.Collection && (`$this$any$iv` as java.util.Collection).isEmpty()) {
               var23 = false
            } else {
               label144: {
                  for (Object element$iv : $this$any$iv) {
                     if (!((`element$iv` as AircraftTerrainBox).getBone() == "hull")) {
                        var23 = true
                        break label144
                     }
                  }

                  var23 = false
               }
            }

            val var21: AircraftCollisionSnapshot = var22.create(
               var10000,
               var10002,
               var10003,
               mask,
               impacted,
               if (var23) AircraftSurfaceModules.INSTANCE.boneMatrices$superbwarfare(this, partialTicks) else null,
               this.goneSectionBoxes,
               AircraftDamageSections.surfaceBoxes(this)
            )
            if (var20) {
               this.collisionMemo = var21
               this.collisionMemoTick = this.tickCount
               this.collisionMemoX = this.getX()
               this.collisionMemoY = this.getY()
               this.collisionMemoZ = this.getZ()
               this.collisionMemoYaw = this.getYRot()
               this.collisionMemoPitch = this.getXRot()
               this.collisionMemoRoll = this.roll
               this.collisionMemoGear = this.getSynchedGearRot()
               this.collisionMemoMask = mask
               this.collisionMemoImpact = impacted
               this.collisionMemoDefinition = var10000
            }

            return var21
         }
      } else {
         return null
      }
   }

   internal fun refreshSectionCollision() {
      this.sectionCollisionTick = Integer.MIN_VALUE
      this.collisionMemo = null
   }

   @JvmOverloads
   public fun clipPhysicalCollision(start: Vec3, end: Vec3, partialTicks: Float = 1.0F): EntityHitResult? {
      val var10000: AircraftCollisionSnapshot = this.getAircraftCollisionSnapshot(partialTicks)
      if (var10000 != null) {
         val var5: Vec3 = var10000.clip(start, end)
         if (var5 != null) {
            return EntityHitResult(this, var5)
         }
      }

      return null
   }

   internal fun entityCollisionObbs(): List<OBB> {
      val var10000: AircraftCollisionSnapshot = this.getAircraftCollisionSnapshot(1.0F)
      if (var10000 != null) {
         val var1: java.util.List = var10000.activeObbs$superbwarfare()
         if (var1 != null) {
            return var1
         }
      }

      return this.getOBBs()
   }

   internal fun usesAircraftPhysicalCollision(): Boolean {
      return this.isInitialized && this.usesAircraftTerrainContact()
   }

   private inline fun withBoundsBatch(block: () -> Unit) {
      label29: {
         val var3: Int = this.boundsBatch++

         try {
            block.invoke()
         } catch (var4: java.lang.Throwable) {
            InlineMarker.finallyStart(1)
            this.boundsBatch += -1
            if (this.boundsBatch == 0 && this.boundsPending) {
               this.boundsPending = false
               this.refreshPhysicalCollisionBounds()
            }

            InlineMarker.finallyEnd(1)
         }

         InlineMarker.finallyStart(1)
         this.boundsBatch += -1
         if (this.boundsBatch == 0 && this.boundsPending) {
            this.boundsPending = false
            this.refreshPhysicalCollisionBounds()
         }

         InlineMarker.finallyEnd(1)
      }
   }

   private fun refreshPhysicalCollisionBounds() {
      if (this.boundsBatch > 0) {
         this.boundsPending = true
      } else if (this.isInitialized) {
         if (!this.usesAircraftTerrainContact()) {
            AircraftCollisionIndex.INSTANCE.remove(this)
         } else {
            this.setBoundingBox(this.makeBoundingBox())
         }
      }
   }

   public open fun setXRot(value: Float) {
      super.setXRot(value)
      this.refreshPhysicalCollisionBounds()
   }

   public open fun setYRot(value: Float) {
      super.setYRot(value)
      this.refreshPhysicalCollisionBounds()
   }

   public open fun onAddedToWorld() {
      super.onAddedToWorld()
      if (!this.level().isClientSide) {
         AircraftSurfaceProjectileIndex.INSTANCE.update(this)
      }

      this.refreshPhysicalCollisionBounds()
      this.updateOBB()
   }

   public open fun onRemovedFromWorld() {
      AircraftSurfaceProjectileIndex.INSTANCE.remove(this)
      AircraftCollisionIndex.INSTANCE.remove(this)
      super.onRemovedFromWorld()
   }

   public override fun isInObb(entity: Entity, movement: Vec3): Boolean {
      return if (this.usesAircraftPhysicalCollision$superbwarfare()
            || entity is VehicleEntity && (entity as VehicleEntity).usesAircraftPhysicalCollision$superbwarfare())
         VehicleEntityContacts.INSTANCE.find(this, entity, movement) != null
         else
         OBBEntity.DefaultImpls.isInObb(this, entity, movement)
   }

   public open fun getMovementCollisionBounds(): AABB {
      return this.makeBoundingBox()
   }

   public fun vCollide(pVec: Vec3): Vec3 {
      return VehicleCollisionEnvironmentService.collide$default(this.vehicleCollisionEnvironmentService, pVec, false, 2, null)
   }

   public fun vMove(pType: MoverType, pPos: Vec3) {
      VehicleCollisionEnvironmentService.move$default(this.vehicleCollisionEnvironmentService, pType, pPos, false, null, 12, null)
   }

   internal fun resolveCollisionBoundingBox(movement: Vec3, bounds: AABB, entityCollisions: List<VoxelShape>): Vec3 {
      val var10000: Vec3 = Entity.collideBoundingBox(this, movement, bounds, this.level(), entityCollisions)
      return var10000
   }

   internal fun backOffFromEdgeForCollision(movement: Vec3, movementType: MoverType): Vec3 {
      val var10000: Vec3 = this.maybeBackOffFromEdge(movement, movementType)
      return var10000
   }

   internal fun isHorizontalCollisionMinorForCollision(resolvedMovement: Vec3): Boolean {
      return this.isHorizontalCollisionMinor(resolvedMovement)
   }

   internal fun setOnGroundForCollision(collidedBelow: Boolean, resolvedMovement: Vec3) {
      this.setOnGroundWithKnownMovement(collidedBelow, resolvedMovement)
   }

   protected open fun checkSupportingBlock(onGround: Boolean, movement: Vec3?) {
      if (onGround) {
         val bounds: AABB = this.getBoundingBox()
         val below: AABB = AABB(bounds.minX, bounds.minY - 1.0E-6, bounds.minZ, bounds.maxX, bounds.minY, bounds.maxZ)
         var var10000: VehicleSupportingBlockSearch = this.supportingBlockSearch
         var var10001: Level = this.level()
         var found: Boolean = var10000.find(var10001, this, below)
         if (found || this.onGroundNoBlocks) {
            this.mainSupportingBlockPos = this.supportingBlockOptional(found)
         } else if (movement != null) {
            var10000 = this.supportingBlockSearch
            var10001 = this.level()
            val var10002: Entity = this
            val var10003: AABB = below.move(-movement.x, 0.0, -movement.z)
            found = var10000.find(var10001, var10002, var10003)
            this.mainSupportingBlockPos = this.supportingBlockOptional(found)
         }

         this.onGroundNoBlocks = !found
      } else {
         this.onGroundNoBlocks = false
         if (this.mainSupportingBlockPos.isPresent()) {
            this.mainSupportingBlockPos = Optional.empty()
         }
      }
   }

   private fun supportingBlockOptional(found: Boolean): Optional<BlockPos> {
      if (!found) {
         val var6: Optional = Optional.empty()
         return var6
      } else {
         val search: VehicleSupportingBlockSearch = this.supportingBlockSearch
         val current: Optional = this.mainSupportingBlockPos
         if (this.mainSupportingBlockPos.isPresent()) {
            val var10000: Any = current.get()
            if ((var10000 as BlockPos).getX() == search.getX()
               && (var10000 as BlockPos).getY() == search.getY()
               && (var10000 as BlockPos).getZ() == search.getZ()) {
               return current
            }
         }

         val var5: Optional = Optional.of(BlockPos(search.getX(), search.getY(), search.getZ()))
         return var5
      }
   }

   internal fun acceptWheelSupportPitch(pitch: Float) {
      this.applyVehicleFlightAttitude(this.getYRot(), pitch, this.roll)
      this.vehicleFlightController.acceptGroundContactPitch(pitch)
   }

   internal fun getOnPositionForCollision(offset: Float): BlockPos {
      val var10000: BlockPos = this.getOnPos(offset)
      return var10000
   }

   private fun usesAircraftTerrainContact(): Boolean {
      if (this.getVehicleType() === VehicleType.AIRPLANE || this.getVehicleType() === VehicleType.HELICOPTER) {
         val var10000: AircraftTerrainContact = this.computed().getAircraftTerrainContact()
         if (var10000 != null && var10000.valid()) {
            return true
         }
      }

      return false
   }

   public open fun move(movementType: MoverType, movement: Vec3) {
      val aircraftTerrain: AircraftTerrainContact = this.computed().getAircraftTerrainContact()
      if (this.level().isClientSide
         || aircraftTerrain == null
         || !aircraftTerrain.valid()
         || this.getVehicleType() != VehicleType.AIRPLANE && this.getVehicleType() != VehicleType.HELICOPTER) {
         val fixedWing: Boolean = this.isFixedWingFlightVehicle()
         val previousPosition: Vec3 = this.position()
         val incomingVelocity: Vec3 = this.getDeltaMovement()
         if (fixedWing && !this.level().isClientSide) {
            this.fixedWingGroundContactService.beginMove(movement)
            this.vehicleCollisionEnvironmentService.move(movementType, movement, false, VehicleEntity::move$lambda$202)
         } else {
            VehicleCollisionEnvironmentService.move$default(
               this.vehicleCollisionEnvironmentService, movementType, movement, !fixedWing && !this.level().isClientSide, null, 8, null
            )
         }

         if (fixedWing) {
            val var10000: FixedWingGroundContactService = this.fixedWingGroundContactService
            var10000.afterMove(movement, incomingVelocity, previousPosition)
         } else if (!(this.lastTickSpeed < 0.2) && this.collisionCoolDown <= 0 && this !is DroneEntity) {
            val driver: Entity = this.getLastDriver()
            if (this.verticalCollision) {
               if (this.getVehicleType() === VehicleType.AIRPLANE
                  && (this.getSynchedGearRot() > 0.15 && this !is Tom6Entity || Mth.abs(this.roll) > 20.0F || Mth.abs(this.getXRot()) > 30.0F)) {
                  val var11: RegistryAccess = this.level().registryAccess()
                  val var16: Entity = this
                  var var19: Entity = driver
                  if (driver == null) {
                     var19 = this
                  }

                  this.hurt(
                     ModDamageTypes.causeVehicleStrikeDamage(var11, var16, var19),
                     if (this.isWreck())
                        0.0F
                        else
                        (float)((double)(8.toFloat() + Mth.abs(this.roll * 0.2F)) * (this.lastTickSpeed - 0.4) * (this.lastTickSpeed - 0.4))
                  )
                  val var12: Direction = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z())
                     .getOpposite()
                  this.bounceVertical(var12)
               } else if (this.getVehicleType() === VehicleType.HELICOPTER) {
                  val var10001: RegistryAccess = this.level().registryAccess()
                  val var10002: Entity = this
                  var var10003: Entity = driver
                  if (driver == null) {
                     var10003 = this
                  }

                  this.hurt(
                     ModDamageTypes.causeVehicleStrikeDamage(var10001, var10002, var10003),
                     if (this.isWreck()) 0.0F else (float)(10.toDouble() * ((this.lastTickSpeed - 0.4) * (this.lastTickSpeed - 0.4)))
                  )
                  val var8: Direction = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z())
                     .getOpposite()
                  this.bounceVertical(var8)
               } else if (Mth.abs(this.lastTickVerticalSpeed.toFloat()) > 0.4) {
                  val var9: RegistryAccess = this.level().registryAccess()
                  val var15: Entity = this
                  var var18: Entity = driver
                  if (driver == null) {
                     var18 = this
                  }

                  this.hurt(
                     ModDamageTypes.causeVehicleStrikeDamage(var9, var15, var18),
                     if (this.isWreck())
                        0.0F
                        else
                        (float)(
                           24.toDouble() * ((Mth.abs.toDouble()(this.lastTickVerticalSpeed.toFloat()) - 0.4) * (this.lastTickSpeed - 0.4) * (this.lastTickSpeed - 0.4))
                        )
                  )
                  if (!this.level().isClientSide) {
                     this.level().playSound(null, this, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, this.getSoundSource(), 1.0F, 1.0F)
                  }

                  val var10: Direction = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z())
                     .getOpposite()
                  this.bounceVertical(var10)
               }
            }

            if (this.horizontalCollision && !this.collisionResponse.touchedVehicleThisTick()) {
               val var13: RegistryAccess = this.level().registryAccess()
               val var17: Entity = this
               var var20: Entity = driver
               if (driver == null) {
                  var20 = this
               }

               this.hurt(
                  ModDamageTypes.causeVehicleStrikeDamage(var13, var17, var20), (float)(18.toDouble() * ((this.lastTickSpeed - 0.2) * (this.lastTickSpeed - 0.2)))
               )
               val var14: Direction = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite()
               this.bounceHorizontal(var14)
               if (!this.level().isClientSide) {
                  this.level().playSound(null, this, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, this.getSoundSource(), 1.0F, 1.0F)
               }

               this.collisionCoolDown = 4
               this.crash = true
               this.setPower(this.getPower() * 0.8F)
            }
         }
      } else {
         this.aircraftTerrainCollisionService.move(movement)
      }
   }

   public open fun bounceHorizontal(direction: Direction) {
      VehicleMotionUtils.INSTANCE.bounceHorizontal(this, direction)
   }

   public fun hasRecentFixedWingWorldContact(): Boolean {
      return this.isFixedWingFlightVehicle() && (this.aircraftTerrainCollisionService.recentContact() || this.fixedWingGroundContactService.recentContact())
   }

   public fun bounceVertical(direction: Direction) {
      VehicleMotionUtils.INSTANCE.bounceVertical(this, direction)
   }

   public fun pushNew(pX: Double, pY: Double, pZ: Double) {
      val var10001: Vec3 = this.getDeltaMovement().add(pX, pY, pZ)
      this.setDeltaMovement(var10001)
   }

   public fun supportEntities() {
      VehicleMotionUtils.INSTANCE.supportEntities(this)
   }

   public fun getRandom(): RandomSource {
      val var10000: RandomSource = this.random
      return var10000
   }

   public fun crushEntities() {
      VehicleMotionUtils.INSTANCE.crushEntities(this)
   }

   public fun getForwardDirection(): Vector3f {
      val var10000: Vector3f = Vector3f(
            Mth.sin(-this.getYRot() * (java.lang.Math.PI / 180.0).toFloat()), 0.0F, Mth.cos(this.getYRot() * (java.lang.Math.PI / 180.0).toFloat())
         )
         .normalize()
      return var10000
   }

   public fun getRightDirection(): Vector3f {
      val var10000: Vector3f = Vector3f(
            Mth.cos(-this.getYRot() * (java.lang.Math.PI / 180.0).toFloat()), 0.0F, Mth.sin(this.getYRot() * (java.lang.Math.PI / 180.0).toFloat())
         )
         .normalize()
      return var10000
   }

   public fun getEngineSound(): SoundEvent? {
      return this.computed().getEngineSound()
   }

   public fun getAcceleration(): Double {
      return this.absoluteSpeed - this.absoluteSpeedO
   }

   public open fun getTrackAnimationLength(): Int {
      return 100
   }

   public fun hasDecoy(): Boolean {
      return this.computed().getHasDecoy()
   }

   public open fun engineRunning(): Boolean {
      return if (this.isFixedWingFlightVehicle()) !this.isWreck() && this.fixedWingEngineSoundPower() > 0.001F else Math.abs(this.getPower()) > 0.0F
   }

   private fun fixedWingEngineSoundPower(): Float {
      val var3: VehicleFlightStrategy = this.resolveVehicleFlightStrategy()
      val var10000: FixedWingFlightStrategy = var3 as? FixedWingFlightStrategy
      if ((var3 as? FixedWingFlightStrategy) == null) {
         return 0.0F
      } else {
         val referenceThrust: Double = var10000.getProfile().getMassKg() * var10000.getHandling().getDryAccelerationMps2()
         val thrust: Double = this.getVehicleFlightInstrumentSnapshot(1.0F).getThrust()
         return if (!java.lang.Double.isInfinite(thrust)
               && !java.lang.Double.isNaN(thrust)
               && !java.lang.Double.isInfinite(referenceThrust)
               && !java.lang.Double.isNaN(referenceThrust)
               && !(referenceThrust <= 0.0))
            RangesKt.coerceIn(thrust / referenceThrust, 0.0, 1.5).toFloat()
            else
            0.0F
      }
   }

   public open fun getRetrieveItems(): List<ItemStack> {
      return CollectionsKt.listOf(ContainerBlockItem.Companion.createInstance(this))
   }

   @JvmStatic
   fun `getPower$delegate`(var0: VehicleEntity): Any {
      return POWER
   }

   @JvmStatic
   fun `getDeltaRot$delegate`(var0: VehicleEntity): Any {
      return DELTA_ROT
   }

   @JvmStatic
   fun `getDecoyReady$delegate`(var0: VehicleEntity): Any {
      return DECOY_READY
   }

   @JvmStatic
   fun `getSynchedPropellerRot$delegate`(var0: VehicleEntity): Any {
      return SYNCHED_PROPELLER_ROT
   }

   @JvmStatic
   fun `getPlaneBreak$delegate`(var0: VehicleEntity): Any {
      return PLANE_BREAK
   }

   @JvmStatic
   fun `getSynchedGearRot$delegate`(var0: VehicleEntity): Any {
      return SYNCHED_GEAR_ROT
   }

   @JvmStatic
   fun `getGearUp$delegate`(var0: VehicleEntity): Any {
      return GEAR_UP
   }

   @JvmStatic
   fun `getSynchedWingSweep$delegate`(var0: VehicleEntity): Any {
      return SYNCHED_WING_SWEEP
   }

   @JvmStatic
   fun `getWingSweepSwept$delegate`(var0: VehicleEntity): Any {
      return WING_SWEEP_SWEPT
   }

   @JvmStatic
   fun `getSubEngineDamaged$delegate`(var0: VehicleEntity): Any {
      return SUB_ENGINE_DAMAGED
   }

   @JvmStatic
   fun `getSubEngineHealth$delegate`(var0: VehicleEntity): Any {
      return SUB_ENGINE_HEALTH
   }

   @JvmStatic
   fun `getMainEngineDamaged$delegate`(var0: VehicleEntity): Any {
      return MAIN_ENGINE_DAMAGED
   }

   @JvmStatic
   fun `getMainEngineHealth$delegate`(var0: VehicleEntity): Any {
      return MAIN_ENGINE_HEALTH
   }

   @JvmStatic
   fun `getLeftWheelDamaged$delegate`(var0: VehicleEntity): Any {
      return L_WHEEL_DAMAGED
   }

   @JvmStatic
   fun `getLeftWheelHealth$delegate`(var0: VehicleEntity): Any {
      return L_WHEEL_HEALTH
   }

   @JvmStatic
   fun `getRightWheelDamaged$delegate`(var0: VehicleEntity): Any {
      return R_WHEEL_DAMAGED
   }

   @JvmStatic
   fun `getRightWheelHealth$delegate`(var0: VehicleEntity): Any {
      return R_WHEEL_HEALTH
   }

   @JvmStatic
   fun `getTurretDamaged$delegate`(var0: VehicleEntity): Any {
      return TURRET_DAMAGED
   }

   @JvmStatic
   fun `getTurretHealth$delegate`(var0: VehicleEntity): Any {
      return TURRET_HEALTH
   }

   @JvmStatic
   fun `getSelectedWeapon$delegate`(var0: VehicleEntity): Any {
      return SELECTED_WEAPON
   }

   @JvmStatic
   fun `getSecondaryWeapon$delegate`(var0: VehicleEntity): Any {
      return SECONDARY_WEAPON
   }

   @JvmStatic
   fun `getChargeProgress$delegate`(var0: VehicleEntity): Any {
      return CHARGE_PROGRESS
   }

   @JvmStatic
   fun `getLaserScale$delegate`(var0: VehicleEntity): Any {
      return LASER_SCALE
   }

   @JvmStatic
   fun `getLaserScaleO$delegate`(var0: VehicleEntity): Any {
      return LASER_SCALE_O
   }

   @JvmStatic
   fun `getLaserLength$delegate`(var0: VehicleEntity): Any {
      return LASER_LENGTH
   }

   @JvmStatic
   fun `getServerYaw$delegate`(var0: VehicleEntity): Any {
      return SERVER_YAW
   }

   @JvmStatic
   fun `getServerPitch$delegate`(var0: VehicleEntity): Any {
      return SERVER_PITCH
   }

   @JvmStatic
   fun `getCannonRecoilTime$delegate`(var0: VehicleEntity): Any {
      return CANNON_RECOIL_TIME
   }

   @JvmStatic
   fun `getCannonRecoilForce$delegate`(var0: VehicleEntity): Any {
      return CANNON_RECOIL_FORCE
   }

   @JvmStatic
   fun `getOverride$delegate`(var0: VehicleEntity): Any {
      return OVERRIDE
   }

   @JvmStatic
   fun `getLastAttackerUUID$delegate`(var0: VehicleEntity): Any {
      return LAST_ATTACKER_UUID
   }

   @JvmStatic
   fun `getLastDriverUUID$delegate`(var0: VehicleEntity): Any {
      return LAST_DRIVER_UUID
   }

   @JvmStatic
   fun `getDogTagIcon$delegate`(var0: VehicleEntity): Any {
      return DOG_TAG_ICON
   }

   @JvmStatic
   fun `getAiTurretTargetUUID$delegate`(var0: VehicleEntity): Any {
      return AI_TURRET_TARGET_UUID
   }

   @JvmStatic
   fun `getAiPassengerWeaponTargetUUID$delegate`(var0: VehicleEntity): Any {
      return AI_PASSENGER_WEAPON_TARGET_UUID
   }

   @JvmStatic
   fun `getYawWhileShoot$delegate`(var0: VehicleEntity): Any {
      return YAW_WHILE_SHOOT
   }

   @JvmStatic
   fun `getHornVolume$delegate`(var0: VehicleEntity): Any {
      return HORN_VOLUME
   }

   @JvmStatic
   fun `isWreck$delegate`(var0: VehicleEntity): Any {
      return IS_WRECK
   }

   @JvmStatic
   fun `getAircraftWreckStart$delegate`(var0: VehicleEntity): Any {
      return AIRCRAFT_WRECK_START
   }

   @JvmStatic
   fun `getAircraftWreckMotionX$delegate`(var0: VehicleEntity): Any {
      return AIRCRAFT_WRECK_MOTION_X
   }

   @JvmStatic
   fun `getAircraftWreckMotionY$delegate`(var0: VehicleEntity): Any {
      return AIRCRAFT_WRECK_MOTION_Y
   }

   @JvmStatic
   fun `getAircraftWreckMotionZ$delegate`(var0: VehicleEntity): Any {
      return AIRCRAFT_WRECK_MOTION_Z
   }

   @JvmStatic
   fun `getAircraftWreckWings$delegate`(var0: VehicleEntity): Any {
      return AIRCRAFT_WRECK_WINGS
   }

   @JvmStatic
   fun `getAircraftWreckImpactTime$delegate`(var0: VehicleEntity): Any {
      return AIRCRAFT_WRECK_IMPACT_TIME
   }

   @JvmStatic
   fun `getSympatheticDetonated$delegate`(var0: VehicleEntity): Any {
      return SYMPATHETIC_DETONATED
   }

   @JvmStatic
   fun `getTurretBurned$delegate`(var0: VehicleEntity): Any {
      return TURRET_BURNED
   }

   @JvmStatic
   fun `getTurretBurnTimer$delegate`(var0: VehicleEntity): Any {
      return TURRET_BURN_TIMER
   }

   @JvmStatic
   fun `getHoverMode$delegate`(var0: VehicleEntity): Any {
      return HOVER_MODE
   }

   public fun horn() {
      this.setHornVolume(this.getHornVolume() + 0.7F)
   }

   public fun hornWorking(): Boolean {
      return Math.abs(this.getHornVolume()) > 0.05
   }

   public fun stuka(): Boolean {
      return this.getXRot() > 5.0F && this.getXRot() < 175.0F && this.getDeltaMovement().y < -0.4 && !this.onGround()
   }

   public fun heliCrash(): Boolean {
      return this.getVehicleType() === VehicleType.HELICOPTER && this.getHealth() < this.getMaxHealth() * 0.1F && !this.onGround()
   }

   public fun vehicleSkip(): Boolean {
      return this.engineInfo is EngineInfo.Wheel
         && this.engineInfo !is EngineInfo.WheelChair
         && (if (this.engineInfo is EngineInfo.Track) this.drift() else this.upInputDown())
         && this.onGround()
         && this.getDeltaMovement().horizontalDistanceSqr() > (if (this.engineInfo is EngineInfo.Track) 4.0E-4 else 0.01)
   }

   public fun drift(): Boolean {
      return this.upInputDown() && (this.rightInputDown() || this.leftInputDown())
   }

   public fun support(entity: Entity) {
      VehicleMotionUtils.INSTANCE.support(this, entity)
   }

   @OnlyIn(Dist.CLIENT)
   public open fun firstPersonAmmoComponent(data: GunData, player: Player?): Component {
      val name: java.lang.String = data.get(GunProp.NAME)
      if (name == null || StringsKt.isBlank(name)) {
         val var7: MutableComponent = Component.empty()
         return var7 as Component
      } else {
         val var6: Int = HighRateAmmoHud.INSTANCE.selected(this, player)
         val var10000: MutableComponent = Component.translatable(name, new Object[]{if (var6 == Integer.MAX_VALUE) "∞" else var6})
         return var10000 as Component
      }
   }

   @OnlyIn(Dist.CLIENT)
   public fun thirdPersonAmmoComponent(data: GunData, player: Player?): Component {
      return this.firstPersonAmmoComponent(data, player)
   }

   public override fun getOBBs(): MutableList<OBB> {
      return this.combatStateOwner
         .getCollisionBoxes()
         .select(this.obb, this.hasFixedWingLandingGear(), this.getSynchedGearRot(), this.omitsRunningGearHitboxes())
   }

   public open fun omitsRunningGearHitboxes(): Boolean {
      return this.computed().getEngineType() === EngineType.TRACK
   }

   public fun getEnergyDataAccessor(): EntityDataAccessor<Int> {
      return ENERGY
   }

   public fun generateWreckageLoot() {
      val var10000: WreckageLootDataManager = WreckageLootDataManager.INSTANCE
      val var10001: EntityType = this.getType()
      val var34: WreckageLootData = var10000.getLootData(var10001)
      if (var34 != null) {
         if (!var34.getPools().isEmpty()) {
            val cosmeticTurret: Boolean = VehicleDestructionContexts.cosmeticTurret(ForgeRegistries.ENTITY_TYPES.getKey(this.getType()))
            val turretEjected: Boolean = this.hasTurret() && this.getSympatheticDetonated() && cosmeticTurret

            val `$this$forEach$iv`: java.lang.Iterable
            label112:
            for (Object element$iv : $this$forEach$iv) {
               val pool: WreckageLootData.Pool = `element$iv` as WreckageLootData.Pool
               val type: WreckageLootData.Pool.Type = (`element$iv` as WreckageLootData.Pool).getType()
               if ((type != WreckageLootData.Pool.Type.TURRET_ONLY || turretEjected) && !pool.getEntries().isEmpty()) {
                  val source: java.lang.String = pool.getSource()
                  if (!(source == "@Default")) {
                     val var35: DamageSource = this.getLastDamageSource()
                     if (var35 == null) {
                        continue
                     }

                     val var36: ResourceLocation = ResourceLocation.tryParse(source)
                     if (var36 == null) {
                        continue
                     }

                     if (!var35.is(ResourceKey.create(Registries.DAMAGE_TYPE, var36))) {
                        continue
                     }
                  } else {
                     val var37: DamageSource = this.getLastDamageSource()
                     if (var37 != null && var37.is(ModDamageTypes.REPAIR_TOOL)) {
                        continue
                     }
                  }

                  val var32: Int = pool.getRolls()

                  for (int var33 = 0; var33 < var32; var33++) {
                     val `$this$forEach$ivx`: java.lang.Iterable
                     for (Object element$ivx : $this$forEach$ivx) {
                        val entry: WreckageLootData.Entry = `element$ivx` as WreckageLootData.Entry
                        val random: Double = Random.Default.nextDouble()
                        val var38: Double
                        if (type === WreckageLootData.Pool.Type.VEHICLE_ONLY) {
                           if (!this.hasTurret() || !this.getSympatheticDetonated()) {
                              continue label112
                           }

                           var38 = entry.getChance()
                        } else if (type === WreckageLootData.Pool.Type.COMPLETE) {
                           if (this.hasTurret()) {
                              if (this.getSympatheticDetonated()) {
                                 continue label112
                              }

                              var38 = entry.getChance()
                           } else {
                              var38 = entry.getChance()
                           }
                        } else {
                           val var39: Double = entry.getChance()
                           val var41: Double
                           if (this.hasTurret() && this.getSympatheticDetonated() && !cosmeticTurret) {
                              val var10002: Any = VehicleConfig.TURRET_WRECKAGE_LOOT_RATE.get()
                              var41 = 1.0 - (var10002 as java.lang.Number).doubleValue()
                           } else {
                              var41 = 1.0
                           }

                           var38 = var39 * var41
                        }

                        if (!(random > var38)) {
                           val var40: Item = ForgeRegistries.ITEMS.getValue(ResourceLocation(entry.getName())) as Item
                           if (var40 != null) {
                              val entity: ItemEntity = ItemEntity(
                                 this.level(), this.getX(), this.getY() + 1, this.getZ(), ItemStack(var40 as ItemLike, entry.getCount())
                              )
                              entity.setPickUpDelay(10)
                              this.level().addFreshEntity(entity as Entity)
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   open fun computeProperties(data: VehicleData, rawData: DefaultVehicleData): DefaultVehicleData {
      return com.atsuishio.superbwarfare.data.vehicle.VehiclePropertyModifier.DefaultImpls.computeProperties(this, data, rawData)
   }

   override fun enableAABB(): Boolean {
      return OBBEntity.DefaultImpls.enableAABB(this)
   }

   override fun isInObb(pos: BlockPos, vec3: Vec3): Boolean {
      return OBBEntity.DefaultImpls.isInObb(this, pos, vec3)
   }

   @JvmOverloads
   fun acceptFixedWingPilotIntent(
      controller: Player,
      controlEpoch: Long,
      sequence: Long,
      worldX: Double,
      worldY: Double,
      worldZ: Double,
      manualMask: Int,
      centerAim: Boolean,
      screenRollInput: java.lang.Float?,
      firstPerson: Boolean
   ): Boolean {
      return acceptFixedWingPilotIntent$default(
         this, controller, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, screenRollInput, firstPerson, false, 1024, null
      )
   }

   @JvmOverloads
   fun acceptFixedWingPilotIntent(
      controller: Player,
      controlEpoch: Long,
      sequence: Long,
      worldX: Double,
      worldY: Double,
      worldZ: Double,
      manualMask: Int,
      centerAim: Boolean,
      screenRollInput: java.lang.Float?
   ): Boolean {
      return acceptFixedWingPilotIntent$default(
         this, controller, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, screenRollInput, false, false, 1536, null
      )
   }

   @JvmOverloads
   fun acceptFixedWingPilotIntent(
      controller: Player, controlEpoch: Long, sequence: Long, worldX: Double, worldY: Double, worldZ: Double, manualMask: Int, centerAim: Boolean
   ): Boolean {
      return acceptFixedWingPilotIntent$default(
         this, controller, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, null, false, false, 1792, null
      )
   }

   @JvmOverloads
   fun clipPhysicalCollision(start: Vec3, end: Vec3): EntityHitResult? {
      return clipPhysicalCollision$default(this, start, end, 0.0F, 4, null)
   }

   @JvmStatic
   fun `vehicleWeaponRuntime$lambda$0`(`this$0`: VehicleEntity): Boolean {
      return `this$0`.weaponScheduler.shouldEmitNativeSound()
   }

   @JvmStatic
   fun `vehicleWeaponRuntime$lambda$1`(`this$0`: VehicleEntity, it: java.lang.String): Int {
      return `this$0`.weaponScheduler.executingEventRpm(it)
   }

   @JvmStatic
   fun `vehicleEngineRuntime$lambda$3`(`this$0`: VehicleEntity, error: Exception): Unit {
      Mod.LOGGER.error("Failed to parse engine info for vehicle {}", `this$0`, error)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `openMenu$lambda$6`(`this$0`: VehicleEntity, containerId: Int, inv: Inventory, player: Player): AbstractContainerMenu {
      return `this$0`.createMenu(containerId, inv, player)
   }

   @JvmStatic
   fun `openMenu$lambda$7`(`this$0`: VehicleEntity, buf: FriendlyByteBuf) {
      buf.writeInt(`this$0`.getId())
   }

   @JvmStatic
   fun `initSeatData$lambda$9`(`this$0`: VehicleEntity, passenger: Entity): Unit {
      if (passenger.getVehicle() === `this$0`) {
         passenger.stopRiding()
      } else {
         `this$0`.seatingStateOwner.remove(passenger)
      }

      return Unit.INSTANCE
   }

   @JvmStatic
   fun `addPassenger$lambda$11`(obj: Entity): Boolean {
      return Objects.nonNull(obj)
   }

   @JvmStatic
   fun `addPassenger$lambda$12`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `applyInitialPassengerReloadProgress$lambda$13`(data: GunData) {
      val magazine: Int = data.get(GunProp.MAGAZINE).intValue()
      if (!data.useBackpackAmmo() && !data.meleeOnly() && data.ammo.get() < magazine) {
         data.resetStatus()
         data.ammo.set(magazine)
      }
   }

   @JvmStatic
   fun `applyInitialPassengerReloadProgress$lambda$14`(`$progressPercent`: Int, `this$0`: VehicleEntity, data: GunData) {
      val hadStartRequest: Boolean = data.reload.reloadStarter.shouldStart() || data.reload.singleReloadStarter.shouldStart()
      data.reload.setPendingProgressPercent(RangesKt.coerceIn(`$progressPercent`, 0, 99))
      GunEventHandler.INSTANCE.tryStartReload(`this$0`.getAmmoSupplier(), data)
      if (!data.reloading() && !data.reload.reloadStarter.shouldStart() && !data.reload.singleReloadStarter.shouldStart() && !hadStartRequest) {
         data.reload.clearPendingProgress()
      }
   }

   @JvmStatic
   fun `removePassenger$lambda$16`(`$index`: Int, `$pPassenger`: Entity, it: Entry): Boolean {
      return (it.getKey() as HelicopterAtgmCameraRayKey).getSeatIndex() == `$index`
         && (it.getKey() as HelicopterAtgmCameraRayKey).getControllerUuid() == `$pPassenger`.getUUID()
   }

   @JvmStatic
   fun `removePassenger$lambda$17`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `removePassenger$lambda$18`(obj: Entity): Boolean {
      return Objects.nonNull(obj)
   }

   @JvmStatic
   fun `removePassenger$lambda$19`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `changeSeat$lambda$20`(`$entity`: Entity, `$previousIndex`: Int, it: Entry): Boolean {
      return (it.getKey() as HelicopterAtgmCameraRayKey).getControllerUuid() == `$entity`.getUUID()
         && (it.getKey() as HelicopterAtgmCameraRayKey).getSeatIndex() == `$previousIndex`
   }

   @JvmStatic
   fun `changeSeat$lambda$21`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `changeSeat$lambda$22`(it: ServerPlayer): Boolean {
      return true
   }

   @JvmStatic
   fun `changeSeat$lambda$23`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `vehicleShootResult$lambda$32`(): Boolean {
      return true
   }

   @JvmStatic
   fun `vehicleShootResult$lambda$33`(): Boolean {
      return true
   }

   @JvmStatic
   fun `vehicleShootResult$lambda$34`(`this$0`: VehicleEntity, `$living`: LivingEntity): Boolean {
      return `this$0`.permitsVehicleShotAttempt(`$living`)
   }

   @JvmStatic
   fun `hasWeapon$lambda$35`(seat: SeatInfo): Boolean {
      return !seat.weapons().isEmpty()
   }

   @JvmStatic
   fun `hasWeapon$lambda$36`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `hasWeapon$lambda$37`(seat: SeatInfo): Stream {
      return seat.weapons().stream()
   }

   @JvmStatic
   fun `hasWeapon$lambda$38`(`$tmp0`: Function1, p0: Any): Stream {
      return `$tmp0`.invoke(p0) as Stream<? extends Object>
   }

   @JvmStatic
   fun `hasWeapon$lambda$39`(name: java.lang.String): Boolean {
      return name != null && name.length() != 0
   }

   @JvmStatic
   fun `hasWeapon$lambda$40`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `hasWeapon$lambda$41`(`this$0`: VehicleEntity, name: java.lang.String): Boolean {
      return `this$0`.getGunData(name) != null
   }

   @JvmStatic
   fun `hasWeapon$lambda$42`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `withdrawWeaponOnSelectionChange$lambda$44`(`this$0`: VehicleEntity, gunData: GunData) {
      if (gunData.get(GunProp.WITHDRAW_AMMO_WHEN_CHANGE_SLOT)) {
         gunData.withdrawAmmo(`this$0`.getAmmoSupplier())
      }
   }

   @JvmStatic
   fun `sendHitFeedback$collect`(players: LinkedHashSet<ServerPlayer>, entity: Entity, depth: Int) {
      if (entity != null && depth <= 4) {
         if (entity is ServerPlayer) {
            players.add(entity)
         } else if (entity is VehicleEntity) {
            val `$this$forEach$iv`: java.lang.Iterable
            for (Object element$iv : $this$forEach$iv) {
               sendHitFeedback$collect(players, `element$iv` as Entity, depth + 1)
            }
         } else if (entity is Projectile) {
            sendHitFeedback$collect(players, (entity as Projectile).getOwner(), depth + 1)
         }
      }
   }

   @JvmStatic
   fun `vehicleRadar$lambda$62`(
      `$candidates`: IntRef,
      `this$0`: VehicleEntity,
      `$seekRange`: Double,
      `$minTargetHeight`: Double,
      `$maxTargetHeight`: Double,
      `$player`: Player,
      `$losChecks`: IntRef,
      it: Entity
   ): EntitySyncMessage.SyncedEntity {
      var var14: Boolean
      label30: {
         label29: {
            val preLosMatch: Int = `$candidates`.element++
            if (it !is VehicleEntity) {
               val var10000: VehicleConfig = VehicleConfig.INSTANCE
               val var10001: EntityType = it.getType()
               if (!var10000.inScanList(var10001)) {
                  break label29
               }
            }

            if (SeekTool.NOT_IN_SMOKE.test(it)
               && it.distanceToSqr(`this$0`) <= `$seekRange` * `$seekRange`
               && SeekTool.IN_HEIGHT_RANGE.test(it, `$minTargetHeight`, `$maxTargetHeight`)
               && !SeekTool.IS_FRIENDLY.test(`$player`, it)) {
               var14 = true
               break label30
            }
         }

         var14 = false
      }

      if (!var14) {
         return null
      } else {
         val var12: Int = `$losChecks`.element++
         val var15: Vec3 = `this$0`.getEyePosition()
         val var16: Vec3 = it.getEyePosition()
         val var10002: Level = `this$0`.level()
         if (!VectorTool.checkNoClip(var15, var16, var10002)) {
            return null
         } else {
            val var17: Int = it.getId()
            val var10003: ResourceLocation = ForgeRegistries.ENTITY_TYPES.getKey(it.getType())
            val var10004: Vec3 = it.position()
            val var10005: Vec3 = it.getDeltaMovement()
            val var10006: CompoundTag = it.serializeNBT()
            return EntitySyncMessage.SyncedEntity(var17, var10003, var10004, var10005, var10006 as Tag)
         }
      }
   }

   @JvmStatic
   fun `updateBackupAmmoCount$lambda$65`(`$count`: Int, it: GunData) {
      it.backupAmmoCount.set(`$count`)
   }

   @JvmStatic
   fun `clearArrow$lambda$68`(e: Entity): Boolean {
      return e is AbstractArrow
   }

   @JvmStatic
   fun `clearArrow$lambda$69`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `secondaryWeaponContextToken$lambda$79`(`this$0`: VehicleEntity, `$seatIndex`: Int, it: Int): java.lang.CharSequence {
      var var10000: java.lang.String = `this$0`.getGunName(`$seatIndex`, it)
      if (var10000 == null) {
         var10000 = ""
      }

      return var10000
   }

   @JvmStatic
   fun `serverSharedSightEye$lambda$87`(`this$0`: VehicleEntity, `$partialTicks`: Float, name: java.lang.String, local: Vec3): Vec3 {
      val world: Vector4d = `this$0`.transformPosition(`this$0`.getTransformFromString(name, `$partialTicks`), local.x, local.y, local.z)
      return Vec3(world.x, world.y, world.z)
   }

   @JvmStatic
   fun `registerTransforms$lambda$94`(`this$0`: VehicleEntity, partialTicks: java.lang.Float): Matrix4d {
      return `this$0`.getVehicleFlatTransform(partialTicks)
   }

   @JvmStatic
   fun `registerTransforms$lambda$95`(`this$0`: VehicleEntity, partialTicks: java.lang.Float): Matrix4d {
      return `this$0`.getTurretTransform(partialTicks)
   }

   @JvmStatic
   fun `registerTransforms$lambda$96`(`this$0`: VehicleEntity, partialTicks: java.lang.Float): Matrix4d {
      return `this$0`.getBarrelTransform(partialTicks)
   }

   @JvmStatic
   fun `registerTransforms$lambda$97`(`this$0`: VehicleEntity, partialTicks: java.lang.Float): Matrix4d {
      return `this$0`.getGunTransform(partialTicks)
   }

   @JvmStatic
   fun `registerTransforms$lambda$98`(`this$0`: VehicleEntity, partialTicks: java.lang.Float): Matrix4d {
      return `this$0`.getPassengerWeaponStationBarrelTransform(partialTicks)
   }

   @JvmStatic
   fun `registerTransforms$lambda$99`(`this$0`: VehicleEntity, ticks: java.lang.Float): Matrix4d {
      return `this$0`.getVehicleTransform(ticks)
   }

   @JvmStatic
   fun `registerTransforms$lambda$100`(`this$0`: VehicleEntity, pPartialTicks: java.lang.Float): Vec3 {
      return `this$0`.getTurretVector(pPartialTicks)
   }

   @JvmStatic
   fun `registerTransforms$lambda$101`(`this$0`: VehicleEntity, pPartialTicks: java.lang.Float): Vec3 {
      return `this$0`.getBarrelVector(pPartialTicks)
   }

   @JvmStatic
   fun `registerTransforms$lambda$102`(`this$0`: VehicleEntity, partialTicks: java.lang.Float): Vec3 {
      return `this$0`.getPassengerWeaponStationVector(partialTicks)
   }

   @JvmStatic
   fun `registerTransforms$lambda$103`(`this$0`: VehicleEntity, var1: java.lang.Float): Vec3 {
      return `this$0`.getDeltaMovement().normalize()
   }

   @JvmStatic
   fun `registerTransforms$lambda$104`(`this$0`: VehicleEntity, ticks: java.lang.Float): Vec3 {
      return `this$0`.getUpVec(ticks)
   }

   @JvmStatic
   fun `registerTransforms$lambda$105`(`this$0`: VehicleEntity, partialTicks: java.lang.Float): Vec3 {
      return `this$0`.getViewVector(partialTicks)
   }

   @JvmStatic
   fun `registerTransforms$lambda$106`(`this$0`: VehicleEntity, tick: java.lang.Float): Quaterniond {
      return VectorTool.combineRotationsPassengerWeaponStation(tick, `this$0`)
   }

   @JvmStatic
   fun `registerTransforms$lambda$107`(`this$0`: VehicleEntity, tick: java.lang.Float): Quaterniond {
      return VectorTool.combineRotationsPassengerWeaponStationBarrel(tick, `this$0`)
   }

   @JvmStatic
   fun `registerTransforms$lambda$108`(`this$0`: VehicleEntity, tick: java.lang.Float): Quaterniond {
      return VectorTool.combineRotationsTurret(tick, `this$0`)
   }

   @JvmStatic
   fun `registerTransforms$lambda$109`(`this$0`: VehicleEntity, tick: java.lang.Float): Quaterniond {
      return VectorTool.combineRotationsBarrel(tick, `this$0`)
   }

   @JvmStatic
   fun `registerTransforms$lambda$110`(`this$0`: VehicleEntity, tick: java.lang.Float): Quaterniond {
      return VectorTool.combineRotationsYaw(tick, `this$0`)
   }

   @JvmStatic
   fun `registerTransforms$lambda$111`(`this$0`: VehicleEntity, tick: java.lang.Float): Quaterniond {
      return VectorTool.combineRotations(tick, `this$0`)
   }

   @JvmStatic
   fun `getPlayerLookAtEntityOnVehicle$lambda$129`(`$shooter`: Entity, p: Entity): Boolean {
      return !p.isSpectator()
         && p.isAlive()
         && SeekTool.BASIC_FILTER.test(p)
         && !p.getType().is(ModTags.EntityTypes.DECOY)
         && SeekTool.NOT_IN_SMOKE.test(p)
         && p != `$shooter`
         && !(p.getVehicle() == `$shooter`.getVehicle())
         && p !is Projectile
   }

   @JvmStatic
   fun `buildAimPresentationFrame$reject`(`this$0`: VehicleEntity, `$key`: AimPresentationCacheKey, reason: AimPresentationAdmissionReason): VehicleAimPresentationFrame {
      `this$0`.recordAimPresentationAdmission$superbwarfare(`$key`, reason)
      return null
   }

   @JvmStatic
   fun `prepareClientAimPresentationContext$lambda$164`(`this$0`: VehicleEntity, `$seatIndex`: Int, `$weaponIndex`: Int, previousWeaponIndex: Int): Boolean {
      return `this$0`.sharesClientPhysicalAimSemantics$superbwarfare(`$seatIndex`, previousWeaponIndex, `$weaponIndex`)
   }

   @JvmStatic
   fun `getDismountLocationForIndex$lambda$178`(`this$0`: VehicleEntity, `$passenger`: LivingEntity, box: AABB): Boolean {
      return `this$0`.level().noCollision(`$passenger` as Entity, box)
   }

   @JvmStatic
   fun `getDismountLocationForIndex$lambda$180`(`this$0`: VehicleEntity, pos: Vec3): Vec3 {
      val var4: Vec3
      if (pos != null) {
         val var10000: Level = `this$0`.level()
         var4 = VehicleDismountSolver.snapToNearbyFloor$default(var10000 as CollisionGetter, pos, 0.0, 4, null)
      } else {
         var4 = null
      }

      return var4
   }

   @JvmStatic
   fun `resolveStepOutLocation$lambda$181`(`this$0`: VehicleEntity, `$passenger`: LivingEntity, box: AABB): Boolean {
      return `this$0`.level().noCollision(`$passenger` as Entity, box)
   }

   @JvmStatic
   fun `resolveStepOutLocation$lambda$183`(`this$0`: VehicleEntity, pos: Vec3): Vec3 {
      val var4: Vec3
      if (pos != null) {
         val var10000: Level = `this$0`.level()
         var4 = VehicleDismountSolver.snapToNearbyFloor$default(var10000 as CollisionGetter, pos, 0.0, 4, null)
      } else {
         var4 = null
      }

      return var4
   }

   @JvmStatic
   fun `dismount$lambda$184`(`this$0`: VehicleEntity, `$passenger`: LivingEntity, box: AABB): Boolean {
      return `this$0`.level().noCollision(`$passenger` as Entity, box)
   }

   @JvmStatic
   fun `dismount$lambda$186`(`this$0`: VehicleEntity, pos: Vec3): Vec3 {
      val var4: Vec3
      if (pos != null) {
         val var10000: Level = `this$0`.level()
         var4 = VehicleDismountSolver.snapToNearbyFloor$default(var10000 as CollisionGetter, pos, 0.0, 4, null)
      } else {
         var4 = null
      }

      return var4
   }

   @JvmStatic
   fun `move$lambda$202$lambda$201`(`this$0`: VehicleEntity, supported: Vec3): Vec3 {
      return `this$0`.vehicleCollisionEnvironmentService.collide(supported, false)
   }

   @JvmStatic
   fun `move$lambda$202`(`this$0`: VehicleEntity, nativeResolved: Vec3): Vec3 {
      return `this$0`.fixedWingGroundContactService.constrainMovement(nativeResolved, VehicleEntity::move$lambda$202$lambda$201)
   }

   @JvmStatic
   fun `playTrackSound$lambda$206`(it: VehicleEntity) {
   }

   @JvmStatic
   fun `playEngineSound$lambda$207`(it: VehicleEntity) {
   }

   @JvmStatic
   fun `authoredEngineAudio$lambda$208`(it: VehicleEntity): Boolean {
      return false
   }

   @JvmStatic
   fun `authoredTurretAudio$lambda$209`(it: VehicleEntity): Boolean {
      return false
   }

   @JvmStatic
   fun `tickCustomLoopSound$lambda$210`(var0: VehicleEntity, var1: VehicleLoopSoundChannel) {
   }

   @JvmStatic
   fun `playSwimSound$lambda$211`(it: VehicleEntity) {
   }

   @JvmStatic
   fun `playHornSound$lambda$212`(it: VehicleEntity) {
   }

   @JvmStatic
   fun `playStukaSound$lambda$213`(it: VehicleEntity) {
   }

   @JvmStatic
   fun `playHeliCrashSound$lambda$214`(it: VehicleEntity) {
   }

   @JvmStatic
   fun `playVehicleSkipSound$lambda$215`(it: VehicleEntity) {
   }

   @JvmStatic
   fun `playFireSound$lambda$216`(it: VehicleEntity) {
   }

   @JvmStatic
   fun {
      var var10000: EntityDataAccessor = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      HEALTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      OVERRIDE = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      LAST_ATTACKER_UUID = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      LAST_DRIVER_UUID = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, ModSerializers.SHORT_LIST_LIST_SERIALIZER.get() as EntityDataSerializer)
      DOG_TAG_ICON = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      AI_TURRET_TARGET_UUID = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      AI_PASSENGER_WEAPON_TARGET_UUID = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      DELTA_ROT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      MOUSE_SPEED_X = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      MOUSE_SPEED_Y = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, ModSerializers.INT_LIST_SERIALIZER.get() as EntityDataSerializer)
      SELECTED_WEAPON = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, ModSerializers.INT_LIST_SERIALIZER.get() as EntityDataSerializer)
      SECONDARY_WEAPON = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      TURRET_HEALTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      L_WHEEL_HEALTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      R_WHEEL_HEALTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      MAIN_ENGINE_HEALTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      SUB_ENGINE_HEALTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      TURRET_DAMAGED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      L_WHEEL_DAMAGED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      R_WHEEL_DAMAGED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      MAIN_ENGINE_DAMAGED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      SUB_ENGINE_DAMAGED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      HORN_VOLUME = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      SERVER_YAW = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      SERVER_PITCH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      VEHICLE_POSE_SNAPSHOT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      WEAPON_SCHEDULER_SNAPSHOT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      VEHICLE_AIM_SNAPSHOT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      VEHICLE_ACTION_SNAPSHOT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING)
      MODULE_STATE_SNAPSHOT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT)
      CANNON_RECOIL_TIME = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      CANNON_RECOIL_FORCE = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      POWER = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      YAW_WHILE_SHOOT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      DECOY_READY = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      SYNCHED_PROPELLER_ROT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      SYNCHED_GEAR_ROT = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      GEAR_UP = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      FORWARD_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      BACK_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      LEFT_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      RIGHT_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      UP_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      DOWN_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      DECOY_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      FIRE_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      SPRINT_INPUT_DOWN = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      PLANE_BREAK = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT)
      ENERGY = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      LASER_LENGTH = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      LASER_SCALE = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      LASER_SCALE_O = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      CHARGE_PROGRESS = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      IS_WRECK = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      SYMPATHETIC_DETONATED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      TURRET_BURNED = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT)
      TURRET_BURN_TIMER = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      HOVER_MODE = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, ModSerializers.VEHICLE_GUN_DATA_MAP_SERIALIZER.get() as EntityDataSerializer)
      GUN_DATA_MAP = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT)
      AIRCRAFT_COUNTERMEASURE_LEVELS = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT)
      AIRCRAFT_COUNTERMEASURE_TIMERS = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.LONG)
      AIRCRAFT_WRECK_START = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      AIRCRAFT_WRECK_MOTION_X = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      AIRCRAFT_WRECK_MOTION_Y = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      AIRCRAFT_WRECK_MOTION_Z = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT)
      AIRCRAFT_WRECK_WINGS = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.LONG)
      AIRCRAFT_WRECK_IMPACT_TIME = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT)
      SYNCHED_WING_SWEEP = var10000
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN)
      WING_SWEEP_SWEPT = var10000
   }

   public companion object {
      private final val STATION_FRAME_REUSE_REPORTED: KeySetView<String, Boolean>
      private final val HIT_FEEDBACK_LOG: Boolean
      public const val MAX_GROUND_HORIZONTAL_SPEED: Double
      private const val MAX_HELICOPTER_ATGM_CAMERA_RAY_STREAMS: Int
      public const val AIRBORNE_CHUNK_TICKET_DISTANCE: Int
      private const val AIM_PRESENTATION_DIRECTION_DOT_MINIMUM: Double
      private const val AIM_PRESENTATION_TIME_EPSILON: Double
      private const val MAX_AIM_PRESENTATION_REASON_KEYS: Int
      private const val MAX_AIM_PRESENTATION_CONTINUITY_TICKS: Double
      private const val VEHICLE_ITEM_ARMAMENT_TAG: String
      public const val TAG_SEAT_INDEX: String
      public final val HEALTH: EntityDataAccessor<Float>
      public final val OVERRIDE: EntityDataAccessor<String>
      public final val LAST_ATTACKER_UUID: EntityDataAccessor<String>
      public final val LAST_DRIVER_UUID: EntityDataAccessor<String>
      public final val DOG_TAG_ICON: EntityDataAccessor<List<List<Short>>>
      public final val AI_TURRET_TARGET_UUID: EntityDataAccessor<String>
      public final val AI_PASSENGER_WEAPON_TARGET_UUID: EntityDataAccessor<String>
      public final val DELTA_ROT: EntityDataAccessor<Float>
      public final val MOUSE_SPEED_X: EntityDataAccessor<Float>
      public final val MOUSE_SPEED_Y: EntityDataAccessor<Float>
      public final val SELECTED_WEAPON: EntityDataAccessor<List<Int>>
      public final val SECONDARY_WEAPON: EntityDataAccessor<List<Int>>
      public final val TURRET_HEALTH: EntityDataAccessor<Float>
      public final val L_WHEEL_HEALTH: EntityDataAccessor<Float>
      public final val R_WHEEL_HEALTH: EntityDataAccessor<Float>
      public final val MAIN_ENGINE_HEALTH: EntityDataAccessor<Float>
      public final val SUB_ENGINE_HEALTH: EntityDataAccessor<Float>
      public final val TURRET_DAMAGED: EntityDataAccessor<Boolean>
      public final val L_WHEEL_DAMAGED: EntityDataAccessor<Boolean>
      public final val R_WHEEL_DAMAGED: EntityDataAccessor<Boolean>
      public final val MAIN_ENGINE_DAMAGED: EntityDataAccessor<Boolean>
      public final val SUB_ENGINE_DAMAGED: EntityDataAccessor<Boolean>
      public final val HORN_VOLUME: EntityDataAccessor<Float>

      public final var playTrackSound: Consumer<VehicleEntity?>
         private set

      public final var playEngineSound: Consumer<VehicleEntity?>
         private set

      public final var authoredEngineAudio: Predicate<VehicleEntity>
         private set

      public final var authoredTurretAudio: Predicate<VehicleEntity>
         private set

      public final var tickCustomLoopSound: BiConsumer<VehicleEntity?, VehicleLoopSoundChannel>
         private set

      public final var playSwimSound: Consumer<VehicleEntity?>
         private set

      public final var playHornSound: Consumer<VehicleEntity?>
         private set

      public final var playStukaSound: Consumer<VehicleEntity?>
         private set

      public final var playHeliCrashSound: Consumer<VehicleEntity?>
         private set

      public final var playVehicleSkipSound: Consumer<VehicleEntity?>
         private set

      public final var playFireSound: Consumer<VehicleEntity>?
         private set

      public final val SERVER_YAW: EntityDataAccessor<Float>
      public final val SERVER_PITCH: EntityDataAccessor<Float>
      public final val VEHICLE_POSE_SNAPSHOT: EntityDataAccessor<String>
      public final val VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT: EntityDataAccessor<String>
      public final val WEAPON_SCHEDULER_SNAPSHOT: EntityDataAccessor<String>
      public final val VEHICLE_AIM_SNAPSHOT: EntityDataAccessor<String>
      public final val VEHICLE_ACTION_SNAPSHOT: EntityDataAccessor<String>
      public final val MODULE_STATE_SNAPSHOT: EntityDataAccessor<String>
      public final val CANNON_RECOIL_TIME: EntityDataAccessor<Int>
      public final val CANNON_RECOIL_FORCE: EntityDataAccessor<Float>
      public final val POWER: EntityDataAccessor<Float>
      public final val YAW_WHILE_SHOOT: EntityDataAccessor<Float>
      public final val DECOY_READY: EntityDataAccessor<Boolean>
      public final val SYNCHED_PROPELLER_ROT: EntityDataAccessor<Float>
      public final val SYNCHED_GEAR_ROT: EntityDataAccessor<Float>
      public final val GEAR_UP: EntityDataAccessor<Boolean>
      public final val FORWARD_INPUT_DOWN: EntityDataAccessor<Boolean>
      public final val BACK_INPUT_DOWN: EntityDataAccessor<Boolean>
      public final val LEFT_INPUT_DOWN: EntityDataAccessor<Boolean>
      public final val RIGHT_INPUT_DOWN: EntityDataAccessor<Boolean>
      public final val UP_INPUT_DOWN: EntityDataAccessor<Boolean>
      public final val DOWN_INPUT_DOWN: EntityDataAccessor<Boolean>
      public final val DECOY_INPUT_DOWN: EntityDataAccessor<Boolean>
      public final val FIRE_INPUT_DOWN: EntityDataAccessor<Boolean>
      public final val SPRINT_INPUT_DOWN: EntityDataAccessor<Boolean>
      public final val PLANE_BREAK: EntityDataAccessor<Float>
      public final val ENERGY: EntityDataAccessor<Int>
      public final val LASER_LENGTH: EntityDataAccessor<Float>
      public final val LASER_SCALE: EntityDataAccessor<Float>
      public final val LASER_SCALE_O: EntityDataAccessor<Float>
      public final val CHARGE_PROGRESS: EntityDataAccessor<Float>
      public final val IS_WRECK: EntityDataAccessor<Boolean>
      public final val SYMPATHETIC_DETONATED: EntityDataAccessor<Boolean>
      public final val TURRET_BURNED: EntityDataAccessor<Boolean>
      public final val TURRET_BURN_TIMER: EntityDataAccessor<Int>
      public final val HOVER_MODE: EntityDataAccessor<Boolean>
      protected final val GUN_DATA_MAP: EntityDataAccessor<Map<String, GunData>>
      private final val AIRCRAFT_COUNTERMEASURE_LEVELS: EntityDataAccessor<Int>
      private final val AIRCRAFT_COUNTERMEASURE_TIMERS: EntityDataAccessor<Int>
      private final val AIRCRAFT_WRECK_START: EntityDataAccessor<Long>
      private final val AIRCRAFT_WRECK_MOTION_X: EntityDataAccessor<Float>
      private final val AIRCRAFT_WRECK_MOTION_Y: EntityDataAccessor<Float>
      private final val AIRCRAFT_WRECK_MOTION_Z: EntityDataAccessor<Float>
      private final val AIRCRAFT_WRECK_WINGS: EntityDataAccessor<Int>
      private final val AIRCRAFT_WRECK_IMPACT_TIME: EntityDataAccessor<Long>
      public final val SYNCHED_WING_SWEEP: EntityDataAccessor<Float>
      public final val WING_SWEEP_SWEPT: EntityDataAccessor<Boolean>
   }
}
