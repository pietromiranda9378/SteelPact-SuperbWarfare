package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasureWire;
import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures;
import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections;
import com.atsuishio.superbwarfare.api.aircraft.AircraftGunPodGroups;
import com.atsuishio.superbwarfare.api.aircraft.AircraftRearmManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreWeapons;
import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules;
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget;
import com.atsuishio.superbwarfare.api.projectile.ProjectileObbTargets;
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleActionController;
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleActionSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleCriticalPartFailureMode;
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleDamagedRecoveryMode;
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleRepairPolicies;
import com.atsuishio.superbwarfare.api.vehicle.action.VehicleRepairPolicy;
import com.atsuishio.superbwarfare.api.vehicle.aim.HelicopterTurretAim;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimCameraRay;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimController;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimDirectionFrame;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMath;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimOpticalCameraPolicy;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationAxes;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationSample;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfileProvider;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProxy;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProxySlot;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleProfileProvider;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimReticleRole;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimSnapshots;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleFcsZeroState;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleGunStabilizerSpec;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleLaserRangefinder;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehiclePassengerStationFrame;
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleCameraMode;
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleCameraPoliciesKt;
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleSeatEyeRule;
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleSeatPoseResolver;
import com.atsuishio.superbwarfare.api.vehicle.camera.VehicleSeatPoseSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.control.VehicleExternalDriver;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageResult;
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckSurfaceEntity;
import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContext;
import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContexts;
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingControlSurfaceSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategyProvider;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingHandlingProfile;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingLandingGear;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingSweepProfile;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingWingSweep;
import com.atsuishio.superbwarfare.api.vehicle.flight.FlightPositionCorrection;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterPilotInputPolicy;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtGunnerView;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuite;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtSuites;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterWtViewData;
import com.atsuishio.superbwarfare.api.vehicle.flight.PilotIntentFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightAttitude;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightController;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInputContext;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInstrumentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategyProvider;
import com.atsuishio.superbwarfare.api.vehicle.lifecycle.VehicleItemLifecycleProviders;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleDefinition;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState;
import com.atsuishio.superbwarfare.api.vehicle.pose.StampedFlightPresentation;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleAttachmentResolver;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleAttachmentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentationTimeline;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseComposition;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseProvider;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleTransformSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.render.FarFixedWingVisualState;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehiclePresentation;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSimulationPolicy;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.render.VehicleChunkTicketPolicy;
import com.atsuishio.superbwarfare.api.vehicle.weapon.ActiveVehicleWeaponPair;
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleHudAimRay;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidance;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidanceContext;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponPair;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponPairProvider;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponScheduleSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponScheduler;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponShotDiagnostics;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSlot;
import com.atsuishio.superbwarfare.api.weapon.ReloadTransitionPolicy;
import com.atsuishio.superbwarfare.api.weapon.ShotFrameReference;
import com.atsuishio.superbwarfare.api.weapon.ShotRejectionReason;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.api.weapon.VehicleReloadAudio;
import com.atsuishio.superbwarfare.capability.ModCapabilities;
import com.atsuishio.superbwarfare.capability.energy.SyncedEntityEnergyStorage;
import com.atsuishio.superbwarfare.capability.player.PlayerVariable;
import com.atsuishio.superbwarfare.client.VehicleAimPresentationController;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.camera.AircraftChaseCameraOffset;
import com.atsuishio.superbwarfare.client.camera.HelicopterWtCamera;
import com.atsuishio.superbwarfare.client.camera.VehicleCameraRequest;
import com.atsuishio.superbwarfare.client.camera.VehicleCameraResolver;
import com.atsuishio.superbwarfare.client.particle.CannonMuzzleFlareOption;
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption;
import com.atsuishio.superbwarfare.client.weapon.HighRateAmmoHud;
import com.atsuishio.superbwarfare.config.server.MiscConfig;
import com.atsuishio.superbwarfare.config.server.VehicleConfig;
import com.atsuishio.superbwarfare.data.DefaultDataSupplier;
import com.atsuishio.superbwarfare.data.StringOrVec3;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo;
import com.atsuishio.superbwarfare.data.gun.ShootPos;
import com.atsuishio.superbwarfare.data.loot.WreckageLootData;
import com.atsuishio.superbwarfare.data.loot.WreckageLootDataManager;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.VehicleData;
import com.atsuishio.superbwarfare.data.vehicle.VehiclePropertyModifier;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.data.vehicle.subdata.CameraPos;
import com.atsuishio.superbwarfare.data.vehicle.subdata.DestroyInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.DismountInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationBinding;
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationParent;
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationWeaponKind;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleAttachmentInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleContainerType;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleLoopSoundChannel;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleLoopSoundMode;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleWeaponPairData;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.EntityUtilKt;
import com.atsuishio.superbwarfare.entity.OBBEntity;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity;
import com.atsuishio.superbwarfare.entity.vehicle.Tom6Entity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.entity.vehicle.utils.GroundRestPolicy;
import com.atsuishio.superbwarfare.entity.vehicle.utils.TerrainSupportPose;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleMiscUtils;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleMotionUtils;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleWeaponUtils;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.event.ClientMouseHandler;
import com.atsuishio.superbwarfare.event.GunEventHandler;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.atsuishio.superbwarfare.init.ModSerializers;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.inventory.handler.VehicleContainerHandler;
import com.atsuishio.superbwarfare.inventory.menu.HugeVehicleContainerMenu;
import com.atsuishio.superbwarfare.inventory.menu.LargeVehicleContainerMenu;
import com.atsuishio.superbwarfare.inventory.menu.MediumVehicleContainerMenu;
import com.atsuishio.superbwarfare.inventory.menu.MiniVehicleContainerMenu;
import com.atsuishio.superbwarfare.inventory.menu.SmallVehicleContainerMenu;
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem;
import com.atsuishio.superbwarfare.item.curio.DogTagItem;
import com.atsuishio.superbwarfare.network.AimPresentationTraceSample;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import com.atsuishio.superbwarfare.network.VehicleDismountServer;
import com.atsuishio.superbwarfare.network.VehicleHelicopterAtgmCameraRayState;
import com.atsuishio.superbwarfare.network.VehicleHelicopterAtgmCameraRayTransport;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.network.message.receive.ClientVehicleItemMessage;
import com.atsuishio.superbwarfare.network.message.receive.EntitySyncMessage;
import com.atsuishio.superbwarfare.network.message.receive.VehicleBlastImpulseMessage;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.DamageHandler;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.OBB;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.ProjectileCalculator;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.google.gson.JsonElement;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.ParametersAreNonnullByDefault;
import kotlin.Deprecated;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmName;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.InlineMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.MutablePropertyReference1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Position;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.MoveFunction;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.NameTagItem;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import org.joml.Matrix4d;
import org.joml.Quaterniond;
import org.joml.Quaternionfc;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector3f;
import org.joml.Vector4d;

public abstract class VehicleEntity extends Entity implements VehiclePropertyModifier, HasCustomInventoryScreen, OBBEntity, ProjectileCollisionTarget {
   @NotNull
   public static final VehicleEntity.Companion Companion = new VehicleEntity.Companion(null);
   // $VF: synthetic field
   static final KProperty<Object>[] $$delegatedProperties;
   @NotNull
   private final VehiclePersistentStateOwner persistentStateOwner;
   @NotNull
   private final VehicleSynchronizedStateOwner synchronizedStateOwner;
   @NotNull
   private final VehicleWeaponRuntime vehicleWeaponRuntime;
   @NotNull
   private final VehicleKinematicStateOwner kinematicStateOwner;
   @NotNull
   private final VehicleCombatStateOwner combatStateOwner;
   @NotNull
   private final VehicleModuleStateService vehicleModuleStateService;
   @NotNull
   private final VehicleDestructionLifecycleService vehicleDestructionLifecycleService;
   @NotNull
   private final VehicleDamageLifecycleService vehicleDamageLifecycleService;
   @NotNull
   private final VehicleCollisionEnvironmentService vehicleCollisionEnvironmentService;
   @NotNull
   private final AircraftTerrainCollisionService aircraftTerrainCollisionService;
   @NotNull
   private final VehicleCollisionResponseService collisionResponse;
   @NotNull
   private final FixedWingGroundContactService fixedWingGroundContactService;
   @NotNull
   private final VehicleGroundMotionService vehicleGroundMotionService;
   @NotNull
   private final VehicleLifecycleStateOwner lifecycleStateOwner;
   @NotNull
   private final VehicleClientPresentationStateOwner clientPresentationStateOwner;
   @NotNull
   private final VehicleWeaponScheduler weaponScheduler;
   @NotNull
   private final VehicleAimController vehicleAimController;
   @NotNull
   private final VehicleFlightController vehicleFlightController;
   @NotNull
   private final AircraftCountermeasures aircraftCountermeasures;
   @NotNull
   private final VehicleTickPipeline vehicleTickPipeline;
   @NotNull
   private final VehicleActionController vehicleActionController;
   @NotNull
   private final VehicleData vehicleData;
   @NotNull
   private List<OBBInfo> obb;
   @NotNull
   private final VehicleAttachmentResolver vehicleAttachmentResolver;
   @NotNull
   private final VehicleClientPresentationService vehicleClientPresentationService;
   @Nullable
   private EngineInfo engineInfo;
   @NotNull
   private final VehicleEngineRuntime vehicleEngineRuntime;
   private int interpolationSteps;
   private double xO;
   private double yO;
   private double zO;
   private float roll;
   private float prevRoll;
   private int repairCoolDown;
   private boolean crash;
   private float turretYRot;
   private float turretXRot;
   private float turretYRotO;
   private float turretXRotO;
   private float turretYRotLock;
   private float gunYRot;
   private float gunXRot;
   private float gunYRotO;
   private float gunXRotO;
   private int noPassengerTime;
   @Nullable
   private Player damageDebugResultReceiver;
   private int decoyReloadCoolDown;
   private double lastTickSpeed;
   private double lastTickVerticalSpeed;
   private int collisionCoolDown;
   private double targetSpeed;
   private float rudderRot;
   private float rudderRotO;
   private float leftWheelRot;
   private float rightWheelRot;
   private float leftWheelRotO;
   private float rightWheelRotO;
   private float leftTrackO;
   private float rightTrackO;
   private float leftTrack;
   private float rightTrack;
   private float propellerRot;
   private float propellerRotO;
   private double recoilShake;
   private double recoilShakeO;
   private float flap1LRot;
   private float flap1LRotO;
   private float flap1RRot;
   private float flap1RRotO;
   private float flap1L2Rot;
   private float flap1L2RotO;
   private float flap1R2Rot;
   private float flap1R2RotO;
   private float flap2LRot;
   private float flap2LRotO;
   private float flap2RRot;
   private float flap2RRotO;
   private float flap3Rot;
   private float flap3RotO;
   private float gearRotO;
   private float gearRot;
   private float wingSweepO;
   private float wingSweep;
   private boolean engineStart;
   private boolean engineStartOver;
   private int holdTick;
   private int holdPowerTick;
   private float destroyRot;
   private int jumpCoolDown;
   @NotNull
   private Vec3 deltaMovementO;
   @NotNull
   private Vec3 positionO;
   private double absoluteSpeed;
   private double absoluteSpeedO;
   private double absoluteSpeedLerp;
   private float pitchAngle;
   private float pitchVelocity;
   private float prevPitchAngle;
   private float rollAngle;
   private float rollVelocity;
   private float prevRollAngle;
   @Nullable
   private Vec3 prevMotion;
   @Nullable
   private DamageSource lastDamageSource;
   private long lastDamageStamp;
   @NotNull
   private final VehicleInventoryEnergyService inventoryEnergyService;
   private int maxStackSize;
   @NotNull
   private final VehicleSeatingStateOwner<Entity> seatingStateOwner;
   @Nullable
   private Function<Entity, Integer> entityIndexOverride;
   @NotNull
   private final VehicleFlightAttitude.Cache flightAttitudeCache;
   private boolean isInitialized;
   @NotNull
   private final VehicleGunAudioService gunAudioService;
   private float blastSpinYaw;
   private float blastSpinPitch;
   private float blastSpinRoll;
   @JvmField
   public int clientSightSeat;
   @NotNull
   private HashMap<String, Function<Float, Matrix4d>> positionTransform;
   @NotNull
   private HashMap<String, Function<Float, Vec3>> vectorTransform;
   @NotNull
   private HashMap<String, Function<Float, Quaterniond>> rotationTransform;
   private long rotorCoupledHelicopterControlEpoch;
   @NotNull
   private final TerrainSupportPose terrainSupportPose;
   private double lastAircraftGLoad;
   private int sectionCollisionTick;
   @NotNull
   private List<AircraftTerrainBox> goneSectionBoxes;
   @Nullable
   private AircraftCollisionSnapshot collisionMemo;
   private int collisionMemoTick;
   private double collisionMemoX;
   private double collisionMemoY;
   private double collisionMemoZ;
   private float collisionMemoYaw;
   private float collisionMemoPitch;
   private float collisionMemoRoll;
   private float collisionMemoGear;
   private int collisionMemoMask;
   private boolean collisionMemoImpact;
   @Nullable
   private Object collisionMemoDefinition;
   private int boundsBatch;
   private boolean boundsPending;
   @NotNull
   private final VehicleSupportingBlockSearch supportingBlockSearch;
   private int aircraftWreckBounces;
   private long aircraftLastWreckBounce;
   private static final KeySetView<String, Boolean> STATION_FRAME_REUSE_REPORTED = ConcurrentHashMap.newKeySet();
   private static final boolean HIT_FEEDBACK_LOG = Boolean.getBoolean("bvp.diagnostics.scenarios");
   public static final double MAX_GROUND_HORIZONTAL_SPEED = 3.0;
   private static final int MAX_HELICOPTER_ATGM_CAMERA_RAY_STREAMS = 16;
   public static final int AIRBORNE_CHUNK_TICKET_DISTANCE = 2;
   private static final double AIM_PRESENTATION_DIRECTION_DOT_MINIMUM = 0.99999;
   private static final double AIM_PRESENTATION_TIME_EPSILON = 1.0E-6;
   private static final int MAX_AIM_PRESENTATION_REASON_KEYS = 8;
   private static final double MAX_AIM_PRESENTATION_CONTINUITY_TICKS = 20.0;
   @NotNull
   private static final String VEHICLE_ITEM_ARMAMENT_TAG = "AircraftArmament";
   @NotNull
   public static final String TAG_SEAT_INDEX = "SBWSeatIndex";
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> HEALTH;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> OVERRIDE;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> LAST_ATTACKER_UUID;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> LAST_DRIVER_UUID;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<List<List<Short>>> DOG_TAG_ICON;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> AI_TURRET_TARGET_UUID;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> AI_PASSENGER_WEAPON_TARGET_UUID;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> DELTA_ROT;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> MOUSE_SPEED_X;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> MOUSE_SPEED_Y;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<List<Integer>> SELECTED_WEAPON;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<List<Integer>> SECONDARY_WEAPON;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> TURRET_HEALTH;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> L_WHEEL_HEALTH;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> R_WHEEL_HEALTH;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> MAIN_ENGINE_HEALTH;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> SUB_ENGINE_HEALTH;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> TURRET_DAMAGED;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> L_WHEEL_DAMAGED;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> R_WHEEL_DAMAGED;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> MAIN_ENGINE_DAMAGED;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> SUB_ENGINE_DAMAGED;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> HORN_VOLUME;
   @JvmField
   @NotNull
   public static Consumer<VehicleEntity> playTrackSound = VehicleEntity::playTrackSound$lambda$206;
   @JvmField
   @NotNull
   public static Consumer<VehicleEntity> playEngineSound = VehicleEntity::playEngineSound$lambda$207;
   @JvmField
   @NotNull
   public static Predicate<VehicleEntity> authoredEngineAudio = VehicleEntity::authoredEngineAudio$lambda$208;
   @JvmField
   @NotNull
   public static Predicate<VehicleEntity> authoredTurretAudio = VehicleEntity::authoredTurretAudio$lambda$209;
   @JvmField
   @NotNull
   public static BiConsumer<VehicleEntity, VehicleLoopSoundChannel> tickCustomLoopSound = VehicleEntity::tickCustomLoopSound$lambda$210;
   @JvmField
   @NotNull
   public static Consumer<VehicleEntity> playSwimSound = VehicleEntity::playSwimSound$lambda$211;
   @JvmField
   @NotNull
   public static Consumer<VehicleEntity> playHornSound = VehicleEntity::playHornSound$lambda$212;
   @JvmField
   @NotNull
   public static Consumer<VehicleEntity> playStukaSound = VehicleEntity::playStukaSound$lambda$213;
   @JvmField
   @NotNull
   public static Consumer<VehicleEntity> playHeliCrashSound = VehicleEntity::playHeliCrashSound$lambda$214;
   @JvmField
   @NotNull
   public static Consumer<VehicleEntity> playVehicleSkipSound = VehicleEntity::playVehicleSkipSound$lambda$215;
   @JvmField
   @Nullable
   public static Consumer<VehicleEntity> playFireSound = VehicleEntity::playFireSound$lambda$216;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> SERVER_YAW;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> SERVER_PITCH;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> VEHICLE_POSE_SNAPSHOT;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> WEAPON_SCHEDULER_SNAPSHOT;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> VEHICLE_AIM_SNAPSHOT;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> VEHICLE_ACTION_SNAPSHOT;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<String> MODULE_STATE_SNAPSHOT;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Integer> CANNON_RECOIL_TIME;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> CANNON_RECOIL_FORCE;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> POWER;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> YAW_WHILE_SHOOT;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> DECOY_READY;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> SYNCHED_PROPELLER_ROT;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> SYNCHED_GEAR_ROT;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> GEAR_UP;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> FORWARD_INPUT_DOWN;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> BACK_INPUT_DOWN;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> LEFT_INPUT_DOWN;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> RIGHT_INPUT_DOWN;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> UP_INPUT_DOWN;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> DOWN_INPUT_DOWN;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> DECOY_INPUT_DOWN;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> FIRE_INPUT_DOWN;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> SPRINT_INPUT_DOWN;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> PLANE_BREAK;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Integer> ENERGY;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> LASER_LENGTH;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> LASER_SCALE;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> LASER_SCALE_O;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> CHARGE_PROGRESS;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> IS_WRECK;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> SYMPATHETIC_DETONATED;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> TURRET_BURNED;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Integer> TURRET_BURN_TIMER;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> HOVER_MODE;
   @NotNull
   private static final EntityDataAccessor<Map<String, GunData>> GUN_DATA_MAP;
   @NotNull
   private static final EntityDataAccessor<Integer> AIRCRAFT_COUNTERMEASURE_LEVELS;
   @NotNull
   private static final EntityDataAccessor<Integer> AIRCRAFT_COUNTERMEASURE_TIMERS;
   @NotNull
   private static final EntityDataAccessor<Long> AIRCRAFT_WRECK_START;
   @NotNull
   private static final EntityDataAccessor<Float> AIRCRAFT_WRECK_MOTION_X;
   @NotNull
   private static final EntityDataAccessor<Float> AIRCRAFT_WRECK_MOTION_Y;
   @NotNull
   private static final EntityDataAccessor<Float> AIRCRAFT_WRECK_MOTION_Z;
   @NotNull
   private static final EntityDataAccessor<Integer> AIRCRAFT_WRECK_WINGS;
   @NotNull
   private static final EntityDataAccessor<Long> AIRCRAFT_WRECK_IMPACT_TIME;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> SYNCHED_WING_SWEEP;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Boolean> WING_SWEEP_SWEPT;

   public VehicleEntity(@NotNull EntityType<?> pEntityType, @NotNull Level pLevel) {
      super(pEntityType, pLevel);
      Intrinsics.checkNotNullParameter(pEntityType, "pEntityType");
      Intrinsics.checkNotNullParameter(pLevel, "pLevel");
      this.persistentStateOwner = new VehiclePersistentStateOwner();
      this.synchronizedStateOwner = new VehicleSynchronizedStateOwner();
      this.vehicleWeaponRuntime = new VehicleWeaponRuntime(this, () -> VehicleEntity.vehicleWeaponRuntime$lambda$0(this), _a0 -> VehicleEntity.vehicleWeaponRuntime$lambda$1(this, _a0));
      this.kinematicStateOwner = new VehicleKinematicStateOwner();
      this.combatStateOwner = new VehicleCombatStateOwner();
      this.vehicleModuleStateService = new VehicleModuleStateService(new VehicleEntityModuleStateAccess(this));
      this.vehicleDestructionLifecycleService = new VehicleDestructionLifecycleService(this);
      this.vehicleDamageLifecycleService = new VehicleDamageLifecycleService(this);
      this.vehicleCollisionEnvironmentService = new VehicleCollisionEnvironmentService(this);
      this.aircraftTerrainCollisionService = new AircraftTerrainCollisionService(this);
      this.collisionResponse = new VehicleCollisionResponseService(this);
      this.fixedWingGroundContactService = new FixedWingGroundContactService(this);
      this.vehicleGroundMotionService = new VehicleGroundMotionService(this);
      this.lifecycleStateOwner = new VehicleLifecycleStateOwner();
      this.clientPresentationStateOwner = new VehicleClientPresentationStateOwner();
      this.weaponScheduler = new VehicleWeaponScheduler(this);
      this.vehicleAimController = new VehicleAimController(this);
      this.vehicleFlightController = new VehicleFlightController(this);
      this.aircraftCountermeasures = new AircraftCountermeasures(this);
      this.vehicleTickPipeline = new VehicleTickPipeline(this);
      this.vehicleActionController = new VehicleActionController(this, this::publishVehicleActionSnapshots);
      this.vehicleData = new VehicleData(this);
      this.obb = CollectionsKt.emptyList();
      this.vehicleAttachmentResolver = new VehicleAttachmentResolver();
      this.vehicleClientPresentationService = new VehicleClientPresentationService(this, this.clientPresentationStateOwner, this.vehicleAimController);
      this.vehicleEngineRuntime = new VehicleEngineRuntime(_a0 -> VehicleEntity.vehicleEngineRuntime$lambda$3(this, _a0));
      this.repairCoolDown = this.maxRepairCoolDown();
      Vec3 var10001 = this.getDeltaMovement();
      Intrinsics.checkNotNullExpressionValue(var10001, "getDeltaMovement(...)");
      this.deltaMovementO = var10001;
      var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.positionO = var10001;
      this.inventoryEnergyService = new VehicleInventoryEnergyService(this);
      this.maxStackSize = 64;
      this.seatingStateOwner = new VehicleSeatingStateOwner<>(this.generatePassengersList());
      this.flightAttitudeCache = new VehicleFlightAttitude.Cache();
      this.gunAudioService = new VehicleGunAudioService(this);
      this.clientSightSeat = -1;
      this.positionTransform = new HashMap<>();
      this.vectorTransform = new HashMap<>();
      this.rotationTransform = new HashMap<>();
      this.registerTransforms();
      this.initOBB();
      this.inventoryEnergyService.initializeEnergyStorage();
      this.isInitialized = true;
      this.setHealth(this.getMaxHealth());
      this.terrainSupportPose = new TerrainSupportPose(this);
      this.lastAircraftGLoad = 1.0;
      this.sectionCollisionTick = Integer.MIN_VALUE;
      this.goneSectionBoxes = CollectionsKt.emptyList();
      this.collisionMemoTick = Integer.MIN_VALUE;
      this.collisionMemoMask = Integer.MIN_VALUE;
      this.supportingBlockSearch = new VehicleSupportingBlockSearch();
      this.aircraftLastWreckBounce = Long.MIN_VALUE;
   }

   @NotNull
   public final VehicleCollisionResponseService getCollisionResponse$superbwarfare() {
      return this.collisionResponse;
   }

   private final VehicleDestructionContext getActiveDestructionContext() {
      return this.vehicleDestructionLifecycleService.getActiveContext();
   }

   private final void setActiveDestructionContext(VehicleDestructionContext value) {
      this.vehicleDestructionLifecycleService.setActiveContext(value);
   }

   @NotNull
   public final AircraftCountermeasures aircraftCountermeasuresAccess$superbwarfare() {
      return this.aircraftCountermeasures;
   }

   public final void acceptExternalCountermeasures(boolean flareHeld, boolean chaffHeld) {
      if (!this.level().isClientSide) {
         this.aircraftCountermeasures.acceptCrewInput(this.level().getGameTime(), flareHeld, chaffHeld);
      }
   }

   private final LinkedHashMap<HelicopterAtgmCameraRayKey, VehicleHelicopterAtgmCameraRayState> getAcceptedHelicopterAtgmCameraRays() {
      return this.combatStateOwner.getAcceptedHelicopterAtgmCameraRays();
   }

   private final short getVehicleInputBits() {
      return this.synchronizedStateOwner.getVehicleInputBits();
   }

   private final void setVehicleInputBits(short value) {
      this.synchronizedStateOwner.setVehicleInputBits(value);
   }

   @NotNull
   public final Map<String, GunData> getGunDataMap() {
      Map rawMap = (Map)super.entityData.get(GUN_DATA_MAP);
      DefaultVehicleData config = this.computed();
      VehicleWeaponRuntime var10000 = this.vehicleWeaponRuntime;
      Intrinsics.checkNotNull(rawMap);
      return var10000.resolveGunDataMap(rawMap, config);
   }

   public final void setGunDataMap(@NotNull Map<String, GunData> value) {
      Intrinsics.checkNotNullParameter(value, "value");
      if (Intrinsics.areEqual(super.entityData.get(GUN_DATA_MAP), value)) {
         NetworkTelemetry.INSTANCE.recordEntityDataSuppressed("vehicle_gun_data_map_logical_equal");
      } else {
         Map copied = MapsKt.toMap(value);
         super.entityData.set(GUN_DATA_MAP, copied);
         this.vehicleWeaponRuntime.invalidateResolvedGunData();
      }
   }

   @NotNull
   public final Map<String, GunData> publishedGunDataSnapshot$superbwarfare() {
      Object var10000 = super.entityData.get(GUN_DATA_MAP);
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Map<String, GunData>)var10000;
   }

   public final void publishWeaponRuntimeSnapshot$superbwarfare(@NotNull Map<String, GunData> snapshot) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      super.entityData.set(GUN_DATA_MAP, snapshot);
   }

   private final void publishTextSnapshot(EntityDataAccessor<String> accessor, String metricName, String payload) {
      if (!this.level().isClientSide) {
         if (Intrinsics.areEqual(super.entityData.get(accessor), payload)) {
            NetworkTelemetry.INSTANCE.recordEntityDataSuppressed(metricName);
         } else {
            if (NetworkTelemetry.INSTANCE.isEnabled()) {
               NetworkTelemetry var10000 = NetworkTelemetry.INSTANCE;
               byte[] var10002 = payload.getBytes(Charsets.UTF_8);
               Intrinsics.checkNotNullExpressionValue(var10002, "getBytes(...)");
               var10000.recordEntityDataDirty(metricName, var10002.length);
            }

            super.entityData.set(accessor, payload);
         }
      }
   }

   public final void publishModuleStateSnapshot$superbwarfare(@NotNull String payload) {
      Intrinsics.checkNotNullParameter(payload, "payload");
      this.publishTextSnapshot(MODULE_STATE_SNAPSHOT, "vehicle_module_state_snapshot", payload);
   }

   public final void reportDamageDebug$superbwarfare(@NotNull DamageSource source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      if (this.damageDebugResultReceiver != null) {
         this.damageDebugResultReceiver.sendSystemMessage((Component)DamageHandler.INSTANCE.getDamageInfo(this, source, amount));
      }
   }

   public final boolean invokeVanillaHurt$superbwarfare(@NotNull DamageSource source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      return super.hurt(source, amount);
   }

   @Nullable
   public final SeatInfo getSeat(int seatIndex) {
      return (SeatInfo)CollectionsKt.getOrNull(this.computed().seats(), seatIndex);
   }

   @Nullable
   public final SeatInfo getSeat(@Nullable Entity passenger) {
      return this.getSeat(this.getSeatIndex(passenger));
   }

   @Nullable
   public final GunData getGunData(int seatIndex) {
      int selectedIndex = this.getSelectedWeapon(seatIndex);
      return selectedIndex < 0 ? null : this.getGunData(seatIndex, selectedIndex);
   }

   @Nullable
   public final GunData getGunData(int seatIndex, int weaponIndex) {
      if (this.getSeat(seatIndex) == null) {
         return null;
      } else {
         String var10000 = (String)CollectionsKt.getOrNull(this.getWeaponIds(seatIndex), weaponIndex);
         if (var10000 == null) {
            return null;
         } else {
            String name = var10000;
            return this.getGunData(name);
         }
      }
   }

   @Nullable
   public final GunData getGunData(@Nullable Entity passenger, int weaponIndex) {
      return this.getGunData(this.getSeatIndex(passenger), weaponIndex);
   }

   @Nullable
   public final GunData getGunData(@Nullable Entity passenger) {
      return this.getGunData(passenger, this.getSelectedWeapon(this.getSeatIndex(passenger)));
   }

   @Nullable
   public final GunData getGunData(@NotNull String name) {
      Intrinsics.checkNotNullParameter(name, "name");
      GunData var10000 = this.getGunDataMap().get(name);
      if (var10000 == null) {
         var10000 = AircraftStoreWeapons.INSTANCE.data(this, name);
      }

      return var10000;
   }

   public boolean usesGroundVehicleWeaponScheme() {
      return Intrinsics.areEqual(this.computed().getHudType(), "@Land");
   }

   @NotNull
   public final List<String> getWeaponIds(int seatIndex) {
      AircraftStoreWeapons var10000 = AircraftStoreWeapons.INSTANCE;
      SeatInfo var10003 = this.getSeat(seatIndex);
      if (var10003 != null) {
         List var2 = var10003.weapons();
         if (var2 != null) {
            return var10000.ids(this, seatIndex, var2);
         }
      }

      return var10000.ids(this, seatIndex, CollectionsKt.emptyList());
   }

   @Nullable
   public final String getGunName(int seatIndex) {
      if (seatIndex < 0) {
         return null;
      } else if (this.getSeat(seatIndex) == null) {
         return null;
      } else {
         int weaponIndex = this.getSelectedWeapon(seatIndex);
         if (weaponIndex < 0) {
            return null;
         } else {
            List weapons = this.getWeaponIds(seatIndex);
            return weaponIndex >= weapons.size() ? null : this.getGunName(seatIndex, weaponIndex);
         }
      }
   }

   @Nullable
   public final String getGunName(int seatIndex, int weaponIndex) {
      return (String)CollectionsKt.getOrNull(this.getWeaponIds(seatIndex), weaponIndex);
   }

   public final void modifyGunData(int seatIndex, int weaponIndex, @NotNull Consumer<GunData> consumer) {
      Intrinsics.checkNotNullParameter(consumer, "consumer");
      this.modifyGunData(this.getGunName(seatIndex, weaponIndex), consumer);
   }

   public final void modifyGunData(int seatIndex, @NotNull Consumer<GunData> consumer) {
      Intrinsics.checkNotNullParameter(consumer, "consumer");
      this.modifyGunData(this.getGunName(seatIndex), consumer);
   }

   public final void modifyGunData(@Nullable String name, @NotNull Consumer<GunData> consumer) {
      Intrinsics.checkNotNullParameter(consumer, "consumer");
      if (name != null) {
         if (!AircraftGunPodGroups.INSTANCE.isAlias(name)) {
            if (!this.vehicleWeaponRuntime.modifyLive(name, consumer)) {
               Map map = MapsKt.toMutableMap(this.getGunDataMap());
               GunData var10000 = this.getGunData(name);
               if (var10000 != null) {
                  GunData data = var10000;
                  data = data.copy();
                  data.vehicleWeaponIdentity = name;
                  consumer.accept(data);
                  data.save();
                  map.put(name, data);
                  this.setGunDataMap(map);
               }
            }
         } else {
            Iterable $this$forEach$iv = AircraftGunPodGroups.INSTANCE.members(this, name);
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               String it = (String)element$iv;
               int $i$a$_forEach_VehicleEntity$modifyGunData$1 = 0;
               this.modifyGunData(it, consumer);
            }
         }
      }
   }

   @NotNull
   public ReloadTransitionPolicy vehicleReloadTransitionPolicy() {
      return ReloadTransitionPolicy.LEGACY;
   }

   protected int initialPassengerReloadProgressPercent() {
      return 0;
   }

   protected boolean armsGunsOnFirstBoarding() {
      return AircraftRoundConsolidation.isAircraft(this);
   }

   private final boolean getInitialPassengerReloadProgressApplied() {
      return this.persistentStateOwner.getInitialPassengerReloadProgressApplied();
   }

   private final void setInitialPassengerReloadProgressApplied(boolean value) {
      this.persistentStateOwner.setInitialPassengerReloadProgressApplied(value);
   }

   private final DefaultVehicleData getVehicleAimProfileDataOwner() {
      return this.clientPresentationStateOwner.getVehicleAimProfileDataOwner();
   }

   private final void setVehicleAimProfileDataOwner(DefaultVehicleData value) {
      this.clientPresentationStateOwner.setVehicleAimProfileDataOwner(value);
   }

   private final HashMap<Long, VehicleAimProfile> getVehicleAimProfileCache() {
      return this.clientPresentationStateOwner.getVehicleAimProfileCache();
   }

   @NotNull
   public final List<OBBInfo> getObb() {
      return this.obb;
   }

   protected final void setObb(@NotNull List<OBBInfo> value) {
      Intrinsics.checkNotNullParameter(value, "value");
      this.obb = value;
      ProjectileObbTargets.INSTANCE.updated(this);
   }

   private final int getVehiclePoseSequence() {
      return this.clientPresentationStateOwner.getVehiclePoseSequence();
   }

   private final void setVehiclePoseSequence(int value) {
      this.clientPresentationStateOwner.setVehiclePoseSequence(value);
   }

   private final VehiclePoseSnapshot getVehiclePosePrevious() {
      return this.clientPresentationStateOwner.getVehiclePosePrevious();
   }

   private final void setVehiclePosePrevious(VehiclePoseSnapshot value) {
      this.clientPresentationStateOwner.setVehiclePosePrevious(value);
   }

   private final VehiclePoseSnapshot getVehiclePoseCurrent() {
      return this.clientPresentationStateOwner.getVehiclePoseCurrent();
   }

   private final void setVehiclePoseCurrent(VehiclePoseSnapshot value) {
      this.clientPresentationStateOwner.setVehiclePoseCurrent(value);
   }

   private final String getVehiclePosePayload() {
      return this.clientPresentationStateOwner.getVehiclePosePayload();
   }

   private final void setVehiclePosePayload(String value) {
      this.clientPresentationStateOwner.setVehiclePosePayload(value);
   }

   private final int getVehiclePoseClientUpdateTick() {
      return this.clientPresentationStateOwner.getVehiclePoseClientUpdateTick();
   }

   private final void setVehiclePoseClientUpdateTick(int value) {
      this.clientPresentationStateOwner.setVehiclePoseClientUpdateTick(value);
   }

   private final PendingVehiclePoseAbsolute getVehiclePoseAbsolutePending() {
      return this.clientPresentationStateOwner.getVehiclePoseAbsolutePending();
   }

   private final void setVehiclePoseAbsolutePending(PendingVehiclePoseAbsolute value) {
      this.clientPresentationStateOwner.setVehiclePoseAbsolutePending(value);
   }

   private final VehicleChassisPresentationTimeline getVehicleChassisPresentationTimeline() {
      return this.clientPresentationStateOwner.getVehicleChassisPresentationTimeline();
   }

   private final HashMap<AimPresentationCacheKey, VehicleAimPresentationFrame> getAimPresentationCache() {
      return this.clientPresentationStateOwner.getAimPresentationCache();
   }

   private final int getAimPresentationCacheTick() {
      return this.clientPresentationStateOwner.getAimPresentationCacheTick();
   }

   private final void setAimPresentationCacheTick(int value) {
      this.clientPresentationStateOwner.setAimPresentationCacheTick(value);
   }

   private final int getAimPresentationCachePartialBits() {
      return this.clientPresentationStateOwner.getAimPresentationCachePartialBits();
   }

   private final void setAimPresentationCachePartialBits(int value) {
      this.clientPresentationStateOwner.setAimPresentationCachePartialBits(value);
   }

   private final int getAimPresentationCacheEpoch() {
      return this.clientPresentationStateOwner.getAimPresentationCacheEpoch();
   }

   private final void setAimPresentationCacheEpoch(int value) {
      this.clientPresentationStateOwner.setAimPresentationCacheEpoch(value);
   }

   private final HashMap<AimPresentationCacheKey, VehicleAimPresentationFrame> getAimPresentationContinuity() {
      return this.clientPresentationStateOwner.getAimPresentationContinuity();
   }

   private final HashMap<AimPresentationCacheKey, Integer> getAimPresentationResolvedSequences() {
      return this.clientPresentationStateOwner.getAimPresentationResolvedSequences();
   }

   private final HashSet<AimPresentationCacheKey> getAimPresentationTraceCacheHits() {
      return this.clientPresentationStateOwner.getAimPresentationTraceCacheHits();
   }

   private final int getAimPresentationContinuityEpoch() {
      return this.clientPresentationStateOwner.getAimPresentationContinuityEpoch();
   }

   private final void setAimPresentationContinuityEpoch(int value) {
      this.clientPresentationStateOwner.setAimPresentationContinuityEpoch(value);
   }

   private final LinkedHashMap<AimPresentationCacheKey, AimPresentationAdmissionReason> getAimPresentationAdmissionReasons() {
      return this.clientPresentationStateOwner.getAimPresentationAdmissionReasons();
   }

   private final boolean getAimPresentationControllerEpochInitialized() {
      return this.clientPresentationStateOwner.getAimPresentationControllerEpochInitialized();
   }

   private final void setAimPresentationControllerEpochInitialized(boolean value) {
      this.clientPresentationStateOwner.setAimPresentationControllerEpochInitialized(value);
   }

   private final UUID getAimPresentationTurretControllerUuid() {
      return this.clientPresentationStateOwner.getAimPresentationTurretControllerUuid();
   }

   private final void setAimPresentationTurretControllerUuid(UUID value) {
      this.clientPresentationStateOwner.setAimPresentationTurretControllerUuid(value);
   }

   private final UUID getAimPresentationStationControllerUuid() {
      return this.clientPresentationStateOwner.getAimPresentationStationControllerUuid();
   }

   private final void setAimPresentationStationControllerUuid(UUID value) {
      this.clientPresentationStateOwner.setAimPresentationStationControllerUuid(value);
   }

   @NotNull
   public final Vec3 getLastRequestedMovement() {
      return this.kinematicStateOwner.getLastRequestedMovement();
   }

   private final void setLastRequestedMovement(Vec3 value) {
      this.kinematicStateOwner.setLastRequestedMovement(value);
   }

   @NotNull
   public final Vec3 getLastResolvedMovement() {
      return this.kinematicStateOwner.getLastResolvedMovement();
   }

   private final void setLastResolvedMovement(Vec3 value) {
      this.kinematicStateOwner.setLastResolvedMovement(value);
   }

   public final double getLastCollisionStepCandidateDeltaY() {
      return this.kinematicStateOwner.getLastCollisionStepCandidateDeltaY();
   }

   private final void setLastCollisionStepCandidateDeltaY(double value) {
      this.kinematicStateOwner.setLastCollisionStepCandidateDeltaY(value);
   }

   public final double getLastCollisionStepAppliedDeltaY() {
      return this.kinematicStateOwner.getLastCollisionStepAppliedDeltaY();
   }

   private final void setLastCollisionStepAppliedDeltaY(double value) {
      this.kinematicStateOwner.setLastCollisionStepAppliedDeltaY(value);
   }

   @Nullable
   public final EngineInfo getEngineInfo() {
      return this.engineInfo;
   }

   public final void setEngineInfo(@Nullable EngineInfo var1) {
      this.engineInfo = var1;
   }

   protected final int getInterpolationSteps() {
      return this.interpolationSteps;
   }

   protected final void setInterpolationSteps(int var1) {
      this.interpolationSteps = var1;
   }

   protected final double getXO() {
      return this.xO;
   }

   protected final void setXO(double var1) {
      this.xO = var1;
   }

   protected final double getYO() {
      return this.yO;
   }

   protected final void setYO(double var1) {
      this.yO = var1;
   }

   protected final double getZO() {
      return this.zO;
   }

   protected final void setZO(double var1) {
      this.zO = var1;
   }

   public final float getRoll() {
      return this.roll;
   }

   public final void setRoll(float value) {
      this.roll = value;
      this.refreshPhysicalCollisionBounds();
   }

   public final float getPrevRoll() {
      return this.prevRoll;
   }

   public final void setPrevRoll(float var1) {
      this.prevRoll = var1;
   }

   public final int getRepairCoolDown() {
      return this.repairCoolDown;
   }

   public final void setRepairCoolDown(int var1) {
      this.repairCoolDown = var1;
   }

   public final boolean getCrash() {
      return this.crash;
   }

   public final void setCrash(boolean var1) {
      this.crash = var1;
   }

   public float getTurretYRot() {
      return this.turretYRot;
   }

   public void setTurretYRot(float var1) {
      this.turretYRot = var1;
   }

   public float getTurretXRot() {
      return this.turretXRot;
   }

   public void setTurretXRot(float var1) {
      this.turretXRot = var1;
   }

   public float getTurretYRotO() {
      return this.turretYRotO;
   }

   public void setTurretYRotO(float var1) {
      this.turretYRotO = var1;
   }

   public float getTurretXRotO() {
      return this.turretXRotO;
   }

   public void setTurretXRotO(float var1) {
      this.turretXRotO = var1;
   }

   public final float getTurretYRotLock() {
      return this.turretYRotLock;
   }

   public final void setTurretYRotLock(float var1) {
      this.turretYRotLock = var1;
   }

   public final float getGunYRot() {
      return this.gunYRot;
   }

   public final void setGunYRot(float var1) {
      this.gunYRot = var1;
   }

   public final float getGunXRot() {
      return this.gunXRot;
   }

   public final void setGunXRot(float var1) {
      this.gunXRot = var1;
   }

   public final float getGunYRotO() {
      return this.gunYRotO;
   }

   public final void setGunYRotO(float var1) {
      this.gunYRotO = var1;
   }

   public final float getGunXRotO() {
      return this.gunXRotO;
   }

   public final void setGunXRotO(float var1) {
      this.gunXRotO = var1;
   }

   protected final int getNoPassengerTime() {
      return this.noPassengerTime;
   }

   protected final void setNoPassengerTime(int var1) {
      this.noPassengerTime = var1;
   }

   @Nullable
   protected final Player getDamageDebugResultReceiver() {
      return this.damageDebugResultReceiver;
   }

   protected final void setDamageDebugResultReceiver(@Nullable Player var1) {
      this.damageDebugResultReceiver = var1;
   }

   public final int getDecoyReloadCoolDown() {
      return this.decoyReloadCoolDown;
   }

   public final void setDecoyReloadCoolDown(int var1) {
      this.decoyReloadCoolDown = var1;
   }

   public final double getLastTickSpeed() {
      return this.lastTickSpeed;
   }

   public final void setLastTickSpeed(double var1) {
      this.lastTickSpeed = var1;
   }

   protected final double getLastTickVerticalSpeed() {
      return this.lastTickVerticalSpeed;
   }

   protected final void setLastTickVerticalSpeed(double var1) {
      this.lastTickVerticalSpeed = var1;
   }

   public final int getCollisionCoolDown() {
      return this.collisionCoolDown;
   }

   public final void setCollisionCoolDown(int var1) {
      this.collisionCoolDown = var1;
   }

   private final boolean getWasEngineRunning() {
      return this.lifecycleStateOwner.getWasEngineRunning();
   }

   private final void setWasEngineRunning(boolean value) {
      this.lifecycleStateOwner.setWasEngineRunning(value);
   }

   private final boolean getWasHornWorking() {
      return this.lifecycleStateOwner.getWasHornWorking();
   }

   private final void setWasHornWorking(boolean value) {
      this.lifecycleStateOwner.setWasHornWorking(value);
   }

   private final boolean getWasStuka() {
      return this.lifecycleStateOwner.getWasStuka();
   }

   private final void setWasStuka(boolean value) {
      this.lifecycleStateOwner.setWasStuka(value);
   }

   private final boolean getWasHeliCrash() {
      return this.lifecycleStateOwner.getWasHeliCrash();
   }

   private final void setWasHeliCrash(boolean value) {
      this.lifecycleStateOwner.setWasHeliCrash(value);
   }

   private final boolean getWasVehicleSkip() {
      return this.lifecycleStateOwner.getWasVehicleSkip();
   }

   private final void setWasVehicleSkip(boolean value) {
      this.lifecycleStateOwner.setWasVehicleSkip(value);
   }

   private final boolean getWasFiring() {
      return this.lifecycleStateOwner.getWasFiring();
   }

   private final void setWasFiring(boolean value) {
      this.lifecycleStateOwner.setWasFiring(value);
   }

   public double getTargetSpeed() {
      return this.vehicleActionController.allowsMovement() ? this.targetSpeed : 0.0;
   }

   public void setTargetSpeed(double var1) {
      this.targetSpeed = var1;
   }

   public final float getRudderRot() {
      return this.rudderRot;
   }

   public final void setRudderRot(float var1) {
      this.rudderRot = var1;
   }

   public final float getRudderRotO() {
      return this.rudderRotO;
   }

   public final void setRudderRotO(float var1) {
      this.rudderRotO = var1;
   }

   public final float getLeftWheelRot() {
      return this.leftWheelRot;
   }

   public final void setLeftWheelRot(float var1) {
      this.leftWheelRot = var1;
   }

   public final float getRightWheelRot() {
      return this.rightWheelRot;
   }

   public final void setRightWheelRot(float var1) {
      this.rightWheelRot = var1;
   }

   public final float getLeftWheelRotO() {
      return this.leftWheelRotO;
   }

   public final void setLeftWheelRotO(float var1) {
      this.leftWheelRotO = var1;
   }

   public final float getRightWheelRotO() {
      return this.rightWheelRotO;
   }

   public final void setRightWheelRotO(float var1) {
      this.rightWheelRotO = var1;
   }

   public final float getLeftTrackO() {
      return this.leftTrackO;
   }

   public final void setLeftTrackO(float var1) {
      this.leftTrackO = var1;
   }

   public final float getRightTrackO() {
      return this.rightTrackO;
   }

   public final void setRightTrackO(float var1) {
      this.rightTrackO = var1;
   }

   public final float getLeftTrack() {
      return this.leftTrack;
   }

   public final void setLeftTrack(float var1) {
      this.leftTrack = var1;
   }

   public final float getRightTrack() {
      return this.rightTrack;
   }

   public final void setRightTrack(float var1) {
      this.rightTrack = var1;
   }

   public final float getPropellerRot() {
      return this.propellerRot;
   }

   public final void setPropellerRot(float var1) {
      this.propellerRot = var1;
   }

   public final float getPropellerRotO() {
      return this.propellerRotO;
   }

   public final void setPropellerRotO(float var1) {
      this.propellerRotO = var1;
   }

   public final double getRecoilShake() {
      return this.recoilShake;
   }

   public final void setRecoilShake(double var1) {
      this.recoilShake = var1;
   }

   public final double getRecoilShakeO() {
      return this.recoilShakeO;
   }

   public final void setRecoilShakeO(double var1) {
      this.recoilShakeO = var1;
   }

   public final float getFlap1LRot() {
      return this.flap1LRot;
   }

   public final void setFlap1LRot(float var1) {
      this.flap1LRot = var1;
   }

   public final float getFlap1LRotO() {
      return this.flap1LRotO;
   }

   public final void setFlap1LRotO(float var1) {
      this.flap1LRotO = var1;
   }

   public final float getFlap1RRot() {
      return this.flap1RRot;
   }

   public final void setFlap1RRot(float var1) {
      this.flap1RRot = var1;
   }

   public final float getFlap1RRotO() {
      return this.flap1RRotO;
   }

   public final void setFlap1RRotO(float var1) {
      this.flap1RRotO = var1;
   }

   public final float getFlap1L2Rot() {
      return this.flap1L2Rot;
   }

   public final void setFlap1L2Rot(float var1) {
      this.flap1L2Rot = var1;
   }

   public final float getFlap1L2RotO() {
      return this.flap1L2RotO;
   }

   public final void setFlap1L2RotO(float var1) {
      this.flap1L2RotO = var1;
   }

   public final float getFlap1R2Rot() {
      return this.flap1R2Rot;
   }

   public final void setFlap1R2Rot(float var1) {
      this.flap1R2Rot = var1;
   }

   public final float getFlap1R2RotO() {
      return this.flap1R2RotO;
   }

   public final void setFlap1R2RotO(float var1) {
      this.flap1R2RotO = var1;
   }

   public final float getFlap2LRot() {
      return this.flap2LRot;
   }

   public final void setFlap2LRot(float var1) {
      this.flap2LRot = var1;
   }

   public final float getFlap2LRotO() {
      return this.flap2LRotO;
   }

   public final void setFlap2LRotO(float var1) {
      this.flap2LRotO = var1;
   }

   public final float getFlap2RRot() {
      return this.flap2RRot;
   }

   public final void setFlap2RRot(float var1) {
      this.flap2RRot = var1;
   }

   public final float getFlap2RRotO() {
      return this.flap2RRotO;
   }

   public final void setFlap2RRotO(float var1) {
      this.flap2RRotO = var1;
   }

   public final float getFlap3Rot() {
      return this.flap3Rot;
   }

   public final void setFlap3Rot(float var1) {
      this.flap3Rot = var1;
   }

   public final float getFlap3RotO() {
      return this.flap3RotO;
   }

   public final void setFlap3RotO(float var1) {
      this.flap3RotO = var1;
   }

   public final float getGearRot() {
      return this.gearRot;
   }

   public final void setGearRot(float var1) {
      this.gearRot = var1;
   }

   public final float getWingSweepO() {
      return this.wingSweepO;
   }

   public final void setWingSweepO(float var1) {
      this.wingSweepO = var1;
   }

   public final float getWingSweep() {
      return this.wingSweep;
   }

   public final void setWingSweep(float var1) {
      this.wingSweep = var1;
   }

   public final boolean getEngineStart() {
      return this.engineStart;
   }

   public final void setEngineStart(boolean var1) {
      this.engineStart = var1;
   }

   public final boolean getEngineStartOver() {
      return this.engineStartOver;
   }

   public final void setEngineStartOver(boolean var1) {
      this.engineStartOver = var1;
   }

   public final int getHoldTick() {
      return this.holdTick;
   }

   public final void setHoldTick(int var1) {
      this.holdTick = var1;
   }

   public final int getHoldPowerTick() {
      return this.holdPowerTick;
   }

   public final void setHoldPowerTick(int var1) {
      this.holdPowerTick = var1;
   }

   public final float getDestroyRot() {
      return this.destroyRot;
   }

   public final void setDestroyRot(float var1) {
      this.destroyRot = var1;
   }

   public final int getJumpCoolDown() {
      return this.jumpCoolDown;
   }

   public final void setJumpCoolDown(int var1) {
      this.jumpCoolDown = var1;
   }

   @NotNull
   public final Vec3 getDeltaMovementO() {
      return this.deltaMovementO;
   }

   public final void setDeltaMovementO(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      this.deltaMovementO = var1;
   }

   @NotNull
   public final Vec3 getPositionO() {
      return this.positionO;
   }

   public final void setPositionO(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      this.positionO = var1;
   }

   public final double getAbsoluteSpeed() {
      return this.absoluteSpeed;
   }

   public final void setAbsoluteSpeed(double var1) {
      this.absoluteSpeed = var1;
   }

   public final double getAbsoluteSpeedO() {
      return this.absoluteSpeedO;
   }

   public final void setAbsoluteSpeedO(double var1) {
      this.absoluteSpeedO = var1;
   }

   public final double getAbsoluteSpeedLerp() {
      return this.absoluteSpeedLerp;
   }

   public final void setAbsoluteSpeedLerp(double var1) {
      this.absoluteSpeedLerp = var1;
   }

   public final float getPitchAngle() {
      return this.pitchAngle;
   }

   public final void setPitchAngle(float var1) {
      this.pitchAngle = var1;
   }

   public final float getPitchVelocity() {
      return this.pitchVelocity;
   }

   public final void setPitchVelocity(float var1) {
      this.pitchVelocity = var1;
   }

   public final float getPrevPitchAngle() {
      return this.prevPitchAngle;
   }

   public final void setPrevPitchAngle(float var1) {
      this.prevPitchAngle = var1;
   }

   public final float getRollAngle() {
      return this.rollAngle;
   }

   public final void setRollAngle(float var1) {
      this.rollAngle = var1;
   }

   public final float getRollVelocity() {
      return this.rollVelocity;
   }

   public final void setRollVelocity(float var1) {
      this.rollVelocity = var1;
   }

   public final float getPrevRollAngle() {
      return this.prevRollAngle;
   }

   public final void setPrevRollAngle(float var1) {
      this.prevRollAngle = var1;
   }

   @Nullable
   public final Vec3 getPrevMotion() {
      return this.prevMotion;
   }

   public final void setPrevMotion(@Nullable Vec3 var1) {
      this.prevMotion = var1;
   }

   @Nullable
   public final DamageSource getLastDamageSource() {
      if (this.level().getGameTime() - this.lastDamageStamp > 40L) {
         this.lastDamageSource = null;
      }

      return this.lastDamageSource;
   }

   public final void setLastDamageSource(@Nullable DamageSource var1) {
      this.lastDamageSource = var1;
   }

   public final long getLastDamageStamp() {
      return this.lastDamageStamp;
   }

   public final void setLastDamageStamp(long var1) {
      this.lastDamageStamp = var1;
   }

   private final void initOBB() {
      DefaultVehicleData defaults = this.data().getDefault().copy();
      VehicleEntity var10000 = this;
      Collection var2 = defaults.getObb();
      Object var10001;
      if (var2.isEmpty()) {
         Object var6 = null;
         label14: {
            int $i$a$_ifEmpty_VehicleEntity$initOBB$1 = 0;
            AircraftTerrainContact var5 = defaults.getAircraftTerrainContact();
            if (var5 != null) {
               var6 = var5.collisionObbs();
               if (var6 != null) {
                  break label14;
               }
            }

            var6 = defaults.getObb();
         }

         var10001 = var6;
         var10000 = this;
      } else {
         var10001 = var2;
      }

      var10000.setObb(CollectionsKt.toList((Iterable)var10001));
   }

   public void onSyncedDataUpdated(@NotNull List<DataValue<?>> dataValues) {
      Intrinsics.checkNotNullParameter(dataValues, "dataValues");
      super.onSyncedDataUpdated(dataValues);
      boolean overrideChanged = false;
      boolean poseChanged = false;
      boolean flightChanged = false;
      boolean actionChanged = false;
      boolean modulesChanged = false;
      int index = 0;

      for (int $i$f$any = dataValues.size(); index < $i$f$any; index++) {
         int var9 = ((DataValue)dataValues.get(index)).id();
         if (var9 == OVERRIDE.getId()) {
            overrideChanged = true;
         } else if (var9 == VEHICLE_POSE_SNAPSHOT.getId()) {
            poseChanged = true;
         } else if (var9 == VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT.getId()) {
            flightChanged = true;
         } else if (var9 == VEHICLE_ACTION_SNAPSHOT.getId()) {
            actionChanged = true;
         } else if (var9 == MODULE_STATE_SNAPSHOT.getId()) {
            modulesChanged = true;
         }
      }

      if (overrideChanged) {
         this.invalidateVehicleData();
      }

      if (this.level().isClientSide) {
         if (modulesChanged) {
            this.vehicleModuleStateService.invalidateClientSnapshot();
         }

         if (poseChanged) {
            this.consumeSyncedVehiclePose();
         }

         if (flightChanged) {
            this.vehicleFlightController.consumeClient((String)super.entityData.get(VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT));
         }

         if (actionChanged) {
            this.vehicleActionController.consumeClient((String)super.entityData.get(VEHICLE_ACTION_SNAPSHOT));
         }
      }

      if (!overrideChanged && !poseChanged) {
         var $this$any$iv = dataValues;
         int $i$f$anyx = 0;
         boolean var10000;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var10000 = false;
         } else {
            label93: {
               for (Object element$iv : $this$any$iv) {
                  DataValue it = (DataValue)element$iv;
                  int $i$a$_any_VehicleEntity$onSyncedDataUpdated$1 = 0;
                  if (it.id() == SYNCHED_GEAR_ROT.getId()) {
                     var10000 = true;
                     break label93;
                  }
               }

               var10000 = false;
            }
         }

         if (!var10000) {
            return;
         }
      }

      this.refreshPhysicalCollisionBounds();
   }

   public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> dataAccessor) {
      Intrinsics.checkNotNullParameter(dataAccessor, "dataAccessor");
      super.onSyncedDataUpdated(dataAccessor);
      if (Intrinsics.areEqual(dataAccessor, OVERRIDE)) {
         this.invalidateVehicleData();
      }

      if (Intrinsics.areEqual(dataAccessor, OVERRIDE) || Intrinsics.areEqual(dataAccessor, SYNCHED_GEAR_ROT)) {
         this.refreshPhysicalCollisionBounds();
      }
   }

   public final void processInput(short keys) {
      this.setVehicleInputBits(keys);
      this.setLeftInputDown((keys & 1) > 0);
      this.setRightInputDown((keys & 2) > 0);
      this.setForwardInputDown((keys & 4) > 0);
      this.setBackInputDown((keys & 8) > 0);
      this.setUpInputDown((keys & 16) > 0);
      this.setDownInputDown((keys & 32) > 0);
      this.setDecoyInputDown((keys & 64) > 0);
      this.setFireInputDown((keys & 128) > 0);
      this.setSprintInputDown((keys & 256) > 0);
      if (!this.level().isClientSide) {
         FixedWingFlightStrategyProvider var2 = this instanceof FixedWingFlightStrategyProvider ? (FixedWingFlightStrategyProvider)this : null;
         if (var2 != null) {
            FixedWingFlightStrategy var3 = var2.createFixedWingFlightStrategy(this);
            if (var3 != null) {
               var3.observePilotThrottleInput(this, this.currentFixedWingThrottleAxis());
            }
         }
      }
   }

   private final double currentFixedWingThrottleAxis() {
      return this.backInputDown() ? -1.0 : (this.forwardInputDown() ? 1.0 : 0.0);
   }

   @JvmName(name = "forwardInputDown")
   public final boolean forwardInputDown() {
      return EntityUtilKt.<Boolean>getValue(FORWARD_INPUT_DOWN, this, $$delegatedProperties[0]);
   }

   public final void setForwardInputDown(boolean var1) {
      EntityUtilKt.setValue(FORWARD_INPUT_DOWN, this, $$delegatedProperties[0], var1);
   }

   private static Object forwardInputDown$delegate(VehicleEntity var0) {
      return FORWARD_INPUT_DOWN;
   }

   @JvmName(name = "backInputDown")
   public final boolean backInputDown() {
      return EntityUtilKt.<Boolean>getValue(BACK_INPUT_DOWN, this, $$delegatedProperties[1]);
   }

   public final void setBackInputDown(boolean var1) {
      EntityUtilKt.setValue(BACK_INPUT_DOWN, this, $$delegatedProperties[1], var1);
   }

   private static Object backInputDown$delegate(VehicleEntity var0) {
      return BACK_INPUT_DOWN;
   }

   @JvmName(name = "leftInputDown")
   public final boolean leftInputDown() {
      return EntityUtilKt.<Boolean>getValue(LEFT_INPUT_DOWN, this, $$delegatedProperties[2]);
   }

   public final void setLeftInputDown(boolean var1) {
      EntityUtilKt.setValue(LEFT_INPUT_DOWN, this, $$delegatedProperties[2], var1);
   }

   private static Object leftInputDown$delegate(VehicleEntity var0) {
      return LEFT_INPUT_DOWN;
   }

   @JvmName(name = "rightInputDown")
   public final boolean rightInputDown() {
      return EntityUtilKt.<Boolean>getValue(RIGHT_INPUT_DOWN, this, $$delegatedProperties[3]);
   }

   public final void setRightInputDown(boolean var1) {
      EntityUtilKt.setValue(RIGHT_INPUT_DOWN, this, $$delegatedProperties[3], var1);
   }

   private static Object rightInputDown$delegate(VehicleEntity var0) {
      return RIGHT_INPUT_DOWN;
   }

   @JvmName(name = "upInputDown")
   public final boolean upInputDown() {
      return EntityUtilKt.<Boolean>getValue(UP_INPUT_DOWN, this, $$delegatedProperties[4]);
   }

   public final void setUpInputDown(boolean var1) {
      EntityUtilKt.setValue(UP_INPUT_DOWN, this, $$delegatedProperties[4], var1);
   }

   private static Object upInputDown$delegate(VehicleEntity var0) {
      return UP_INPUT_DOWN;
   }

   @JvmName(name = "downInputDown")
   public final boolean downInputDown() {
      return EntityUtilKt.<Boolean>getValue(DOWN_INPUT_DOWN, this, $$delegatedProperties[5]);
   }

   public final void setDownInputDown(boolean var1) {
      EntityUtilKt.setValue(DOWN_INPUT_DOWN, this, $$delegatedProperties[5], var1);
   }

   private static Object downInputDown$delegate(VehicleEntity var0) {
      return DOWN_INPUT_DOWN;
   }

   @JvmName(name = "fireInputDown")
   public final boolean fireInputDown() {
      return EntityUtilKt.<Boolean>getValue(FIRE_INPUT_DOWN, this, $$delegatedProperties[6]);
   }

   public final void setFireInputDown(boolean var1) {
      EntityUtilKt.setValue(FIRE_INPUT_DOWN, this, $$delegatedProperties[6], var1);
   }

   private static Object fireInputDown$delegate(VehicleEntity var0) {
      return FIRE_INPUT_DOWN;
   }

   @JvmName(name = "decoyInputDown")
   public final boolean decoyInputDown() {
      return EntityUtilKt.<Boolean>getValue(DECOY_INPUT_DOWN, this, $$delegatedProperties[7]);
   }

   public final void setDecoyInputDown(boolean var1) {
      EntityUtilKt.setValue(DECOY_INPUT_DOWN, this, $$delegatedProperties[7], var1);
   }

   private static Object decoyInputDown$delegate(VehicleEntity var0) {
      return DECOY_INPUT_DOWN;
   }

   @JvmName(name = "sprintInputDown")
   public final boolean sprintInputDown() {
      return EntityUtilKt.<Boolean>getValue(SPRINT_INPUT_DOWN, this, $$delegatedProperties[8]);
   }

   public final void setSprintInputDown(boolean var1) {
      EntityUtilKt.setValue(SPRINT_INPUT_DOWN, this, $$delegatedProperties[8], var1);
   }

   private static Object sprintInputDown$delegate(VehicleEntity var0) {
      return SPRINT_INPUT_DOWN;
   }

   public final void mouseInput(double x, double y) {
      if (!Double.isInfinite(x) && !Double.isNaN(x) && !Double.isInfinite(y) && !Double.isNaN(y)) {
         float finiteX = (float)x;
         float finiteY = (float)y;
         if (!Float.isInfinite(finiteX) && !Float.isNaN(finiteX) && !Float.isInfinite(finiteY) && !Float.isNaN(finiteY)) {
            this.setMouseMoveSpeedX(finiteX);
            this.setMouseMoveSpeedY(finiteY);
         }
      }
   }

   public final void acceptVehicleMouseInput(@NotNull Player controller, double x, double y) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      if (controller.getVehicle() == this && this.getFirstPassenger() == controller) {
         if (!Double.isInfinite(x) && !Double.isNaN(x) && !Double.isInfinite(y) && !Double.isNaN(y)) {
            if (this.usesPilotIntentSteering()) {
               if (!this.isFixedWingFlightVehicle()) {
                  this.setMouseMoveSpeedX(0.0F);
                  this.setMouseMoveSpeedY(0.0F);
               }
            } else if (HelicopterPilotInputPolicy.weaponCapturesFlightMouse(
               this.usesRotorCoupledHelicopterControls(), this.vehicleAimController.capturesMouseInput(controller)
            )) {
               this.setMouseMoveSpeedX(0.0F);
               this.setMouseMoveSpeedY(0.0F);
            } else {
               this.mouseInput(x, y);
            }
         }
      }
   }

   @JvmOverloads
   public final boolean acceptFixedWingPilotIntent(
      @NotNull Player controller,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      int manualMask,
      boolean centerAim,
      @Nullable Float screenRollInput,
      boolean firstPerson,
      boolean inversionRequested
   ) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      if (!this.level().isClientSide && this.usesPilotIntentSteering()) {
         VehicleFlightStrategy var18 = this.resolveVehicleFlightStrategy();
         PilotIntentFlightStrategy var10000 = var18 instanceof PilotIntentFlightStrategy ? (PilotIntentFlightStrategy)var18 : null;
         if ((var18 instanceof PilotIntentFlightStrategy ? (PilotIntentFlightStrategy)var18 : null) == null) {
            return false;
         } else {
            PilotIntentFlightStrategy strategy = var10000;
            return strategy.acceptIntent(
               this, controller, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, screenRollInput, firstPerson, inversionRequested
            );
         }
      } else {
         return false;
      }
   }

   // $VF: synthetic method
   public static boolean acceptFixedWingPilotIntent$default(
      VehicleEntity var0,
      Player var1,
      long var2,
      long var4,
      double var6,
      double var8,
      double var10,
      int var12,
      boolean var13,
      Float var14,
      boolean var15,
      boolean var16,
      int var17,
      Object var18
   ) {
      if (var18 != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: acceptFixedWingPilotIntent");
      } else {
         if ((var17 & 256) != 0) {
            var14 = null;
         }

         if ((var17 & 512) != 0) {
            var15 = false;
         }

         if ((var17 & 1024) != 0) {
            var16 = false;
         }

         return var0.acceptFixedWingPilotIntent(var1, var2, var4, var6, var8, var10, var12, var13, var14, var15, var16);
      }
   }

   @Nullable
   public final FixedWingPilotIntentSnapshot getFixedWingPilotIntentState(@NotNull Player controller) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      if (!this.level().isClientSide && this.usesPilotIntentSteering()) {
         VehicleFlightStrategy var3 = this.resolveVehicleFlightStrategy();
         PilotIntentFlightStrategy var10000 = var3 instanceof PilotIntentFlightStrategy ? (PilotIntentFlightStrategy)var3 : null;
         if ((var3 instanceof PilotIntentFlightStrategy ? (PilotIntentFlightStrategy)var3 : null) == null) {
            return null;
         } else {
            PilotIntentFlightStrategy strategy = var10000;
            return strategy.intentSnapshot(this, controller);
         }
      } else {
         return null;
      }
   }

   public boolean usesPilotIntentSteering() {
      return this.isFixedWingFlightVehicle();
   }

   @Nullable
   public VehicleAimProxy vehicleAimProxy(@NotNull VehicleAimChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return null;
   }

   private final void clearFixedWingPilotControls() {
      if (this.isFixedWingFlightVehicle()) {
         Intrinsics.checkNotNull(this, "null cannot be cast to non-null type com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategyProvider");
         FixedWingFlightStrategy var1 = ((FixedWingFlightStrategyProvider)this).createFixedWingFlightStrategy(this);
         if (var1 != null) {
            var1.clearPilotControls();
         }
      }
   }

   public final float getMouseMoveSpeedX() {
      return EntityUtilKt.getValue(MOUSE_SPEED_X, this, $$delegatedProperties[9]).floatValue();
   }

   public final void setMouseMoveSpeedX(float var1) {
      EntityUtilKt.setValue(MOUSE_SPEED_X, this, $$delegatedProperties[9], var1);
   }

   private static Object getMouseMoveSpeedX$delegate(VehicleEntity var0) {
      return MOUSE_SPEED_X;
   }

   public final float getMouseMoveSpeedY() {
      return EntityUtilKt.getValue(MOUSE_SPEED_Y, this, $$delegatedProperties[10]).floatValue();
   }

   public final void setMouseMoveSpeedY(float var1) {
      EntityUtilKt.setValue(MOUSE_SPEED_Y, this, $$delegatedProperties[10], var1);
   }

   private static Object getMouseMoveSpeedY$delegate(VehicleEntity var0) {
      return MOUSE_SPEED_Y;
   }

   @NotNull
   public final VehicleContainerHandler getInventory() {
      return this.inventoryEnergyService.getInventory();
   }

   @NotNull
   public final NonNullList<ItemStack> getItems() {
      return this.inventoryEnergyService.items();
   }

   protected final void resizeItems() {
      this.inventoryEnergyService.resizeItems();
   }

   public int getContainerSize() {
      return this.computed().getVehicleContainerType().getSize();
   }

   @NotNull
   public final ItemStack getItem(int slot) {
      return this.inventoryEnergyService.getItem(slot);
   }

   @NotNull
   public final ItemStack removeItem(int slot, int pAmount) {
      return this.inventoryEnergyService.removeItem(slot, pAmount);
   }

   public int getMaxStackSize() {
      return this.maxStackSize;
   }

   public void setMaxStackSize(int var1) {
      this.maxStackSize = var1;
   }

   public final void setItem(int slot, @NotNull ItemStack pStack) {
      Intrinsics.checkNotNullParameter(pStack, "pStack");
      this.inventoryEnergyService.setItem(slot, pStack);
   }

   public void setChanged() {
      this.inventoryEnergyService.publishChanged();
   }

   public final void publishVehicleInventorySnapshot$superbwarfare(@NotNull CompoundTag snapshot) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      if (!this.level().isClientSide) {
         MinecraftUtil.sendPacketToTrackingThis(this, new ClientVehicleItemMessage(this.getId(), (Tag)snapshot));
      }
   }

   public final void clearContent() {
      this.inventoryEnergyService.clear();
   }

   public final boolean hasContainer() {
      return this.getContainerSize() > 0;
   }

   public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      return this.inventoryEnergyService.canPlaceItem(slot, stack);
   }

   public final boolean canTakeItem(int slot) {
      return this.inventoryEnergyService.canTakeItem(slot);
   }

   public void remove(@NotNull RemovalReason reason) {
      Intrinsics.checkNotNullParameter(reason, "reason");
      this.clearFlightPilotControls();
      if (!this.level().isClientSide) {
         VehicleReloadAudio.cancel$default(this, null, "vehicle_removed", 2, null);
      }

      if (!this.level().isClientSide && reason != RemovalReason.DISCARDED && reason != RemovalReason.UNLOADED_WITH_PLAYER) {
         this.inventoryEnergyService.dropContentsOnRemoval();
      }

      this.getAcceptedHelicopterAtgmCameraRays().clear();
      if (this.level().isClientSide) {
         VehicleSeatPoseResolver var10000 = VehicleSeatPoseResolver.INSTANCE;
         UUID var10001 = super.uuid;
         Intrinsics.checkNotNullExpressionValue(super.uuid, "uuid");
         var10000.invalidateVehicle(var10001);
         VehicleCameraResolver var2 = VehicleCameraResolver.INSTANCE;
         var10001 = super.uuid;
         Intrinsics.checkNotNullExpressionValue(super.uuid, "uuid");
         var2.invalidateVehicle(var10001);
      }

      this.vehicleFlightController.close();
      this.setVehiclePoseAbsolutePending(null);
      this.getVehicleChassisPresentationTimeline().clear();
      this.vehicleAimController.clearClientPresentation$superbwarfare();
      this.setAimPresentationControllerEpochInitialized(false);
      this.setAimPresentationTurretControllerUuid(null);
      this.setAimPresentationStationControllerUuid(null);
      this.invalidateChassisPresentationCache();
      super.remove(reason);
   }

   public void openCustomInventoryScreen(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      if (player instanceof ServerPlayer) {
         this.openMenu(player);
      }
   }

   public final boolean hasMenu() {
      return this.computed().getVehicleContainerType().hasMenu();
   }

   public void openMenu(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      if (player instanceof ServerPlayer) {
         NetworkHooks.openScreen(
            (ServerPlayer)player,
            (MenuProvider)(new SimpleMenuProvider((_a0, _a1, _a2) -> VehicleEntity.openMenu$lambda$6(this, _a0, _a1, _a2), (Component)Component.translatable(this.getType().getDescriptionId()))),
            _a0 -> VehicleEntity.openMenu$lambda$7(this, _a0)
         );
      }
   }

   @Nullable
   public AbstractContainerMenu createMenu(int pContainerId, @NotNull Inventory pPlayerInventory, @NotNull Player pPlayer) {
      Intrinsics.checkNotNullParameter(pPlayerInventory, "pPlayerInventory");
      Intrinsics.checkNotNullParameter(pPlayer, "pPlayer");
      if (!pPlayer.isSpectator() && this.hasMenu()) {
         DefaultVehicleData computed = this.computed();
         VehicleContainerType type = computed.getVehicleContainerType();
         if (!type.hasMenu()) {
            return null;
         } else {
            return switch (type) {
               case MINI -> (AbstractContainerMenu)(new MiniVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId()));
               case SMALL -> (AbstractContainerMenu)(new SmallVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId()));
               case MEDIUM -> (AbstractContainerMenu)(new MediumVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId()));
               case LARGE -> (AbstractContainerMenu)(new LargeVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId()));
               case HUGE -> (AbstractContainerMenu)(new HugeVehicleContainerMenu(pContainerId, pPlayerInventory, this.getId()));
               default -> null;
            };
         }
      } else {
         return null;
      }
   }

   private final List<Entity> getPassengerSlots() {
      return this.seatingStateOwner.getSlots();
   }

   private final List<Entity> generatePassengersList() {
      int var1 = this.getMaxPassengers();
      ArrayList var2 = new ArrayList(var1);

      for (int var3 = 0; var3 < var1; var3++) {
         int $i$a$_MutableList_VehicleEntity$generatePassengersList$1 = 0;
         var2.add(null);
      }

      return var2;
   }

   protected final void initSeatData(int targetSize) {
      this.seatingStateOwner.ensureSize(targetSize, _a0 -> VehicleEntity.initSeatData$lambda$9(this, _a0));
      super.passengers = ImmutableList.copyOf(CollectionsKt.filterNotNull(this.getPassengerSlots()));
   }

   protected final void checkSeatsSize() {
      int targetSize = this.computed().seats().size();
      if (targetSize != this.getPassengerSlots().size()) {
         this.initSeatData(targetSize);
      }
   }

   @NotNull
   public final List<Entity> getOrderedPassengers() {
      this.checkSeatsSize();
      return this.getPassengerSlots();
   }

   @Nullable
   public final Function<Entity, Integer> getEntityIndexOverride() {
      return this.entityIndexOverride;
   }

   public final void setEntityIndexOverride(@Nullable Function<Entity, Integer> var1) {
      this.entityIndexOverride = var1;
   }

   protected void addPassenger(@NotNull Entity pPassenger) {
      Intrinsics.checkNotNullParameter(pPassenger, "pPassenger");
      if (pPassenger.getVehicle() != this) {
         int $i$a$_check_VehicleEntity$addPassenger$1 = 0;
         String var4 = "Use x.startRiding(y), not y.addPassenger(x)";
         throw new IllegalStateException(var4.toString());
      } else {
         this.checkSeatsSize();
         int index = this.seatingStateOwner.insert(pPassenger, this.entityIndexOverride);
         if (index < 0) {
            pPassenger.stopRiding();
         } else {
            pPassenger.getPersistentData().putInt("SBWSeatIndex", index);
            if (index == 0) {
               this.clearFlightPilotControls();
            }

            super.passengers = ImmutableList.copyOf(this.getPassengerSlots().stream().filter(_a0 -> VehicleEntity.addPassenger$lambda$11((Entity)_a0)).toList());
            this.vehicleAimController.onControlContextChanged(pPassenger);
            this.gameEvent(GameEvent.ENTITY_MOUNT, pPassenger);
            this.applyInitialPassengerReloadProgress(pPassenger);
            this.setChanged();
         }
      }
   }

   private final void applyInitialPassengerReloadProgress(Entity passenger) {
      if (!this.level().isClientSide && !this.getInitialPassengerReloadProgressApplied()) {
         if (passenger instanceof Player && !(passenger instanceof FakePlayer)) {
            if (this.armsGunsOnFirstBoarding()) {
               this.setInitialPassengerReloadProgressApplied(true);

               for (String weaponName : CollectionsKt.toList(this.getGunDataMap().keySet())) {
                  this.modifyGunData(weaponName, VehicleEntity::applyInitialPassengerReloadProgress$lambda$13);
               }

               this.setChanged();
            } else {
               int progressPercent = this.initialPassengerReloadProgressPercent();
               if (progressPercent > 0) {
                  this.setInitialPassengerReloadProgressApplied(true);

                  for (String weaponName : CollectionsKt.toList(this.getGunDataMap().keySet())) {
                     this.modifyGunData(weaponName, _a0 -> VehicleEntity.applyInitialPassengerReloadProgress$lambda$14(progressPercent, this, _a0));
                  }

                  this.setChanged();
               }
            }
         }
      }
   }

   protected void removePassenger(@NotNull Entity pPassenger) {
      Intrinsics.checkNotNullParameter(pPassenger, "pPassenger");
      if (pPassenger.getVehicle() == this) {
         int $i$a$_check_VehicleEntity$removePassenger$1 = 0;
         String var4 = "Use x.stopRiding(y), not y.removePassenger(x)";
         throw new IllegalStateException(var4.toString());
      } else {
         this.checkSeatsSize();
         int index = this.getSeatIndex(pPassenger);
         if (index == 0) {
            this.clearFlightPilotControls();
         }

         if (!this.level().isClientSide) {
            UUID var10001 = pPassenger.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
            VehicleReloadAudio.detachListener(this, var10001, "passenger_dismounted");
         }

         this.getAcceptedHelicopterAtgmCameraRays().entrySet().removeIf(_a0 -> VehicleEntity.removePassenger$lambda$16(index, pPassenger, (Entry)_a0));
         if (this.level().isClientSide) {
            VehicleSeatPoseResolver var10000 = VehicleSeatPoseResolver.INSTANCE;
            UUID var6 = pPassenger.getUUID();
            Intrinsics.checkNotNullExpressionValue(var6, "getUUID(...)");
            var10000.invalidatePassenger(var6);
         }

         if (this.level().isClientSide) {
            VehicleCameraResolver var5 = VehicleCameraResolver.INSTANCE;
            UUID var7 = pPassenger.getUUID();
            Intrinsics.checkNotNullExpressionValue(var7, "getUUID(...)");
            var5.invalidateController(var7);
         }

         this.seatingStateOwner.remove(pPassenger);
         super.passengers = ImmutableList.copyOf(this.getPassengerSlots().stream().filter(_a0 -> VehicleEntity.removePassenger$lambda$18((Entity)_a0)).toList());
         this.vehicleAimController.onPassengerRemoved(pPassenger);
         pPassenger.boardingCooldown = 60;
         this.gameEvent(GameEvent.ENTITY_DISMOUNT, pPassenger);
      }
   }

   @NotNull
   public final VehicleData data() {
      return this.vehicleData;
   }

   @NotNull
   public final DefaultVehicleData computed() {
      DefaultVehicleData var10000;
      if (!this.isInitialized) {
         var10000 = VehicleData.getDefault(this.getType());
         Intrinsics.checkNotNullExpressionValue(var10000, "getDefault(...)");
      } else {
         var10000 = this.vehicleData.compute();
         Intrinsics.checkNotNullExpressionValue(var10000, "compute(...)");
      }

      return var10000;
   }

   private final void invalidateVehicleData() {
      this.vehicleData.update();
      this.setVehicleAimProfileDataOwner(null);
      this.getVehicleAimProfileCache().clear();
      this.vehicleWeaponRuntime.invalidateConfiguration();
   }

   public float getStepHeight() {
      return this.computed().getUpStep();
   }

   @Nullable
   public Entity getFirstPassenger() {
      this.checkSeatsSize();
      return this.seatingStateOwner.first();
   }

   @Nullable
   public final Entity getNthEntity(int index) {
      this.checkSeatsSize();
      return this.seatingStateOwner.at(index);
   }

   public final boolean changeSeat(@NotNull Entity entity, int index) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (index >= 0 && index < this.getMaxPassengers()) {
         this.checkSeatsSize();
         if (this.seatingStateOwner.at(index) != null) {
            return false;
         } else {
            int previousIndex = this.seatingStateOwner.indexOf(entity);
            if (previousIndex < 0) {
               return false;
            } else {
               this.getAcceptedHelicopterAtgmCameraRays().entrySet().removeIf(_a0 -> VehicleEntity.changeSeat$lambda$20(entity, previousIndex, (Entry)_a0));
               if (!this.seatingStateOwner.move(entity, index)) {
                  return false;
               } else {
                  if (!this.level().isClientSide) {
                     VehicleDismountServer.invalidateDismountGesture(entity);
                  }

                  if (previousIndex == 0 || index == 0) {
                     this.clearFlightPilotControls();
                  }

                  entity.getPersistentData().putInt("SBWSeatIndex", index);
                  this.vehicleAimController.onControlContextChanged(entity);
                  Level level = this.level();
                  if (level instanceof ServerLevel) {
                     List var10000 = ((ServerLevel)level).getPlayers(_a0 -> VehicleEntity.changeSeat$lambda$22((ServerPlayer)_a0));
                     Intrinsics.checkNotNullExpressionValue(var10000, "getPlayers(...)");
                     Iterable $this$forEach$iv = var10000;
                     int $i$f$forEach = 0;

                     for (Object element$iv : $this$forEach$iv) {
                        ServerPlayer p = (ServerPlayer)element$iv;
                        int $i$a$_forEach_VehicleEntity$changeSeat$3 = 0;
                        Intrinsics.checkNotNull(p);
                        p.connection.send((Packet)(new ClientboundSetPassengersPacket(this)));
                     }
                  }

                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   public final int getSeatIndex(@Nullable Entity entity) {
      this.checkSeatsSize();
      return this.seatingStateOwner.indexOf(entity);
   }

   public final int getTagSeatIndex(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return entity.getPersistentData().getInt("SBWSeatIndex");
   }

   @NotNull
   public final Vec3 getThirdPersonCameraPosition() {
      Vec3 pos = AircraftChaseCameraOffset.INSTANCE.thirdPerson(this.getVehicleType(), this.computed().getThirdPersonCameraPos());
      return new Vec3(pos.z + ClientMouseHandler.custom3pDistanceLerp, pos.y, pos.x);
   }

   private final VehicleFlightAttitude.Angles interpolatedFlightAttitude(float tickDelta) {
      return this.flightAttitudeCache.sample(super.yRotO, super.xRotO, this.prevRoll, this.getYRot(), this.getXRot(), this.roll, tickDelta);
   }

   public boolean usesStampedFlightPresentation() {
      return false;
   }

   @Nullable
   public final Double stampedFlightPresentationTime(float partialTicks) {
      if (this.usesStampedFlightPresentation()
         && !Float.isInfinite(partialTicks)
         && !Float.isNaN(partialTicks)
         && (!this.level().isClientSide || this.getVehicleChassisPresentationTimeline().getDepth() != 0)) {
         VehicleChassisPresentation sample = this.resolveChassisPresentation(partialTicks);
         Double var3 = sample.getPresentationServerTick();
         double it = var3.doubleValue();
         int $i$a$_takeIf_VehicleEntity$stampedFlightPresentationTime$1 = 0;
         return !Double.isInfinite(it) && !Double.isNaN(it) && sample.getMode() != VehicleChassisPresentation.Mode.LEGACY ? var3 : null;
      } else {
         return null;
      }
   }

   private final boolean hasStampedFlightBody() {
      return this.usesStampedFlightPresentation() && this.level().isClientSide && this.getVehicleChassisPresentationTimeline().getDepth() > 0;
   }

   public final float getRoll(float tickDelta) {
      return this.hasStampedFlightBody()
         ? this.getVehiclePoseSnapshot(tickDelta).getBaseRollDegrees()
         : (this.isFixedWingFlightVehicle() ? this.interpolatedFlightAttitude(tickDelta).getRoll() : Mth.rotLerp(tickDelta, this.prevRoll, this.roll));
   }

   public final float getYaw(float tickDelta) {
      return this.hasStampedFlightBody()
         ? this.getVehiclePoseSnapshot(tickDelta).getChassisYawDegrees()
         : (this.isFixedWingFlightVehicle() ? this.interpolatedFlightAttitude(tickDelta).getYaw() : Mth.lerp(tickDelta, super.yRotO, this.getYRot()));
   }

   public float getPitch(float tickDelta) {
      return this.hasStampedFlightBody()
         ? this.getVehiclePoseSnapshot(tickDelta).getBasePitchDegrees()
         : (this.isFixedWingFlightVehicle() ? this.interpolatedFlightAttitude(tickDelta).getPitch() : Mth.lerp(tickDelta, super.xRotO, this.getXRot()));
   }

   public final void setZRot(float rot) {
      this.setRoll(rot);
   }

   public final void turretTurnSound(float diffX, float diffY, float pitch) {
      if (!(this instanceof MortarEntity)) {
         if (!this.level().isClientSide || !authoredTurretAudio.test(this)) {
            if (this.level().isClientSide && (Math.abs(diffY) > 0.5 || Math.abs(diffX) > 0.5)) {
               this.level()
                  .playLocalSound(
                     this.getX(),
                     this.getY() + this.getBbHeight() * 0.5,
                     this.getZ(),
                     (SoundEvent)ModSounds.TURRET_TURN.get(),
                     this.getSoundSource(),
                     (float)java.lang.Math.min(0.15 * java.lang.Math.max(Mth.abs(diffX), Mth.abs(diffY)), 0.75),
                     super.random.nextFloat() * 0.05F + pitch,
                     false
                  );
            }
         }
      }
   }

   public final boolean shouldSendHitParticles() {
      return this.computed().getSendHitParticles();
   }

   public final boolean isLightlyArmored() {
      return this.computed().getLightlyArmored();
   }

   public boolean hasArmorHitboxes() {
      return false;
   }

   public final boolean isRemoteWeaponStation() {
      return this.computed().getRemoteWeaponStation();
   }

   public boolean shouldSendHitSounds() {
      return true;
   }

   /** @deprecated */
   @NotNull
   protected final SyncedEntityEnergyStorage getEnergyStorage() {
      return this.inventoryEnergyService.syncedEnergyStorage();
   }

   /** @deprecated */
   protected final void setEnergyStorage(@NotNull SyncedEntityEnergyStorage value) {
      Intrinsics.checkNotNullParameter(value, "value");
      this.inventoryEnergyService.replaceEnergyStorage(value);
   }

   /** @deprecated */
   // $VF: synthetic method
   @Deprecated(message = "Use getEnergyStorage(); direct storage ownership is internal")
   protected static void getEnergyStorage$annotations() {
   }

   /** @deprecated */
   @NotNull
   protected final LazyOptional<IEnergyStorage> getEnergyOptional() {
      return this.inventoryEnergyService.energyCapability();
   }

   /** @deprecated */
   protected final void setEnergyOptional(@NotNull LazyOptional<IEnergyStorage> value) {
      Intrinsics.checkNotNullParameter(value, "value");
      this.inventoryEnergyService.replaceEnergyCapability(value);
   }

   /** @deprecated */
   // $VF: synthetic method
   @Deprecated(message = "Use getCapability(ForgeCapabilities.ENERGY)")
   protected static void getEnergyOptional$annotations() {
   }

   public final boolean isInitialized() {
      return this.isInitialized;
   }

   protected final void setInitialized(boolean var1) {
      this.isInitialized = var1;
   }

   protected void defineSynchedData() {
      SynchedEntityData $this$defineSynchedData_u24lambda_u2430 = super.entityData;
      int $i$a$_with_VehicleEntity$defineSynchedData$1 = 0;
      $this$defineSynchedData_u24lambda_u2430.define(OVERRIDE, "");
      $this$defineSynchedData_u24lambda_u2430.define(HEALTH, this.getMaxHealth());
      $this$defineSynchedData_u24lambda_u2430.define(LAST_ATTACKER_UUID, "undefined");
      $this$defineSynchedData_u24lambda_u2430.define(LAST_DRIVER_UUID, "undefined");
      int var3 = 16;
      EntityDataAccessor var4 = DOG_TAG_ICON;
      ArrayList var6 = new ArrayList(var3);

      for (int var7 = 0; var7 < var3; var7++) {
         int $i$a$_List_VehicleEntity$defineSynchedData$1$1 = 0;
         byte var12 = 16;
         ArrayList var13 = new ArrayList(var12);

         for (int var14 = 0; var14 < var12; var14++) {
            int $i$a$_List_VehicleEntity$defineSynchedData$1$1$1 = 0;
            var13.add(Short.valueOf((short)-1));
         }

         var6.add(var13);
      }

      List var10 = var6;
      $this$defineSynchedData_u24lambda_u2430.define(var4, var10);
      $this$defineSynchedData_u24lambda_u2430.define(GUN_DATA_MAP, MapsKt.emptyMap());
      $this$defineSynchedData_u24lambda_u2430.define(AI_TURRET_TARGET_UUID, "undefined");
      $this$defineSynchedData_u24lambda_u2430.define(AI_PASSENGER_WEAPON_TARGET_UUID, "undefined");
      $this$defineSynchedData_u24lambda_u2430.define(DELTA_ROT, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(MOUSE_SPEED_X, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(MOUSE_SPEED_Y, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(TURRET_HEALTH, this.getTurretMaxHealth());
      $this$defineSynchedData_u24lambda_u2430.define(L_WHEEL_HEALTH, this.getWheelMaxHealth());
      $this$defineSynchedData_u24lambda_u2430.define(R_WHEEL_HEALTH, this.getWheelMaxHealth());
      $this$defineSynchedData_u24lambda_u2430.define(MAIN_ENGINE_HEALTH, this.getEngineMaxHealth());
      $this$defineSynchedData_u24lambda_u2430.define(SUB_ENGINE_HEALTH, this.getEngineMaxHealth());
      $this$defineSynchedData_u24lambda_u2430.define(TURRET_DAMAGED, false);
      $this$defineSynchedData_u24lambda_u2430.define(L_WHEEL_DAMAGED, false);
      $this$defineSynchedData_u24lambda_u2430.define(R_WHEEL_DAMAGED, false);
      $this$defineSynchedData_u24lambda_u2430.define(MAIN_ENGINE_DAMAGED, false);
      $this$defineSynchedData_u24lambda_u2430.define(SUB_ENGINE_DAMAGED, false);
      $this$defineSynchedData_u24lambda_u2430.define(CANNON_RECOIL_TIME, 0);
      $this$defineSynchedData_u24lambda_u2430.define(CANNON_RECOIL_FORCE, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(POWER, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(YAW_WHILE_SHOOT, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(SERVER_YAW, this.getYRot());
      $this$defineSynchedData_u24lambda_u2430.define(SERVER_PITCH, this.getXRot());
      $this$defineSynchedData_u24lambda_u2430.define(VEHICLE_POSE_SNAPSHOT, "");
      $this$defineSynchedData_u24lambda_u2430.define(VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT, "");
      $this$defineSynchedData_u24lambda_u2430.define(WEAPON_SCHEDULER_SNAPSHOT, "");
      $this$defineSynchedData_u24lambda_u2430.define(VEHICLE_AIM_SNAPSHOT, "");
      $this$defineSynchedData_u24lambda_u2430.define(VEHICLE_ACTION_SNAPSHOT, "");
      $this$defineSynchedData_u24lambda_u2430.define(MODULE_STATE_SNAPSHOT, "");
      $this$defineSynchedData_u24lambda_u2430.define(DECOY_READY, false);
      $this$defineSynchedData_u24lambda_u2430.define(AIRCRAFT_COUNTERMEASURE_LEVELS, 0);
      $this$defineSynchedData_u24lambda_u2430.define(AIRCRAFT_COUNTERMEASURE_TIMERS, 0);
      $this$defineSynchedData_u24lambda_u2430.define(SYNCHED_GEAR_ROT, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(GEAR_UP, false);
      $this$defineSynchedData_u24lambda_u2430.define(FORWARD_INPUT_DOWN, false);
      $this$defineSynchedData_u24lambda_u2430.define(BACK_INPUT_DOWN, false);
      $this$defineSynchedData_u24lambda_u2430.define(LEFT_INPUT_DOWN, false);
      $this$defineSynchedData_u24lambda_u2430.define(RIGHT_INPUT_DOWN, false);
      $this$defineSynchedData_u24lambda_u2430.define(UP_INPUT_DOWN, false);
      $this$defineSynchedData_u24lambda_u2430.define(DOWN_INPUT_DOWN, false);
      $this$defineSynchedData_u24lambda_u2430.define(FIRE_INPUT_DOWN, false);
      $this$defineSynchedData_u24lambda_u2430.define(DECOY_INPUT_DOWN, false);
      $this$defineSynchedData_u24lambda_u2430.define(SPRINT_INPUT_DOWN, false);
      $this$defineSynchedData_u24lambda_u2430.define(PLANE_BREAK, 0.0F);
      EntityDataAccessor var10001 = SELECTED_WEAPON;
      var3 = this.getMaxPassengers();
      var4 = var10001;
      var6 = new ArrayList(var3);

      for (int var25 = 0; var25 < var3; var25++) {
         int $i$a$_List_VehicleEntity$defineSynchedData$1$2 = 0;
         var6.add(0);
      }

      var10 = var6;
      $this$defineSynchedData_u24lambda_u2430.define(var4, var10);
      var10001 = SECONDARY_WEAPON;
      var3 = this.getMaxPassengers();
      var4 = var10001;
      var6 = new ArrayList(var3);

      for (int var26 = 0; var26 < var3; var26++) {
         int $i$a$_List_VehicleEntity$defineSynchedData$1$3 = 0;
         var6.add(-1);
      }

      var10 = var6;
      $this$defineSynchedData_u24lambda_u2430.define(var4, var10);
      $this$defineSynchedData_u24lambda_u2430.define(ENERGY, 0);
      $this$defineSynchedData_u24lambda_u2430.define(SYNCHED_PROPELLER_ROT, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(HORN_VOLUME, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(LASER_LENGTH, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(LASER_SCALE, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(LASER_SCALE_O, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(CHARGE_PROGRESS, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(IS_WRECK, false);
      $this$defineSynchedData_u24lambda_u2430.define(AIRCRAFT_WRECK_START, -1L);
      $this$defineSynchedData_u24lambda_u2430.define(AIRCRAFT_WRECK_MOTION_X, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(AIRCRAFT_WRECK_MOTION_Y, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(AIRCRAFT_WRECK_MOTION_Z, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(AIRCRAFT_WRECK_WINGS, -1);
      $this$defineSynchedData_u24lambda_u2430.define(AIRCRAFT_WRECK_IMPACT_TIME, -1L);
      $this$defineSynchedData_u24lambda_u2430.define(SYMPATHETIC_DETONATED, false);
      $this$defineSynchedData_u24lambda_u2430.define(TURRET_BURNED, false);
      $this$defineSynchedData_u24lambda_u2430.define(HOVER_MODE, false);
      $this$defineSynchedData_u24lambda_u2430.define(TURRET_BURN_TIMER, 0);
      $this$defineSynchedData_u24lambda_u2430.define(SYNCHED_WING_SWEEP, 0.0F);
      $this$defineSynchedData_u24lambda_u2430.define(WING_SWEEP_SWEPT, false);
   }

   public final boolean isOperationalPowerLimited() {
      return false;
   }

   public final boolean hasOperationalPower(int amount) {
      return true;
   }

   public final void consumeOperationalPower(int amount) {
      if (amount > 0 && this.level() instanceof ServerLevel) {
         this.consumeOperationalPowerOnServer(amount);
      }
   }

   protected void consumeOperationalPowerOnServer(int amount) {
   }

   public final void consumeEnergy(int amount) {
      this.inventoryEnergyService.consumeEnergy(amount);
   }

   protected final boolean canConsume(int amount) {
      return this.inventoryEnergyService.canConsume(amount);
   }

   public final int getEnergy() {
      return this.inventoryEnergyService.energy();
   }

   public final void setEnergy(int pEnergy) {
      this.inventoryEnergyService.setEnergy(pEnergy);
   }

   @Nullable
   public final IEnergyStorage getEnergyStorage() {
      return this.inventoryEnergyService.getEnergyStorage();
   }

   public final int getMaxEnergy() {
      return this.inventoryEnergyService.maxEnergy();
   }

   public final boolean hasEnergyStorage() {
      return this.inventoryEnergyService.hasEnergyStorage();
   }

   public boolean canShoot(@Nullable LivingEntity living) {
      GunData gunData = this.getGunData(this.getSeatIndex((Entity)living));
      return gunData != null && gunData.canShoot(this.getAmmoSupplier());
   }

   public final int vehicleWeaponRpm(@Nullable LivingEntity living) {
      GunData data = this.getGunData(this.getSeatIndex((Entity)living));
      return data != null && data.get(GunProp.RPM).intValue() > 0 ? data.get(GunProp.RPM).intValue() : 60;
   }

   public final int vehicleWeaponRpm(int seatIndex) {
      GunData data = this.getGunData(seatIndex);
      return data != null && data.get(GunProp.RPM).intValue() > 0 ? data.get(GunProp.RPM).intValue() : 60;
   }

   public final int vehicleWeaponRpm(@NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      GunData var10000 = this.getGunData(weaponName);
      if (var10000 == null) {
         throw VehicleEntityKt.unknownVehicleWeapon(ForgeRegistries.ENTITY_TYPES.getKey(this.getType()) + " (entity " + this.getId() + ")", weaponName);
      } else {
         GunData data = var10000;
         return data.get(GunProp.RPM).intValue();
      }
   }

   public final boolean hasScheduledWeapon(@Nullable LivingEntity controller) {
      return controller != null && this.weaponScheduler.hasSchedule(controller);
   }

   public final boolean updateScheduledWeaponTrigger(@Nullable LivingEntity controller, boolean held, @Nullable UUID targetEntityUuid, @Nullable Vec3 targetPos) {
      if (controller == null) {
         VehicleWeaponShotDiagnostics.recordBoundary(this, null, "<selected>", VehicleWeaponShotDiagnostics.Boundary.INPUT, "NO_CONTROLLER");
         return false;
      } else {
         return this.weaponScheduler.updateTrigger(controller, held, targetEntityUuid, targetPos);
      }
   }

   public final boolean updateSecondaryWeaponTrigger(@Nullable LivingEntity controller, boolean held) {
      if (controller == null) {
         VehicleWeaponShotDiagnostics.recordBoundary(this, null, "<secondary>", VehicleWeaponShotDiagnostics.Boundary.INPUT, "NO_CONTROLLER");
         return false;
      } else if (controller.getVehicle() == this && !this.level().isClientSide) {
         int seatIndex = this.getSeatIndex((Entity)controller);
         if (!this.isSecondaryWeaponContextValid(controller, seatIndex, this.secondaryWeaponContextToken(seatIndex))) {
            this.weaponScheduler.updateSecondaryTrigger(controller, false);
            return false;
         } else {
            return this.weaponScheduler.updateSecondaryTrigger(controller, held);
         }
      } else {
         VehicleWeaponShotDiagnostics.recordBoundary(this, controller, "<secondary>", VehicleWeaponShotDiagnostics.Boundary.INPUT, "NOT_MOUNTED_OR_CLIENT");
         return false;
      }
   }

   @Nullable
   public final VehicleWeaponScheduleSnapshot getWeaponScheduleSnapshot(int seatIndex, int weaponIndex) {
      if (!this.level().isClientSide) {
         return this.weaponScheduler.snapshot(seatIndex, weaponIndex);
      } else {
         VehicleWeaponScheduler var10000 = this.weaponScheduler;
         Object var10001 = super.entityData.get(WEAPON_SCHEDULER_SNAPSHOT);
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         return var10000.clientSnapshot((String)var10001, seatIndex, weaponIndex);
      }
   }

   public final boolean isWeaponTriggerHeldForAim(int seatIndex, int weaponIndex) {
      boolean var3;
      if (this.level().isClientSide) {
         VehicleWeaponScheduleSnapshot var10000 = this.getWeaponScheduleSnapshot(seatIndex, weaponIndex);
         var3 = var10000 != null ? var10000.getTriggerHeld() : false;
      } else {
         var3 = this.weaponScheduler.holdsCurrentWeapon(seatIndex, weaponIndex);
      }

      return var3;
   }

   public final double effectiveVehicleWeaponSpread(@NotNull String weaponName, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      Intrinsics.checkNotNullParameter(data, "data");
      double baseSpread = data.get(GunProp.SPREAD).doubleValue();
      String group = data.get(GunProp.SIMULTANEOUS_FIRE_GROUP);
      double multiplier = data.get(GunProp.SIMULTANEOUS_FIRE_SPREAD_MULTIPLIER).doubleValue();
      if (!StringsKt.isBlank(group) && !(multiplier <= 1.0)) {
         Map $this$any$iv = this.getGunDataMap();
         int $i$f$any = 0;
         boolean var10000;
         if ($this$any$iv.isEmpty()) {
            var10000 = false;
         } else {
            Iterator var11 = $this$any$iv.entrySet().iterator();

            while (true) {
               if (!var11.hasNext()) {
                  var10000 = false;
                  break;
               }

               Entry element$iv = (Entry)var11.next();
               int $i$a$_any_VehicleEntity$effectiveVehicleWeaponSpread$otherFiring$1 = 0;
               String otherName = (String)element$iv.getKey();
               GunData otherData = (GunData)element$iv.getValue();
               if (!Intrinsics.areEqual(otherName, weaponName)
                  && Intrinsics.areEqual(otherData.get(GunProp.SIMULTANEOUS_FIRE_GROUP), group)
                  && this.weaponScheduler.isWeaponTriggerActive(otherName)
                  && (otherData.canShoot(this.getAmmoSupplier()) || this.weaponScheduler.firedWeaponThisTick(otherName))) {
                  var10000 = true;
                  break;
               }
            }
         }

         boolean otherFiring = var10000;
         return otherFiring ? baseSpread * multiplier : baseSpread;
      } else {
         return baseSpread;
      }
   }

   public final void publishWeaponScheduleSnapshots(@NotNull String payload) {
      Intrinsics.checkNotNullParameter(payload, "payload");
      this.publishTextSnapshot(WEAPON_SCHEDULER_SNAPSHOT, "vehicle_weapon_scheduler_snapshot", payload);
   }

   public final int getWeaponHeat(@Nullable LivingEntity living) {
      GunData var10000 = this.getGunData(this.getSeatIndex((Entity)living));
      if (var10000 == null) {
         return 0;
      } else {
         GunData gunData = var10000;
         return (int)Math.round(gunData.heat.get());
      }
   }

   public final int getWeaponHeat(int seatIndex) {
      GunData var10000 = this.getGunData(seatIndex);
      if (var10000 == null) {
         return 0;
      } else {
         GunData gunData = var10000;
         return (int)Math.round(gunData.heat.get());
      }
   }

   public final int getWeaponHeat(@NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      GunData var10000 = this.getGunData(weaponName);
      if (var10000 == null) {
         return 0;
      } else {
         GunData gunData = var10000;
         return (int)Math.round(gunData.heat.get());
      }
   }

   public final int getWeaponHeat(int seatIndex, int weaponIndex) {
      GunData var10000 = this.getGunData(seatIndex, weaponIndex);
      if (var10000 == null) {
         return 0;
      } else {
         GunData gunData = var10000;
         return (int)Math.round(gunData.heat.get());
      }
   }

   public final int getShootAnimationTimer(@NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      GunData var10000 = this.getGunData(weaponName);
      if (var10000 == null) {
         return 0;
      } else {
         GunData gunData = var10000;
         return gunData.shootAnimationTimer.get();
      }
   }

   public final int getShootAnimationTimer(int seatIndex, int weaponIndex) {
      GunData var10000 = this.getGunData(seatIndex, weaponIndex);
      if (var10000 == null) {
         return 0;
      } else {
         GunData gunData = var10000;
         return gunData.shootAnimationTimer.get();
      }
   }

   public void vehicleShoot(@Nullable LivingEntity living, @NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      if (!this.isVehicleActionFireAllowed()) {
         this.reportVehicleShotResult(living, weaponName, ShotResult.Companion.rejected(ShotRejectionReason.ACTION_BLOCKED, weaponName));
      } else {
         this.vehicleShootResult(living, weaponName);
      }
   }

   public final boolean isVehicleActionFireAllowed() {
      return this.vehicleActionController.allowsFire() && this.areVehicleWeaponModulesOperational();
   }

   protected boolean areVehicleWeaponModulesOperational() {
      return true;
   }

   private final ShotResult reportVehicleShotResult(LivingEntity living, String weaponName, ShotResult result) {
      if (!result.isAccepted()) {
         switch (result.getReason()) {
            case NO_WEAPON:
               String var5 = weaponName;
               if (weaponName == null) {
                  var5 = result.getWeaponName();
               }

               VehicleWeaponShotDiagnostics.recordBoundary(this, living, var5, VehicleWeaponShotDiagnostics.Boundary.SELECTION, "NO_GUN_DATA_OR_SLOT");
               break;
            case NOT_SERVER_AUTHORITY:
               String var4 = weaponName;
               if (weaponName == null) {
                  var4 = result.getWeaponName();
               }

               VehicleWeaponShotDiagnostics.recordBoundary(this, living, var4, VehicleWeaponShotDiagnostics.Boundary.INPUT, "NOT_SERVER");
               break;
            case ACTION_BLOCKED:
               String var10002 = weaponName;
               if (weaponName == null) {
                  var10002 = result.getWeaponName();
               }

               VehicleWeaponShotDiagnostics.recordBoundary(this, living, var10002, VehicleWeaponShotDiagnostics.Boundary.INPUT, "ACTION_BLOCKED");
         }
      }

      String var6 = weaponName;
      if (weaponName == null) {
         var6 = result.getWeaponName();
      }

      VehicleWeaponShotDiagnostics.record(this, living, var6, result);
      return result;
   }

   @NotNull
   public ShotResult vehicleShootResult(@Nullable LivingEntity living, @NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      return this.reportVehicleShotResult(
         living, weaponName, this.vehicleWeaponRuntime.fire(living, weaponName, null, null, VehicleEntity::vehicleShootResult$lambda$32)
      );
   }

   @NotNull
   public ShotResult vehicleShootResult(@Nullable LivingEntity living, @NotNull String weaponName, @Nullable UUID targetEntityUuid, @Nullable Vec3 targetPos) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      return this.reportVehicleShotResult(
         living, weaponName, this.vehicleWeaponRuntime.fire(living, weaponName, targetEntityUuid, targetPos, VehicleEntity::vehicleShootResult$lambda$33)
      );
   }

   public void vehicleShoot(@Nullable LivingEntity living, @Nullable UUID uuid, @Nullable Vec3 targetPos) {
      if (!this.isVehicleActionFireAllowed()) {
         this.reportVehicleShotResult(
            living, null, ShotResult.Companion.rejected(ShotRejectionReason.ACTION_BLOCKED)
         );
      } else {
         this.vehicleShootResult(living, uuid, targetPos);
      }
   }

   @NotNull
   public ShotResult vehicleShootResult(@Nullable LivingEntity living, @Nullable UUID uuid, @Nullable Vec3 targetPos) {
      ShotResult result = this.vehicleWeaponRuntime.fire(living, null, uuid, targetPos, () -> VehicleEntity.vehicleShootResult$lambda$34(this, living));
      return this.reportVehicleShotResult(living, result.getWeaponName(), result);
   }

   protected final boolean permitsVehicleShotAttempt(@Nullable LivingEntity living) {
      return living == null || this.weaponScheduler.permitsDirectAttempt(living);
   }

   public void afterShoot(@Nullable GunData gunData, @NotNull Vec3 shootVec) {
      Intrinsics.checkNotNullParameter(shootVec, "shootVec");
      if (gunData != null) {
         int recoilTime = gunData.get(GunProp.RECOIL_TIME).intValue();
         if (recoilTime > 0) {
            if (recoilTime > this.getCannonRecoilTime()) {
               this.setCannonRecoilTime(recoilTime);
            }

            Vec3 var10000 = this.getViewVector(1.0F);
            Intrinsics.checkNotNullExpressionValue(var10000, "getViewVector(...)");
            float angle = (float)Mth.wrapDegrees(-VehicleVecUtils.getYRotFromVector(var10000) + VehicleVecUtils.getYRotFromVector(shootVec));
            Vec3 vo = new Vec3(0.0, 0.0, 1.0);
            double f = 0.3 * this.getCannonRecoilForce() * (this.getCannonRecoilTime() / recoilTime);
            Vec3 v1 = vo.yRot(this.getYawWhileShoot() * (float) (java.lang.Math.PI / 180.0)).scale(f);
            Vec3 v2 = vo.yRot(angle * (float) (java.lang.Math.PI / 180.0)).scale(gunData.get(GunProp.RECOIL_FORCE).floatValue());
            Vec3 v3 = v1.add(v2);
            double var10001 = -VehicleVecUtils.getYRotFromVector(vo);
            Intrinsics.checkNotNull(v3);
            this.setYawWhileShoot((float)Mth.wrapDegrees(var10001 + VehicleVecUtils.getYRotFromVector(v3)));
            this.setCannonRecoilForce((float)v3.length());
            gunData.shakePlayers(this);
         }
      }
   }

   public final void playShootSound3p(@Nullable LivingEntity living, @NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      this.gunAudioService.play(living, weaponName);
   }

   public final void playShootSound3p(@Nullable LivingEntity living, int seatIndex) {
      this.gunAudioService.play(living, seatIndex);
   }

   public final void playShootSound3p(@Nullable LivingEntity living, @Nullable GunData gunData, @Nullable Vec3 pos) {
      this.gunAudioService.play(living, gunData, pos);
   }

   public final int getWeaponIndex(int seatIndex) {
      return this.getSelectedWeapon(seatIndex);
   }

   public final boolean hasWeapon() {
      return this.computed()
         .seats()
         .stream()
         .filter(_a0 -> VehicleEntity.hasWeapon$lambda$35((SeatInfo)_a0))
         .flatMap(_a0 -> VehicleEntity.hasWeapon$lambda$37((SeatInfo)_a0))
         .filter(_a0 -> VehicleEntity.hasWeapon$lambda$39((String)_a0))
         .anyMatch(_a0 -> VehicleEntity.hasWeapon$lambda$41(this, (String)_a0));
   }

   public final boolean hasWeapon(int seatIndex) {
      return seatIndex >= 0 && seatIndex < this.getMaxPassengers() ? this.getGunData(seatIndex) != null : false;
   }

   public final void setWeaponIndex(int seatIndex, int selectedWeaponIndex) {
      this.setWeaponSlotIndex(seatIndex, VehicleWeaponSlot.PRIMARY, selectedWeaponIndex);
   }

   public final boolean setWeaponSlotIndex(int seatIndex, @NotNull VehicleWeaponSlot slot, int targetWeaponIndex) {
      Intrinsics.checkNotNullParameter(slot, "slot");
      return this.vehicleWeaponRuntime.setWeaponSlotIndex(seatIndex, slot, targetWeaponIndex);
   }

   public final boolean cycleWeaponSlot(int seatIndex, @NotNull VehicleWeaponSlot slot, int delta) {
      Intrinsics.checkNotNullParameter(slot, "slot");
      return this.vehicleWeaponRuntime.cycleWeaponSlot(seatIndex, slot, delta);
   }

   // $VF: synthetic method
   public static boolean cycleWeaponSlot$default(VehicleEntity var0, int var1, VehicleWeaponSlot var2, int var3, int var4, Object var5) {
      if (var5 != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: cycleWeaponSlot");
      } else {
         if ((var4 & 4) != 0) {
            var3 = 1;
         }

         return var0.cycleWeaponSlot(var1, var2, var3);
      }
   }

   public final void changeWeapon(int seatIndex, int value, boolean isScroll) {
      if (seatIndex >= 0 && seatIndex < this.getMaxPassengers()) {
         List candidates = this.vehicleWeaponRuntime.validWeaponIndices(seatIndex);
         if (!candidates.isEmpty()) {
            if (!isScroll) {
               int currentIndex = this.vehicleWeaponRuntime.resolvedPrimaryIndex(seatIndex, candidates);
               Integer var11 = VehicleWeaponRuntimeKt.weaponForSelectionKey(candidates, value);
               if (var11 != null) {
                  int typeIndex = var11;
                  if (typeIndex != currentIndex) {
                     GunData var12 = this.getGunData(seatIndex, typeIndex);
                     if (var12 != null) {
                        GunData weapon = var12;
                        if (this.setWeaponSlotIndex(seatIndex, VehicleWeaponSlot.PRIMARY, typeIndex)) {
                           SoundEvent sound = weapon.get(GunProp.SOUND_INFO).getChange();
                           if (sound != null) {
                              this.level().playSound(null, this, sound, this.getSoundSource(), 1.0F, 1.0F);
                           }
                        }
                     }
                  }
               }
            } else if (this.cycleWeaponSlot(seatIndex, VehicleWeaponSlot.PRIMARY, value)) {
               GunData var10000 = this.getGunData(seatIndex, this.getSelectedWeapon(seatIndex));
               if (var10000 != null) {
                  GunData weapon = var10000;
                  SoundEvent sound = weapon.get(GunProp.SOUND_INFO).getChange();
                  if (sound != null) {
                     this.level().playSound(null, this, sound, this.getSoundSource(), 1.0F, 1.0F);
                  }
               }
            }
         }
      }
   }

   @Nullable
   public final Integer selectionKeyWeaponIndex(int seatIndex, int key) {
      return seatIndex >= 0 && seatIndex < this.getMaxPassengers()
         ? VehicleWeaponRuntimeKt.weaponForSelectionKey(this.vehicleWeaponRuntime.validWeaponIndices(seatIndex), key)
         : null;
   }

   public final void withdrawWeaponOnSelectionChange$superbwarfare(int seatIndex, int weaponIndex) {
      if (weaponIndex >= 0) {
         String var10000 = this.getGunName(seatIndex, weaponIndex);
         if (var10000 != null) {
            String name = var10000;
            if (!this.selectedOnAnotherSeat(seatIndex, name)) {
               var10000 = this.getGunName(seatIndex, weaponIndex);
               if (var10000 != null) {
                  String weaponIdentity = var10000;
                  int $i$a$_let_VehicleEntity$withdrawWeaponOnSelectionChange$1 = 0;
                  VehicleReloadAudio.cancel(this, weaponIdentity, "weapon_slot_changed");
               }

               this.modifyGunData(seatIndex, weaponIndex, _a0 -> VehicleEntity.withdrawWeaponOnSelectionChange$lambda$44(this, _a0));
            }
         }
      }
   }

   private final boolean selectedOnAnotherSeat(int seatIndex, String weaponName) {
      int seat = 0;

      for (int var4 = this.getMaxPassengers(); seat < var4; seat++) {
         if (seat != seatIndex && this.getNthEntity(seat) != null) {
            if (Intrinsics.areEqual(this.getGunName(seat), weaponName)) {
               return true;
            }

            Integer var10000 = this.getSecondaryWeaponIndex(seat);
            if (var10000 != null) {
               int secondary = var10000;
               if (Intrinsics.areEqual(this.getGunName(seat, secondary), weaponName)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public final void notifyWeaponContextChanged$superbwarfare(int seatIndex, int previousWeaponIndex, int selectedWeaponIndex) {
      Entity var10000 = this.getNthEntity(seatIndex);
      if (var10000 != null) {
         Entity it = var10000;
         int $i$a$_let_VehicleEntity$notifyWeaponContextChanged$1 = 0;
         this.vehicleAimController.onWeaponContextChanged(it, seatIndex, previousWeaponIndex, selectedWeaponIndex);
      }
   }

   protected void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      this.invalidateVehicleData();
      this.setOverride(compound.getString("Override"));
      CompoundTag state = compound.getCompound("WeaponState");
      Map newMap = new LinkedHashMap();

      for (String key : state.getAllKeys()) {
         CompoundTag tag = state.getCompound(key).copy();
         tag.putString("id", "superbwarfare:vehicle_gun");
         tag.putInt("Count", 1);
         GunData.Companion var10000 = GunData.Companion;
         ItemStack var10001 = ItemStack.of(tag);
         Intrinsics.checkNotNullExpressionValue(var10001, "of(...)");
         GunData secondaryWeaponTag = GunData.Companion.from$default(var10000, var10001, null, 2, null);
         int $i$a$_also_VehicleEntity$readAdditionalSaveData$1 = 0;
         secondaryWeaponTag.vehicleWeaponIdentity = key;
         newMap.put(key, secondaryWeaponTag);
      }

      this.setGunDataMap(newMap);
      this.setHealth(compound.contains("Health") ? compound.getFloat("Health") : this.getMaxHealth());
      this.setTurretHealth(VehicleComponentHealthPersistenceKt.componentHealthOrDefault(compound, "TurretHealth", "TurretDamaged", this.getTurretMaxHealth()));
      this.setLeftWheelHealth(
         VehicleComponentHealthPersistenceKt.componentHealthOrDefault(compound, "LeftWheelHealth", "LeftWheelDamaged", this.getWheelMaxHealth())
      );
      this.setRightWheelHealth(
         VehicleComponentHealthPersistenceKt.componentHealthOrDefault(compound, "RightWheelHealth", "RightWheelDamaged", this.getWheelMaxHealth())
      );
      this.setMainEngineHealth(
         VehicleComponentHealthPersistenceKt.componentHealthOrDefault(compound, "MainEngineHealth", "MainEngineDamaged", this.getEngineMaxHealth())
      );
      this.setSubEngineHealth(
         VehicleComponentHealthPersistenceKt.componentHealthOrDefault(compound, "SubEngineHealth", "SubEngineDamaged", this.getEngineMaxHealth())
      );
      this.setTurretDamaged(compound.getBoolean("TurretDamaged"));
      this.setLeftWheelDamaged(compound.getBoolean("LeftWheelDamaged"));
      this.setRightWheelDamaged(compound.getBoolean("RightWheelDamaged"));
      this.setMainEngineDamaged(compound.getBoolean("MainEngineDamaged"));
      this.setSubEngineDamaged(compound.getBoolean("SubEngineDamaged"));
      this.vehicleModuleStateService.readAdditionalSaveData(compound);
      AircraftDamageSections.enforceTailMount(this, "load");
      this.vehicleActionController.readAdditionalSaveData(compound);
      this.setInitialPassengerReloadProgressApplied(compound.getBoolean("InitialPassengerReloadProgressApplied"));
      this.setPower(compound.getFloat("Power"));
      this.setDecoyReady(compound.getBoolean("DecoyReady"));
      this.aircraftCountermeasures.load(compound);
      this.setSynchedGearRot(compound.getFloat("GearRot"));
      this.setGearUp(compound.getBoolean("GearUp"));
      Float var28 = compound.getFloat("WingSweep");
      float var30 = var28.floatValue();
      int $i$a$_takeIf_VehicleEntity$readAdditionalSaveData$2 = 0;
      boolean var26 = !Float.isInfinite(var30) && !Float.isNaN(var30) && (0.0F <= var30 ? var30 <= 1.0F : false);
      this.setSynchedWingSweep((var26 ? var28 : null) != null ? var26 ? var28 : null : 0.0F);
      this.setWingSweepSwept(compound.getBoolean("WingSweepSwept"));
      this.wingSweep = this.getSynchedWingSweep();
      this.wingSweepO = this.getSynchedWingSweep();
      this.setSynchedPropellerRot(compound.getFloat("PropellerRot"));
      this.setChargeProgress(compound.getFloat("ChargeProgress"));
      this.setLastAttackerUUID(compound.getString("LastAttacker"));
      this.setLastDriverUUID(compound.getString("LastDriver"));
      Tag dogTagTag = compound.get("DogTagIcon");
      List list = new ArrayList();
      if (dogTagTag instanceof ListTag) {
         Iterable $this$forEach$iv = (Iterable)dogTagTag;
         $i$a$_takeIf_VehicleEntity$readAdditionalSaveData$2 = 0;

         for (Object element$iv : $this$forEach$iv) {
            Tag it = (Tag)element$iv;
            int $i$a$_forEach_VehicleEntity$readAdditionalSaveData$3 = 0;
            List sl = new ArrayList();
            if (it instanceof IntArrayTag) {
               int[] var67 = ((IntArrayTag)it).getAsIntArray();
               Intrinsics.checkNotNullExpressionValue(var67, "getAsIntArray(...)");
               int[] var13 = var67;
               int $i$f$map = 0;
               int[] $this$mapTo$iv$iv = var13;
               var destination$iv$iv = new ArrayList(var13.length);
               int $i$f$mapTo = 0;
               int var19 = 0;

               for (int var20 = var13.length; var19 < var20; var19++) {
                  int item$iv$iv = $this$mapTo$iv$iv[var19];
                  int $i$a$_map_VehicleEntity$readAdditionalSaveData$3$1 = 0;
                  destination$iv$iv.add((short)item$iv$iv);
               }

               sl.addAll((Collection & List)destination$iv$iv);
            }

            list.add(sl);
         }
      }

      this.setDogTagIcon(list);
      this.setServerYaw(compound.getFloat("ServerYaw"));
      this.setServerPitch(compound.getFloat("ServerPitch"));
      this.setWreck(compound.getBoolean("IsWreck"));
      this.setAircraftWreckStart(compound.contains("AircraftWreckStart") ? RangesKt.coerceAtLeast(compound.getLong("AircraftWreckStart"), -1L) : -1L);
      Float var34 = compound.getFloat("AircraftWreckMotionX");
      float var39 = var34.floatValue();
      int $i$a$_takeIf_VehicleEntity$readAdditionalSaveData$4 = 0;
      var26 = !Float.isInfinite(var39) && !Float.isNaN(var39) && java.lang.Math.abs(var39) < 100.0F;
      this.setAircraftWreckMotionX((var26 ? var34 : null) != null ? var26 ? var34 : null : 0.0F);
      Float var35 = compound.getFloat("AircraftWreckMotionY");
      var39 = var35.floatValue();
      $i$a$_takeIf_VehicleEntity$readAdditionalSaveData$4 = 0;
      var26 = !Float.isInfinite(var39) && !Float.isNaN(var39) && java.lang.Math.abs(var39) < 100.0F;
      this.setAircraftWreckMotionY((var26 ? var35 : null) != null ? var26 ? var35 : null : 0.0F);
      Float var36 = compound.getFloat("AircraftWreckMotionZ");
      var39 = var36.floatValue();
      $i$a$_takeIf_VehicleEntity$readAdditionalSaveData$4 = 0;
      var26 = !Float.isInfinite(var39) && !Float.isNaN(var39) && java.lang.Math.abs(var39) < 100.0F;
      this.setAircraftWreckMotionZ((var26 ? var36 : null) != null ? var26 ? var36 : null : 0.0F);
      this.setAircraftWreckWings(compound.contains("AircraftWreckWings") ? RangesKt.coerceIn(compound.getInt("AircraftWreckWings"), -1, 3) : -1);
      this.setAircraftWreckImpactTime(
         compound.contains("AircraftWreckImpactTime") ? RangesKt.coerceAtLeast(compound.getLong("AircraftWreckImpactTime"), -1L) : -1L
      );
      this.aircraftWreckBounces = RangesKt.coerceIn(compound.getInt("AircraftWreckBounces"), 0, 3);
      this.setSympatheticDetonated(compound.getBoolean("SympatheticDetonated"));
      this.setTurretBurned(compound.getBoolean("TurretBurned"));
      this.setTurretBurnTimer(compound.getInt("TurretBurnTimer"));
      Tag selectedWeaponTag = compound.get("SelectedWeapon");
      int[] selected = selectedWeaponTag instanceof IntArrayTag ? ((IntArrayTag)selectedWeaponTag).getAsIntArray() : new int[this.getMaxPassengers()];
      int var42 = this.getMaxPassengers();
      ArrayList var47 = new ArrayList(var42);

      for (int var50 = 0; var50 < var42; var50++) {
         int $i$a$_List_VehicleEntity$readAdditionalSaveData$7 = 0;
         Intrinsics.checkNotNull(selected);
         Integer var63 = ArraysKt.getOrNull(selected, var50);
         var47.add(var63 != null ? var63 : -1);
      }

      this.setSelectedWeapon(var47);
      Tag secondaryWeaponTag = compound.get("SecondaryWeapon");
      int[] var64;
      if (secondaryWeaponTag instanceof IntArrayTag) {
         var64 = ((IntArrayTag)secondaryWeaponTag).getAsIntArray();
      } else {
         int var51 = 0;
         int var54 = this.getMaxPassengers();

         int[] var56;
         for (var56 = new int[var54]; var51 < var54; var51++) {
            var56[var51] = -1;
         }

         var64 = var56;
      }

      int[] secondary = var64;
      int var52 = this.getMaxPassengers();
      ArrayList var55 = new ArrayList(var52);

      for (int var57 = 0; var57 < var52; var57++) {
         int $i$a$_List_VehicleEntity$readAdditionalSaveData$8 = 0;
         Intrinsics.checkNotNull(secondary);
         Integer var65 = ArraysKt.getOrNull(secondary, var57);
         var55.add(var65 != null ? var65 : -1);
      }

      this.setSecondaryWeapon(var55);
      this.inventoryEnergyService.readEnergy(compound.get("Energy"));
      this.resizeItems();
      if (compound.contains("Inventory")) {
         this.getInventory().deserializeNBT(compound.getCompound("Inventory"));
      } else {
         NonNullList items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
         ContainerHelper.loadAllItems(compound, items);
         VehicleContainerHandler var66 = this.getInventory();
         Intrinsics.checkNotNull(items);
         var66.setItems(items);
      }
   }

   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      this.checkSeatsSize();
      compound.putFloat("Health", this.getHealth());
      String overrideString = this.getOverride();
      if (!StringsKt.isBlank(overrideString)) {
         compound.putString("Override", overrideString);
      }

      compound.putString("LastAttacker", this.getLastAttackerUUID());
      compound.putString("LastDriver", this.getLastDriverUUID());
      ListTag listTag = new ListTag();
      Iterable $this$forEach$iv = this.getDogTagIcon();
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         List it = (List)element$iv;
         int $i$a$_forEach_VehicleEntity$addAdditionalSaveData$1 = 0;
         short[] $this$map$iv = CollectionsKt.toShortArray(it);
         int $i$f$map = 0;
         short[] $this$mapTo$iv$iv = $this$map$iv;
         var destination$iv$iv = new ArrayList($this$map$iv.length);
         int $i$f$mapTo = 0;
         int var16 = 0;

         for (int var17 = $this$map$iv.length; var16 < var17; var16++) {
            short item$iv$iv = $this$mapTo$iv$iv[var16];
            int $i$a$_map_VehicleEntity$addAdditionalSaveData$1$1 = 0;
            destination$iv$iv.add(Integer.valueOf(item$iv$iv));
         }

         List var22 = (List)destination$iv$iv;
         listTag.add(new IntArrayTag(var22));
      }

      compound.put("DogTagIcon", (Tag)listTag);
      CompoundTag tag = new CompoundTag();

      for (Entry kv : (java.util.Set<Entry>)(java.util.Set)this.getGunDataMap().entrySet()) {
         GunData.Companion var10000 = GunData.Companion;
         ItemStack var10001 = ((GunData)kv.getValue()).stack.copy();
         Intrinsics.checkNotNullExpressionValue(var10001, "copy(...)");
         GunData data = GunData.Companion.from$default(var10000, var10001, null, 2, null);
         data.backupAmmoCount.reset();
         data.save();
         CompoundTag stackTag = data.stack.save(new CompoundTag());
         stackTag.remove("id");
         stackTag.remove("count");
         if (!stackTag.isEmpty()) {
            tag.put((String)kv.getKey(), (Tag)stackTag);
         }
      }

      if (!tag.isEmpty()) {
         compound.put("WeaponState", (Tag)tag);
      }

      compound.putFloat("TurretHealth", this.getTurretHealth());
      compound.putFloat("LeftWheelHealth", this.getLeftWheelHealth());
      compound.putFloat("RightWheelHealth", this.getRightWheelHealth());
      compound.putFloat("MainEngineHealth", this.getMainEngineHealth());
      compound.putFloat("SubEngineHealth", this.getSubEngineHealth());
      compound.putBoolean("TurretDamaged", this.getTurretDamaged());
      compound.putBoolean("LeftWheelDamaged", this.getLeftWheelDamaged());
      compound.putBoolean("RightWheelDamaged", this.getRightWheelDamaged());
      compound.putBoolean("MainEngineDamaged", this.getMainEngineDamaged());
      compound.putBoolean("SubEngineDamaged", this.getSubEngineDamaged());
      this.vehicleModuleStateService.writeAdditionalSaveData(compound);
      this.vehicleActionController.writeAdditionalSaveData(compound);
      if (this.getInitialPassengerReloadProgressApplied() || this.initialPassengerReloadProgressPercent() > 0 || this.armsGunsOnFirstBoarding()) {
         compound.putBoolean("InitialPassengerReloadProgressApplied", this.getInitialPassengerReloadProgressApplied());
      }

      compound.putFloat("Power", this.getPower());
      compound.putBoolean("DecoyReady", this.getDecoyReady());
      this.aircraftCountermeasures.save(compound);
      compound.putFloat("GearRot", this.getSynchedGearRot());
      compound.putBoolean("GearUp", this.getGearUp());
      compound.putFloat("WingSweep", this.getSynchedWingSweep());
      compound.putBoolean("WingSweepSwept", this.getWingSweepSwept());
      compound.putFloat("PropellerRot", this.getSynchedPropellerRot());
      compound.putFloat("ChargeProgress", this.getChargeProgress());
      compound.putFloat("ServerYaw", this.getServerYaw());
      compound.putFloat("ServerPitch", this.getServerPitch());
      if (this.getMaxPassengers() > 0) {
         compound.putIntArray("SelectedWeapon", this.getSelectedWeapon());
         compound.putIntArray("SecondaryWeapon", this.getSecondaryWeapon());
      }

      this.inventoryEnergyService.writeEnergy(compound);
      compound.putBoolean("IsWreck", this.isWreck());
      compound.putLong("AircraftWreckStart", this.getAircraftWreckStart());
      compound.putFloat("AircraftWreckMotionX", this.getAircraftWreckMotionX());
      compound.putFloat("AircraftWreckMotionY", this.getAircraftWreckMotionY());
      compound.putFloat("AircraftWreckMotionZ", this.getAircraftWreckMotionZ());
      compound.putInt("AircraftWreckWings", this.getAircraftWreckWings());
      compound.putLong("AircraftWreckImpactTime", this.getAircraftWreckImpactTime());
      compound.putInt("AircraftWreckBounces", this.aircraftWreckBounces);
      compound.putBoolean("SympatheticDetonated", this.getSympatheticDetonated());
      compound.putBoolean("TurretBurned", this.getTurretBurned());
      compound.putInt("TurretBurnTimer", this.getTurretBurnTimer());
      this.resizeItems();
      compound.put("Inventory", (Tag)this.getInventory().serializeNBT());
   }

   private final InteractionResult recoverVehicleItem(Player player) {
      ItemStack var10000 = VehicleItemLifecycleProviders.createFromEntity(this);
      if (var10000 == null) {
         return null;
      } else {
         ItemStack item = var10000;
         if (this.level().isClientSide) {
            return InteractionResult.sidedSuccess(true);
         } else if (!item.isEmpty() && item.getCount() == 1) {
            ItemStack delivery = item.copy();
            boolean inserted = player.addItem(delivery);
            boolean delivered = inserted && delivery.isEmpty() ? true : (!delivery.isEmpty() ? player.drop(delivery, false) != null : inserted);
            if (!delivered) {
               return InteractionResult.PASS;
            } else {
               this.remove(RemovalReason.DISCARDED);
               this.discard();
               return InteractionResult.SUCCESS;
            }
         } else {
            return InteractionResult.PASS;
         }
      }
   }

   private final boolean holdsExternalWrenchTool(Player player) {
      ResourceLocation var10000 = BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem());
      Intrinsics.checkNotNullExpressionValue(var10000, "getKey(...)");
      ResourceLocation mainId = var10000;
      if (Intrinsics.areEqual(mainId.getNamespace(), "berts_vehicle_pack") && Intrinsics.areEqual(mainId.getPath(), "wrench")) {
         return true;
      } else {
         var10000 = BuiltInRegistries.ITEM.getKey(player.getOffhandItem().getItem());
         Intrinsics.checkNotNullExpressionValue(var10000, "getKey(...)");
         ResourceLocation offId = var10000;
         return Intrinsics.areEqual(offId.getNamespace(), "berts_vehicle_pack") && Intrinsics.areEqual(offId.getPath(), "wrench");
      }
   }

   @NotNull
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      if (player.getVehicle() == this) {
         return InteractionResult.PASS;
      } else if (this.holdsExternalWrenchTool(player)) {
         return InteractionResult.PASS;
      } else {
         ItemStack stack = player.getMainHandItem();
         if (player.isShiftKeyDown() && stack.is((Item)ModItems.DOG_TAG.get())) {
            DogTagItem.Companion var10001 = DogTagItem.Companion;
            Intrinsics.checkNotNull(stack);
            Object[] var20 = (Object[])var10001.getColors(stack);
            int $i$f$map = 0;
            Object[] it = var20;
            var destination$iv$iv = new ArrayList(var20.length);
            int $i$f$mapTo = 0;
            int var9 = 0;

            for (int var10 = var20.length; var9 < var10; var9++) {
               Object item$iv$iv = it[var9];
               short[] itx = (short[])item$iv$iv;
               int $i$a$_map_VehicleEntity$interact$1 = 0;
               destination$iv$iv.add(ArraysKt.toList(itx));
            }

            this.setDogTagIcon(CollectionsKt.toList((Iterable & List)destination$iv$iv));
            return InteractionResult.SUCCESS;
         } else if (stack.getItem() instanceof NameTagItem && stack.hasCustomHoverName()) {
            this.setCustomName(stack.getHoverName());
            stack.shrink(1);
            InteractionResult var27 = InteractionResult.sidedSuccess(this.level().isClientSide());
            Intrinsics.checkNotNullExpressionValue(var27, "sidedSuccess(...)");
            return var27;
         } else if (this.hasMenu() && player.isShiftKeyDown() && !stack.is(ModTags.Items.TOOLS_CROWBAR)) {
            this.openMenu(player);
            InteractionResult var26 = InteractionResult.sidedSuccess(player.level().isClientSide);
            Intrinsics.checkNotNullExpressionValue(var26, "sidedSuccess(...)");
            return var26;
         } else if (stack.is((Item)ModItems.VEHICLE_DAMAGE_ANALYZER.get())) {
            if (!this.level().isClientSide) {
               if (this.damageDebugResultReceiver != null) {
                  this.damageDebugResultReceiver = null;
                  Object[] var18 = new Object[]{this.getDisplayName()};
                  player.displayClientMessage((Component)Component.translatable("des.superbwarfare.vehicle_damage_analyzer.unbind", var18), true);
               } else {
                  this.damageDebugResultReceiver = player;
                  Object[] var19 = new Object[]{this.getDisplayName()};
                  player.displayClientMessage((Component)Component.translatable("des.superbwarfare.vehicle_damage_analyzer.bind", var19), true);
               }
            }

            return InteractionResult.SUCCESS;
         } else if (player.isShiftKeyDown() && stack.is(ModTags.Items.TOOLS_CROWBAR) && this.getPassengers().isEmpty()) {
            if (this.isWreck()) {
               return InteractionResult.PASS;
            } else {
               InteractionResult var16 = this.recoverVehicleItem(player);
               if (var16 != null) {
                  int $i$a$_let_VehicleEntity$interact$2 = 0;
                  return var16;
               } else {
                  for (ItemStack item : this.getRetrieveItems()) {
                     ItemHandlerHelper.giveItemToPlayer(player, item);
                  }

                  this.remove(RemovalReason.DISCARDED);
                  this.discard();
                  return InteractionResult.SUCCESS;
               }
            }
         } else {
            if (!player.isShiftKeyDown() && this.getMaxPassengers() > 0) {
               if ((Boolean)VehicleConfig.SAME_TEAM_ENTER_VEHICLE.get()) {
                  for (Entity passenger : this.getPassengers()) {
                     if (passenger.getTeam() != null) {
                        TDMSavedData.Companion var10000 = TDMSavedData.Companion;
                        Intrinsics.checkNotNull(passenger);
                        if (var10000.enabledTDM(passenger) || passenger.getTeam() != player.getTeam()) {
                           return InteractionResult.PASS;
                        }
                     }
                  }

                  if (this.getLastDriver() != null && !SeekTool.IN_SAME_TEAM.test(player, this.getLastDriver())) {
                     Entity var24 = this.getLastDriver();
                     if ((var24 != null ? var24.getTeam() : null) != null) {
                        return InteractionResult.PASS;
                     }
                  }
               }

               if (this.isWreck()) {
                  return InteractionResult.PASS;
               }

               if (this.getFirstPassenger() == null) {
                  if (player instanceof FakePlayer) {
                     return InteractionResult.PASS;
                  }

                  VehicleVecUtils.INSTANCE.setDriverAngle(this, player);
                  player.setSprinting(false);
                  if (player.level() instanceof ServerLevel) {
                     return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
                  }

                  return InteractionResult.SUCCESS;
               }

               if (!(this.getFirstPassenger() instanceof Player)) {
                  if (player instanceof FakePlayer) {
                     return InteractionResult.PASS;
                  }

                  Entity var25 = this.getFirstPassenger();
                  Intrinsics.checkNotNull(var25);
                  var25.stopRiding();
                  VehicleVecUtils.INSTANCE.setDriverAngle(this, player);
                  player.setSprinting(false);
                  if (player.level() instanceof ServerLevel) {
                     return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
                  }

                  return InteractionResult.SUCCESS;
               }

               if (this.canAddPassenger((Entity)player)) {
                  if (player instanceof FakePlayer) {
                     return InteractionResult.PASS;
                  }

                  player.setSprinting(false);
                  if (player.level() instanceof ServerLevel) {
                     return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
                  }

                  return InteractionResult.SUCCESS;
               }
            }

            return InteractionResult.PASS;
         }
      }
   }

   @Nullable
   public final Entity getLastDriver() {
      Level var10000 = this.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      return EntityFindUtil.findEntity(var10000, this.getLastDriverUUID());
   }

   public final boolean acceptsDamageSource(@NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(source, "source");
      return this.vehicleDamageLifecycleService.acceptsSource(source);
   }

   public boolean hurt(@NotNull DamageSource source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      return this.vehicleDamageLifecycleService.hurt(source, amount);
   }

   @NotNull
   public final ResolvedVehicleDamageResult applyResolvedDamage(@NotNull ResolvedVehicleDamageRequest request) {
      Intrinsics.checkNotNullParameter(request, "request");
      return this.vehicleDamageLifecycleService.applyResolved(request);
   }

   @NotNull
   public DamageModifier getDamageModifier() {
      DamageModifier var10000 = this.data().damageModifier();
      Intrinsics.checkNotNullExpressionValue(var10000, "damageModifier(...)");
      return var10000;
   }

   public final float computeVehicleDamageAfterModifiers(@NotNull DamageSource source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      return this.vehicleDamageLifecycleService.computeAfterModifiers(source, amount);
   }

   public final float getSourceAngle(@NotNull DamageSource source, float multiplier) {
      Intrinsics.checkNotNullParameter(source, "source");
      return VehicleVecUtils.INSTANCE.getDamageSourceAngle(this, source, multiplier);
   }

   public final void heal(float pHealAmount) {
      if (this.level() instanceof ServerLevel && this.getHealth() > 0.0F) {
         this.setHealth(this.getHealth() + pHealAmount);
      }
   }

   public final void onHurt(float pHealAmount, @Nullable Entity attacker, boolean send) {
      if (this.level() instanceof ServerLevel) {
         Holder holder = Holder.direct(ModSounds.INDICATION_VEHICLE.get());
         if (pHealAmount > 0.0F && send) {
            this.repairCoolDown = this.maxRepairCoolDown();

            for (Entity entity : this.getPassengers()) {
               if (entity instanceof ServerPlayer) {
                  ((ServerPlayer)entity)
                     .connection
                     .send(
                        (Packet)(
                           new ClientboundSoundPacket(
                              holder,
                              SoundSource.PLAYERS,
                              ((ServerPlayer)entity).getX(),
                              ((ServerPlayer)entity).getEyeY(),
                              ((ServerPlayer)entity).getZ(),
                              0.25F + 4.75F * pHealAmount / this.getMaxHealth(),
                              super.random.nextFloat() * 0.1F + 0.6F,
                              ((ServerPlayer)entity).level().random.nextLong()
                           )
                        )
                     );
               }
            }
         }

         this.setHealth(this.getHealth() - Math.min(pHealAmount, this.getMaxHealth() + 1));
      }
   }

   public final void sendHitFeedback(@NotNull DamageSource source, float amount, boolean killed) {
      Intrinsics.checkNotNullParameter(source, "source");
      if (this.level() instanceof ServerLevel && !(this instanceof DroneEntity) && amount > 0.0F) {
         LinkedHashSet players = new LinkedHashSet();
         sendHitFeedback$collect(players, source.getEntity(), 0);
         if (players.isEmpty()) {
            sendHitFeedback$collect(players, source.getDirectEntity(), 0);
         }

         if (!players.isEmpty() && HIT_FEEDBACK_LOG) {
            Logger var10000 = Mod.LOGGER;
            String var10002 = this.getType().getDescriptionId();
            Float var10003 = amount;
            String var10004 = killed ? "kill" : "hit";
            String var10005 = source.getMsgId();
            Iterable holder = players;
            String var19 = var10005;
            String var18 = var10004;
            Float var17 = var10003;
            String var16 = var10002;
            String var15 = "Vehicle hit feedback: {} took {} ({}) from {} -> {}";
            Logger var14 = var10000;
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(holder, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : holder) {
               ServerPlayer it = (ServerPlayer)item$iv$iv;
               int $i$a$_map_VehicleEntity$sendHitFeedback$1 = 0;
               destination$iv$iv.add(it.getGameProfile().getName());
            }

            List var20 = (List)destination$iv$iv;
            var14.info(var15, var16, var17, var18, var19, var20);
         }

         Holder holder = Holder.direct(ModSounds.INDICATION_VEHICLE.get());
         Iterator var23 = players.iterator();
         Intrinsics.checkNotNullExpressionValue(var23, "iterator(...)");
         Iterator var22 = var23;

         while (var22.hasNext()) {
            var23 = (Iterator)var22.next();
            Intrinsics.checkNotNullExpressionValue(var23, "next(...)");
            ServerPlayer player = (ServerPlayer)var23;
            if (player.getVehicle() != this) {
               player.connection
                  .send(
                     (Packet)(
                        new ClientboundSoundPacket(
                           holder,
                           SoundSource.PLAYERS,
                           player.getX(),
                           player.getEyeY(),
                           player.getZ(),
                           0.25F + RangesKt.coerceAtMost(2.75F * amount / this.getMaxHealth(), 2.75F),
                           super.random.nextFloat() * 0.1F + 0.9F,
                           player.level().random.nextLong()
                        )
                     )
                  );
               MinecraftUtil.sendPacket((Player)player, new ClientIndicatorMessage(killed ? 2 : 0, killed ? 8 : 5));
            }
         }
      }
   }

   public final float getHealth() {
      Object var10000 = super.entityData.get(HEALTH);
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return ((Number)var10000).floatValue();
   }

   public final void setHealth(float value) {
      super.entityData.set(HEALTH, RangesKt.coerceIn(value, -this.getMaxHealth() - 10, this.getMaxHealth()));
   }

   public final float getMaxHealth() {
      return this.computed().getMaxHealth();
   }

   public float getTurretMaxHealth() {
      return 50.0F;
   }

   public float getWheelMaxHealth() {
      return 50.0F;
   }

   public float getEngineMaxHealth() {
      return 50.0F;
   }

   public void lavaHurt() {
      if (super.tickCount % 10 == 0) {
         DamageSource var10001 = this.damageSources().lava();
         Intrinsics.checkNotNullExpressionValue(var10001, "lava(...)");
         this.hurt(var10001, 4.0F);
      }
   }

   public void makeStuckInBlock(@NotNull BlockState pState, @NotNull Vec3 pMotionMultiplier) {
      Intrinsics.checkNotNullParameter(pState, "pState");
      Intrinsics.checkNotNullParameter(pMotionMultiplier, "pMotionMultiplier");
   }

   @ParametersAreNonnullByDefault
   protected void playStepSound(@NotNull BlockPos pPos, @NotNull BlockState pState) {
      Intrinsics.checkNotNullParameter(pPos, "pPos");
      Intrinsics.checkNotNullParameter(pState, "pState");
      this.playSound((SoundEvent)ModSounds.WHEEL_VEHICLE_STEP.get(), (float)(this.getDeltaMovement().length() * 0.1), super.random.nextFloat() * 0.15F + 1.05F);
   }

   public boolean canBeCollidedWith() {
      return this.usesAircraftTerrainContact() ? false : this.enableAABB();
   }

   public boolean isPickable() {
      return !this.isRemoved();
   }

   public boolean skipAttackInteraction(@NotNull Entity attacker) {
      Intrinsics.checkNotNullParameter(attacker, "attacker");
      return this.hasPassenger(attacker) || super.skipAttackInteraction(attacker);
   }

   protected boolean canAddPassenger(@NotNull Entity pPassenger) {
      Intrinsics.checkNotNullParameter(pPassenger, "pPassenger");
      return this.getPassengers().size() < this.getMaxPassengers();
   }

   public final int getMaxPassengers() {
      return this.computed().seats().size();
   }

   public int maxRepairCoolDown() {
      return this.computed().getRepairCooldown();
   }

   public final float repairAmount() {
      return this.computed().getRepairAmount();
   }

   /** @deprecated */
   @Deprecated(message = "Binary compatibility trampoline; use beforeVehicleTick()/afterVehicleTick() hooks")
   public void baseTick() {
      this.beforeVehicleTick();
      DefaultVehicleData computed = this.vehicleTickPipeline.beforeVanillaLifecycle();
      super.baseTick();
      this.vehicleTickPipeline.afterVanillaLifecycle(computed);
      this.afterVehicleTick();
   }

   public void updateFluidHeightAndDoFluidPushing(@NotNull Predicate<FluidState> shouldUpdate) {
      Intrinsics.checkNotNullParameter(shouldUpdate, "shouldUpdate");
      if (this.level().isClientSide || !this.clearOfAllSections()) {
         super.updateFluidHeightAndDoFluidPushing(shouldUpdate);
      }
   }

   private final boolean clearOfAllSections() {
      AABB box = this.getBoundingBox();
      Level var4 = this.level();
      ServerLevel var10000 = var4 instanceof ServerLevel ? (ServerLevel)var4 : null;
      if ((var4 instanceof ServerLevel ? (ServerLevel)var4 : null) != null) {
         ServerChunkCache var9 = var10000.getChunkSource();
         if (var9 != null) {
            ServerChunkCache source = var9;
            int cx = Mth.floor(box.minX) >> 4;
            int var8 = Mth.floor(box.maxX) >> 4;
            if (cx <= var8) {
               while (true) {
                  int cz = Mth.floor(box.minZ) >> 4;
                  int var6 = Mth.floor(box.maxZ) >> 4;
                  if (cz <= var6) {
                     while (true) {
                        LevelChunk var10 = source.getChunkNow(cx, cz);
                        if (var10 == null) {
                           return false;
                        }

                        LevelChunk chunk = var10;
                        if (box.minY < chunk.getHighestSectionPosition() + 16) {
                           return false;
                        }

                        if (cz == var6) {
                           break;
                        }

                        cz++;
                     }
                  }

                  if (cx == var8) {
                     break;
                  }

                  cx++;
               }
            }

            return true;
         }
      }

      return false;
   }

   protected void beforeVehicleTick() {
   }

   protected void afterVehicleTick() {
   }

   @NotNull
   public final DefaultVehicleData tickPipelineBeforeVanillaLifecycle$superbwarfare() {
      if (this.prevMotion == null) {
         this.prevMotion = this.getDeltaMovement();
      }

      this.prevPitchAngle = this.pitchAngle;
      this.prevRollAngle = this.rollAngle;
      DefaultVehicleData computed = this.computed();
      if (this.level().isClientSide) {
         this.tickClientSounds(computed);
      } else {
         this.vehicleWeaponRuntime.normalizePersistedWeaponSlots();
         this.vehicleWeaponRuntime.tickWeapons();
      }

      this.setWasEngineRunning(this.engineRunning());
      this.setWasHornWorking(this.hornWorking());
      this.setWasStuka(this.stuka());
      this.setWasHeliCrash(this.heliCrash());
      this.setWasVehicleSkip(this.vehicleSkip());
      this.prevRoll = this.roll;
      this.setTurretYRotO(this.getTurretYRot());
      this.setTurretXRotO(this.getTurretXRot());
      this.gunYRotO = this.gunYRot;
      this.gunXRotO = this.gunXRot;
      this.leftWheelRotO = this.leftWheelRot;
      this.rightWheelRotO = this.rightWheelRot;
      this.leftTrackO = this.leftTrack;
      this.rightTrackO = this.rightTrack;
      this.rudderRotO = this.rudderRot;
      this.propellerRotO = this.propellerRot;
      this.recoilShakeO = this.recoilShake;
      if (this.jumpCoolDown > 0 && this.onGround()) {
         int var2 = this.jumpCoolDown;
         this.jumpCoolDown = var2 + -1;
      }

      this.lastTickSpeed = new Vec3(this.getDeltaMovement().x, this.getDeltaMovement().y + 0.06, this.getDeltaMovement().z).length();
      this.lastTickVerticalSpeed = this.getDeltaMovement().y + 0.06;
      if (this.collisionCoolDown > 0) {
         int var3 = this.collisionCoolDown;
         this.collisionCoolDown = var3 + -1;
      }

      this.setLaserScaleO(this.getLaserScale());
      this.flap1LRotO = this.flap1LRot;
      this.flap1RRotO = this.flap1RRot;
      this.flap1L2RotO = this.flap1L2Rot;
      this.flap1R2RotO = this.flap1R2Rot;
      this.flap2LRotO = this.flap2LRot;
      this.flap2RRotO = this.flap2RRot;
      this.flap3RotO = this.flap3Rot;
      this.gearRotO = this.gearRot;
      this.wingSweepO = this.wingSweep;
      this.deltaMovementO = this.getDeltaMovement();
      this.positionO = this.position();
      this.absoluteSpeedO = this.absoluteSpeed;
      return computed;
   }

   public final void tickPipelineLifecycleAfterVanilla$superbwarfare(@NotNull DefaultVehicleData computed) {
      Intrinsics.checkNotNullParameter(computed, "computed");
      if (this.getLaserScale() > 0.0F) {
         this.setLaserScale(Math.max(this.getLaserScale() - 0.1F, 0.0F));
         this.setLaserScale(this.getLaserScale() * 0.9F);
      }

      if (this.getLaserScale() == 0.0F) {
         this.setLaserLength(0.0F);
      }

      if (this.repairCoolDown > 0) {
         int delta = this.repairCoolDown;
         this.repairCoolDown = delta + -1;
      }

      if (this.getHealth() >= this.getMaxHealth()) {
         this.repairCoolDown = this.maxRepairCoolDown();
      }

      if (!this.isFixedWingFlightVehicle() && this.getVehicleType() != VehicleType.HELICOPTER) {
         float delta;
         for (delta = Math.abs(this.getYRot() - super.yRotO); this.getYRot() > 180.0F; super.yRotO = this.getYRot() - delta) {
            this.setYRot(this.getYRot() - 360.0F);
         }

         while (this.getYRot() <= -180.0F) {
            this.setYRot(this.getYRot() + 360.0F);
            super.yRotO = delta + this.getYRot();
         }

         float deltaX;
         for (deltaX = Math.abs(this.getXRot() - super.xRotO); this.getXRot() > 180.0F; super.xRotO = this.getXRot() - deltaX) {
            this.setXRot(this.getXRot() - 360.0F);
         }

         while (this.getXRot() <= -180.0F) {
            this.setXRot(this.getXRot() + 360.0F);
            super.xRotO = deltaX + this.getXRot();
         }

         float deltaZ;
         for (deltaZ = Math.abs(this.roll - this.prevRoll); this.roll > 180.0F; this.prevRoll = this.roll - deltaZ) {
            this.setZRot(this.roll - 360.0F);
         }

         while (this.roll <= -180.0F) {
            this.setZRot(this.roll + 360.0F);
            this.prevRoll = deltaZ + this.roll;
         }
      } else {
         int $i$f$withBoundsBatch = 0;
         int deltaZ = this.boundsBatch++;

         try {
            int $i$a$_withBoundsBatch_VehicleEntity$tickPipelineLifecycleAfterVanilla$1 = 0;
            this.setYRot(VehicleFlightAttitude.INSTANCE.wrap(this.getYRot()));
            this.setXRot(VehicleFlightAttitude.INSTANCE.wrap(this.getXRot()));
            this.setZRot(VehicleFlightAttitude.INSTANCE.wrap(this.roll));
            super.yRotO = VehicleFlightAttitude.INSTANCE.alignedPrevious(super.yRotO, this.getYRot());
            super.xRotO = VehicleFlightAttitude.INSTANCE.alignedPrevious(super.xRotO, this.getXRot());
            this.prevRoll = VehicleFlightAttitude.INSTANCE.alignedPrevious(this.prevRoll, this.roll);
         } finally {
            this.boundsBatch += -1;
            if (this.boundsBatch == 0 && this.boundsPending) {
               this.boundsPending = false;
               this.refreshPhysicalCollisionBounds();
            }
         }
      }

      this.handleClientSync();
      this.vehicleDestructionLifecycleService.tickAfterVanilla();
      if (this.level() instanceof ServerLevel) {
         this.vehicleActionController.tickServer();
      }
   }

   public final void tickPipelineTravel$superbwarfare() {
      this.travel();
      this.applyUnoccupiedParkingBrake();
   }

   public final void tickPipelineControlBeforeMovement$superbwarfare(@NotNull DefaultVehicleData computed) {
      Intrinsics.checkNotNullParameter(computed, "computed");
      if (this.getHealth() <= computed.getSelfHurtPercent() * this.getMaxHealth()) {
         this.onHurt(computed.getSelfHurtAmount(), this.getLastAttacker(), false);
      } else if (this.repairCoolDown == 0 && this.getHealth() > 0.0F && VehicleRepairPolicies.resolve(this).getPassiveHullRepairEnabled()) {
         this.heal(this.repairAmount());
      }

      if (this.getMaxPassengers() > 0 && this.getFirstPassenger() != null) {
         Entity var10001 = this.getFirstPassenger();
         Intrinsics.checkNotNull(var10001);
         this.setLastDriverUUID(var10001.getStringUUID());
      }

      if (this.getPassengers().isEmpty()) {
         int deltaT = this.noPassengerTime++;
         if (this.noPassengerTime > 200) {
            this.setLastDriverUUID("undefined");
         }
      } else {
         this.noPassengerTime = 0;
      }

      this.setMouseMoveSpeedX(this.getMouseMoveSpeedX() * 0.95F);
      this.setMouseMoveSpeedY(this.getMouseMoveSpeedY() * 0.95F);
      if (this.level().isClientSide) {
         refreshClientAimPresentationFromSyncedData$superbwarfare$default(this, 0.0F, 1, null);
         this.vehicleActionController.consumeClient((String)super.entityData.get(VEHICLE_ACTION_SNAPSHOT));
      }

      if (!this.isFixedWingFlightVehicle()
         && this.hasTurret()
         && !this.isVehicleAimChannelStowed(VehicleAimChannel.TURRET)
         && !this.isVehicleAimChannelReloadStowed(
            this.getTurretControllerIndex() >= 0 ? RangesKt.coerceAtLeast(this.getSelectedWeapon(this.getTurretControllerIndex()), 0) : 0
         )) {
         Entity turretController = this.getNthEntity(this.getTurretControllerIndex());
         if (turretController instanceof Player && !this.vehicleAimController.handles(turretController, VehicleAimChannel.TURRET)) {
            this.adjustTurretAngle();
         } else if (turretController instanceof Mob && !this.vehicleAimController.handles(turretController, VehicleAimChannel.TURRET)) {
            this.turretAutoAimFromUuid(this.getAiTurretTargetUUID(), (LivingEntity)turretController);
         }

         if (turretController == null) {
            this.turretYRotLock = 0.0F;
         }
      }

      if (!this.isFixedWingFlightVehicle() && this.hasPassengerWeaponStation() && !this.isVehicleAimChannelStowed(VehicleAimChannel.PASSENGER_WEAPON)) {
         Entity passengerWeaponStationController = this.getNthEntity(this.getPassengerWeaponStationControllerIndex());
         if ((
               !(passengerWeaponStationController instanceof Player)
                  || this.vehicleAimController.handles(passengerWeaponStationController, VehicleAimChannel.PASSENGER_WEAPON)
            )
            && passengerWeaponStationController != null) {
            if (passengerWeaponStationController instanceof Mob
               && !this.vehicleAimController.handles(passengerWeaponStationController, VehicleAimChannel.PASSENGER_WEAPON)) {
               this.passengerWeaponAutoAimFormUuid(this.getAiPassengerWeaponTargetUUID(), (LivingEntity)passengerWeaponStationController);
            }
         } else {
            this.adjustWeaponControllerAngle();
         }
      }

      int i = 0;

      for (int deltaG = this.data().getDefault().seats().size(); i < deltaG; i++) {
         Entity mob = this.getNthEntity(i);
         if (mob instanceof Mob && this.getGunData(mob) != null && ((Mob)mob).level() instanceof ServerLevel) {
            LivingEntity target = ((Mob)mob).getTarget();
            if (target != null) {
               ((Mob)mob).lookAt((Entity)target, 30.0F, 30.0F);
            }

            boolean var19;
            label181: {
               if (target != null) {
                  Vec3 var10000 = this.getShootDirectionForHud(mob, 1.0F);
                  Vec3 var20 = this.getShootPos(mob, 1.0F).vectorTo(VectorTool.lerpGetEntityBoundingBoxCenter((Entity)target, 1.0F));
                  Intrinsics.checkNotNullExpressionValue(var20, "vectorTo(...)");
                  if (VectorToolKt.angleTo(var10000, var20) < 4.0) {
                     var19 = true;
                     break label181;
                  }
               }

               var19 = false;
            }

            boolean aligned = var19;
            if (this.hasScheduledWeapon((LivingEntity)mob)) {
               this.updateScheduledWeaponTrigger(
                  (LivingEntity)mob, target != null && aligned && this.canShoot((LivingEntity)mob), target != null ? target.getUUID() : null, null
               );
            } else if (target != null && aligned && this.canShoot((LivingEntity)mob)) {
               int rpm = (int)Math.ceil(20.0F / ((float)this.vehicleWeaponRpm((LivingEntity)mob) / 60));
               if (super.tickCount % rpm == 0) {
                  this.vehicleShoot((LivingEntity)mob, target.getUUID(), null);
               }
            }
         }

         if (mob instanceof Player && this.level() instanceof ServerLevel) {
            if (super.tickCount % 20 == 0) {
               GunData gunData = this.getGunData(mob);
               if (gunData != null) {
                  if (GunData.selectedAmmoConsumer$default(gunData, null, 1, null).getType() == AmmoConsumer.AmmoConsumeType.ENERGY) {
                     if (!this.canConsume(gunData.get(GunProp.AMMO_COST_PER_SHOOT).intValue())) {
                        ((Player)mob).displayClientMessage((Component)Component.translatable("tips.superbwarfare.not.enough.energy"), true);
                     }
                  } else if (this.getAmmoCount((LivingEntity)mob) < gunData.get(GunProp.AMMO_COST_PER_SHOOT).intValue()) {
                     ItemStack stack = GunData.selectedAmmoConsumer$default(gunData, null, 1, null).stack();
                     if (!Intrinsics.areEqual(stack, ItemStack.EMPTY) && !InventoryTool.hasCreativeAmmoBox(this) && !gunData.reloading()) {
                        ((Player)mob)
                           .displayClientMessage(
                              (Component)Component.translatable("tips.superbwarfare.need.ammo")
                                 .append((Component)Component.literal("[").append(stack.getHoverName()).append("]").withStyle(ChatFormatting.YELLOW)),
                              true
                           );
                     }
                  }
               }
            }

            int index = this.getSeatIndex(mob);
            SeatInfo seat = this.computed().seats().get(index);
            PlayerVariable var18 = (PlayerVariable)((Player)mob).getCapability(ModCapabilities.PLAYER_VARIABLE, null).resolve().orElse(null);
            if ((var18 != null ? var18.getActiveThermalImaging() : false) && seat.hasThermalImaging) {
               ((Player)mob).addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 5, 0, false, false));
            }

            this.vehicleRadar((Player)mob);
         }
      }

      float deltaT = java.lang.Math.abs(this.getTurretYRot() - this.getTurretYRotO());

      while (this.getTurretYRot() > 180.0F) {
         this.setTurretYRot(this.getTurretYRot() - 360.0F);
         this.setTurretYRotO(this.getTurretYRot() - deltaT);
      }

      while (this.getTurretYRot() <= -180.0F) {
         this.setTurretYRot(this.getTurretYRot() + 360.0F);
         this.setTurretYRotO(deltaT + this.getTurretYRot());
      }

      float deltaG;
      for (deltaG = java.lang.Math.abs(this.gunYRot - this.gunYRotO); this.gunYRot > 180.0F; this.gunYRotO = this.gunYRot - deltaG) {
         this.gunYRot -= 360.0F;
      }

      while (this.gunYRot <= -180.0F) {
         this.gunYRot += 360.0F;
         this.gunYRotO = deltaG + this.gunYRot;
      }

      if (this.decoyReloadCoolDown > 0) {
         int var13 = this.decoyReloadCoolDown;
         this.decoyReloadCoolDown = var13 + -1;
      }
   }

   public final void applyBlastPush(double vx, double vy, double vz, float yawSpin, float pitchSpin, float rollSpin) {
      LivingEntity driver = this.getControllingPassenger();
      if (!this.level().isClientSide && driver instanceof ServerPlayer) {
         MinecraftUtil.sendPacketTo((Player)driver, new VehicleBlastImpulseMessage(this.getId(), (float)vx, (float)vy, (float)vz, yawSpin, pitchSpin, rollSpin));
      } else {
         this.receiveBlastImpulse(vx, vy, vz, yawSpin, pitchSpin, rollSpin);
      }
   }

   public final void receiveBlastImpulse(double vx, double vy, double vz, float yawSpin, float pitchSpin, float rollSpin) {
      if (!Double.isInfinite(vx) && !Double.isNaN(vx) && !Double.isInfinite(vy) && !Double.isNaN(vy) && !Double.isInfinite(vz) && !Double.isNaN(vz)) {
         Vec3 var10001 = this.getDeltaMovement().add(vx, vy, vz);
         Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
         this.setDeltaMovement(var10001);
         this.blastSpinYaw += yawSpin;
         this.blastSpinPitch += pitchSpin;
         this.blastSpinRoll += rollSpin;
         this.setOnGround(false);
         super.hasImpulse = true;
      }
   }

   private final void tickBlastSpin() {
      if (this.blastSpinYaw != 0.0F || this.blastSpinPitch != 0.0F || this.blastSpinRoll != 0.0F) {
         this.setYRot(this.getYRot() + this.blastSpinYaw);
         this.setXRot(RangesKt.coerceIn(this.getXRot() + this.blastSpinPitch, -89.0F, 89.0F));
         this.setZRot(this.roll + this.blastSpinRoll);
         float decay = this.onGround() ? 0.55F : 0.985F;
         this.blastSpinYaw *= decay;
         this.blastSpinPitch = this.blastSpinPitch * (this.onGround() ? 0.3F : 0.97F);
         this.blastSpinRoll = this.blastSpinRoll * (this.onGround() ? 0.3F : 0.97F);
         if (java.lang.Math.abs(this.blastSpinYaw) < 0.02F) {
            this.blastSpinYaw = 0.0F;
         }

         if (java.lang.Math.abs(this.blastSpinPitch) < 0.02F) {
            this.blastSpinPitch = 0.0F;
         }

         if (java.lang.Math.abs(this.blastSpinRoll) < 0.02F) {
            this.blastSpinRoll = 0.0F;
         }
      }
   }

   public final void tickPipelineMovement$superbwarfare() {
      if (!this.level().isClientSide || !this.getFlightStrategyOwnsAttitudeThisTick()) {
         this.tickBlastSpin();
         this.supportEntities();
         this.collisionResponse.tick();
         this.crushEntities();
         if (!this.vehicleFlightController.getMotionIncludesGravityThisTick()) {
            Vec3 var10001 = this.getDeltaMovement().add(0.0, -this.computed().getGravity(), 0.0);
            Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
            this.setDeltaMovement(var10001);
         }

         MoverType var1 = MoverType.SELF;
         Vec3 var10002 = this.getDeltaMovement();
         Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
         this.move(var1, var10002);
         this.collisionResponse.afterMove();
      }
   }

   public final void tickPipelinePostMovement$superbwarfare(@NotNull DefaultVehicleData computed) {
      Intrinsics.checkNotNullParameter(computed, "computed");
      if (super.tickCount % 4 == 0) {
         this.clearArrow();
         this.moveOnDragonTeeth();
         this.collideBlocks();
      }

      this.inventoryEnergyService.chargeFromInventory();
      if (this.level() instanceof ServerLevel) {
         this.updateBackupAmmoCount();
      }

      this.setHornVolume(this.getHornVolume() * 0.5F);
      this.aircraftCountermeasures.tick();
      AircraftRearmManager.tickAircraft(this);
      if (this.hasDecoy() && AircraftCountermeasures.Companion.definition(this) == null) {
         if (this.getVehicleType() != VehicleType.AIRPLANE && this.getVehicleType() != VehicleType.HELICOPTER) {
            this.releaseSmokeDecoy(this.getTurretVector(1.0F));
         } else {
            this.releaseDecoy();
         }
      }

      List terrainCompat = this.computed().getTerrainCompat();
      if (!this.isFixedWingFlightVehicle()
         && !terrainCompat.isEmpty()
         && (this.getVehicleType() != VehicleType.AIRPLANE && this.getVehicleType() != VehicleType.HELICOPTER || !this.isWreck())) {
         this.terrainCompact(terrainCompat);
      }

      if (this.leftTrack < 0.0F) {
         this.leftTrackO = this.getTrackAnimationLength();
         this.leftTrack = this.getTrackAnimationLength();
      }

      if (this.leftTrack > this.getTrackAnimationLength()) {
         this.leftTrackO = 0.0F;
         this.leftTrack = 0.0F;
      }

      if (this.rightTrack < 0.0F) {
         this.rightTrackO = this.getTrackAnimationLength();
         this.rightTrack = this.getTrackAnimationLength();
      }

      if (this.rightTrack > this.getTrackAnimationLength()) {
         this.rightTrackO = 0.0F;
         this.rightTrack = 0.0F;
      }

      if (this.getTurretBurnTimer() > 0) {
         int var3 = this.getTurretBurnTimer();
         this.setTurretBurnTimer(var3 + -1);
      }

      if (this.level().isClientSide) {
         this.absoluteSpeedLerp = Mth.lerp(0.2, this.absoluteSpeedLerp, this.positionO.vectorTo(this.position()).length());
         this.absoluteSpeed = this.absoluteSpeedLerp;
      }
   }

   public final void tickPipelinePoseDamageAndChunk$superbwarfare(@NotNull DefaultVehicleData computed) {
      Intrinsics.checkNotNullParameter(computed, "computed");
      Vec3 previousMotion = this.prevMotion;
      if (previousMotion != null) {
         Vec3 motion = this.getDeltaMovement();
         VehiclePoseProvider poseProvider = this.resolveVehiclePoseProvider();
         if (this.getFlightStrategyOwnsAttitudeThisTick()) {
            this.resetLegacyInertiaState();
         } else if (poseProvider == null || poseProvider.usesLegacyBasePose() && !this.level().isClientSide) {
            Vec3 acceleration = motion.subtract(previousMotion);
            if (acceleration.length() > 0.02) {
               acceleration = acceleration.normalize().scale(0.02);
            }

            float yaw = this.getYRot();
            float sinYaw = Mth.sin(yaw * (float) (java.lang.Math.PI / 180.0));
            float cosYaw = Mth.cos(yaw * (float) (java.lang.Math.PI / 180.0));
            Vec3 forward = new Vec3(-sinYaw, 0.0, cosYaw);
            Vec3 right = new Vec3(-cosYaw, 0.0, -sinYaw);
            double accelForward = acceleration.multiply(1.0, 0.0, 1.0).dot(forward);
            double accelRight = acceleration.multiply(1.0, 0.0, 1.0).dot(right);
            float targetPitch = (float)(10 * accelForward);
            float omegaP = (float) (java.lang.Math.PI * 4);
            float zetaP = 0.6F;
            float angularAccelP = omegaP * omegaP * (targetPitch - this.pitchAngle) - 2 * zetaP * omegaP * this.pitchVelocity;
            this.pitchVelocity += angularAccelP * 0.05F;
            this.pitchAngle = this.pitchAngle + this.pitchVelocity * 0.05F;
            float targetRoll = (float)(15 * accelRight);
            float omegaR = (float) (java.lang.Math.PI * 4);
            float zetaR = 0.6F;
            float angularAccelR = omegaR * omegaR * (targetRoll - this.rollAngle) - 2 * zetaR * omegaR * this.rollVelocity;
            this.rollVelocity += angularAccelR * 0.05F;
            this.rollAngle = this.rollAngle + this.rollVelocity * 0.05F;
            this.setXRot(this.getXRot() - this.pitchAngle * this.computed().getInertiaRotateRate());
            this.setRoll(this.roll - this.rollAngle * this.computed().getInertiaRotateRate());
         } else if (poseProvider.usesLegacyBasePose()) {
            this.resetLegacyInertiaState();
         } else {
            this.resetLegacyInertiaPose();
         }

         this.prevMotion = motion;
      }

      this.updateVehiclePoseLifecycle();
      if (!this.level().isClientSide && this.getVehicleType() == VehicleType.HELICOPTER && super.tickCount % 20 == 0) {
         Level var10000 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         if (EliteDiagnostics.isEnabled(var10000)) {
            Entity var26 = this;
            Object[] var23 = new Object[]{
               "yaw",
               this.getYRot(),
               "pitch",
               this.getXRot(),
               "roll",
               this.roll,
               "yaw_step",
               VehicleFlightAttitude.INSTANCE.wrap(this.getYRot() - super.yRotO),
               "pitch_step",
               VehicleFlightAttitude.INSTANCE.wrap(this.getXRot() - super.xRotO),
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
            };
            Entity var10005 = this.getFirstPassenger();
            var23[21] = var10005 != null ? var10005.getUUID() : null;
            EliteDiagnostics.record(var26, "helicopter_attitude", "SAMPLE", var23);
         }
      }

      this.lowHealthWarning();
      if (!this.enableAABB()) {
         if (!this.isWreck()) {
            this.handlePartDamaged(this);
         }

         this.handlePartHealth();
         this.updateOBB();
         this.setBoundingBox(this.makeBoundingBox());
      }

      if (this.level() instanceof ServerLevel && (Boolean)VehicleConfig.VEHICLE_CHUNK_LOADING.get() && this.computed().getKeepChunkLoaded()) {
         VehicleChunkTicketPolicy var27 = VehicleChunkTicketPolicy.INSTANCE;
         Level var10001 = this.level();
         Intrinsics.checkNotNull(var10001, "null cannot be cast to non-null type net.minecraft.server.level.ServerLevel");
         ServerLevel var28 = (ServerLevel)var10001;
         ChunkPos var10002 = this.chunkPosition();
         Intrinsics.checkNotNullExpressionValue(var10002, "chunkPosition(...)");
         VehicleChunkTicketPolicy.Coverage coverage = var27.coverage(var28, var10002);
         if (coverage == VehicleChunkTicketPolicy.Coverage.PLAYER_TICKING) {
            NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "chunk_ticket.player_covered", 0, 0, 0, 0, 0L, 62, null);
         } else if (FarVehicleSimulationPolicy.INSTANCE.shouldRenewSimulationTicket(this)) {
            if (this.isFixedWingFlightVehicle() && !this.onGround()) {
               Vec3 ahead = this.getDeltaMovement().normalize();
               Vec3 var31 = this.position();
               Intrinsics.checkNotNullExpressionValue(var31, "position(...)");
               this.keepChunkLoaded(var31, 2);
               Vec3 var32 = this.position().add(ahead.scale(16.0));
               Intrinsics.checkNotNullExpressionValue(var32, "add(...)");
               this.keepChunkLoaded(var32, 2);
               Vec3 var33 = this.position().add(ahead.scale(32.0));
               Intrinsics.checkNotNullExpressionValue(var33, "add(...)");
               this.keepChunkLoaded(var33, 2);
            } else {
               Vec3 var29 = this.position();
               Intrinsics.checkNotNullExpressionValue(var29, "position(...)");
               this.keepChunkLoaded(var29);
               Vec3 var30 = this.position().add(this.getDeltaMovement().normalize().scale(16.0));
               Intrinsics.checkNotNullExpressionValue(var30, "add(...)");
               this.keepChunkLoaded(var30);
            }
         } else {
            NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "chunk_ticket.parked_aircraft_idle", 0, 0, 0, 0, 0L, 62, null);
         }
      }
   }

   public final void tickPipelineAimAndWeapons$superbwarfare() {
      if (this.level() instanceof ServerLevel) {
         this.vehicleAimController.tickServer();
         this.vehicleAimController.serverHullBasisAfterServo$superbwarfare();
         this.weaponScheduler.tick();
      }
   }

   public final void tickPipelineRecoil$superbwarfare() {
      if (this.getCannonRecoilTime() > 0) {
         this.setCannonRecoilTime(this.getCannonRecoilTime() - 1);
      }

      this.recoilShake = Mth.abs(this.getCannonRecoilForce())
         * 7.0E-7
         * java.lang.Math.pow(this.getCannonRecoilTime(), 4.0)
         * java.lang.Math.sin((java.lang.Math.PI / 5) * (this.getCannonRecoilTime() - 2.5));
      this.setCannonRecoilForce(this.getCannonRecoilForce() * 0.93F);
   }

   private final void tickClientSounds(DefaultVehicleData computed) {
      boolean authoredAudio = authoredEngineAudio.test(this);
      boolean engineRunning = this.engineRunning() && !authoredAudio;
      if (engineRunning) {
         switch (computed.getEngineSoundMode()) {
            case NATIVE:
               playEngineSound.accept(this);
            case CUSTOM:
            case OFF:
               if (computed.getEngineType() == EngineType.TRACK && computed.getTrackSoundMode() == VehicleLoopSoundMode.NATIVE) {
                  playTrackSound.accept(this);
               }
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }

      if (this.engineRunning() && this.isInWater()) {
         playSwimSound.accept(this);
      }

      if (engineRunning) {
         if (computed.getEngineSoundMode() == VehicleLoopSoundMode.CUSTOM) {
            tickCustomLoopSound.accept(this, VehicleLoopSoundChannel.ENGINE);
         }

         if (computed.getEngineType() == EngineType.TRACK && computed.getTrackSoundMode() == VehicleLoopSoundMode.CUSTOM) {
            tickCustomLoopSound.accept(this, VehicleLoopSoundChannel.TRACK);
         }
      }

      if (!this.getWasHornWorking() && this.hornWorking()) {
         playHornSound.accept(this);
      }

      EngineInfo firing = this.engineInfo;
      EngineInfo.Aircraft aircraft = firing instanceof EngineInfo.Aircraft ? (EngineInfo.Aircraft)firing : null;
      if (!this.getWasStuka() && this.stuka() && (aircraft != null ? aircraft.getHasStukaSound() : false)) {
         playStukaSound.accept(this);
      }

      if (!this.getWasHeliCrash() && this.heliCrash()) {
         playHeliCrashSound.accept(this);
      }

      if (!this.getWasVehicleSkip() && this.vehicleSkip()) {
         playVehicleSkipSound.accept(this);
      }

      boolean firingx = this.isFiring();
      if (playFireSound != null && !this.getWasFiring() && firingx) {
         Consumer var10000 = playFireSound;
         Intrinsics.checkNotNull(playFireSound);
         var10000.accept(this);
      }

      this.setWasFiring(firingx);
   }

   public final void keepChunkLoaded(@NotNull Vec3 position) {
      Intrinsics.checkNotNullParameter(position, "position");
      this.keepChunkLoaded(position, 3);
   }

   public final void keepChunkLoaded(@NotNull Vec3 position, int distance) {
      Intrinsics.checkNotNullParameter(position, "position");
      ChunkPos chunkPos = new ChunkPos(BlockPos.containing((Position)position));
      NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "chunk_ticket.vehicle_refresh", 0, 0, 0, 0, 0L, 62, null);
      Level var10000 = this.level();
      Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type net.minecraft.server.level.ServerLevel");
      ((ServerLevel)var10000).getChunkSource().addRegionTicket(TicketType.POST_TELEPORT, chunkPos, distance, this.getId());
   }

   public final void vehicleRadar(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      if ((Boolean)MiscConfig.SYNC_ENTITY_OVER_RANGE.get()) {
         MinecraftServer var10000 = this.level().getServer();
         if (var10000 != null) {
            int var16 = var10000.getTickCount();
            Object var10001 = MiscConfig.SYNC_ENTITY_INTERVAL.get();
            Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
            if (var16 % ((Number)var10001).intValue() == 0) {
               GunData var17 = this.getGunData((Entity)player);
               if (var17 != null) {
                  GunData data = var17;
                  SeekWeaponInfo var18 = data.get(GunProp.SEEK_WEAPON_INFO);
                  if (var18 != null) {
                     SeekWeaponInfo seekWeaponInfo = var18;
                     Level level = this.level();
                     if (level instanceof ServerLevel) {
                        double seekRange = seekWeaponInfo.getSeekRange();
                        double minTargetHeight = seekWeaponInfo.getMinTargetHeight();
                        double maxTargetHeight = seekWeaponInfo.getMaxTargetHeight();
                        long scanStarted = NetworkTelemetry.INSTANCE.isEnabled() ? System.nanoTime() : 0L;
                        IntRef candidates = new IntRef();
                        IntRef losChecks = new IntRef();
                        Iterable var19 = ((ServerLevel)level).getAllEntities();
                        Intrinsics.checkNotNullExpressionValue(var19, "getAllEntities(...)");
                        List hostileList = SequencesKt.toList(SequencesKt.mapNotNull(CollectionsKt.asSequence(var19), _a0 -> VehicleEntity.vehicleRadar$lambda$62(candidates, this, seekRange, minTargetHeight, maxTargetHeight, player, losChecks, (Entity)_a0)));
                        ResourceLocation var10003 = ((ServerLevel)level).dimension().location();
                        Intrinsics.checkNotNullExpressionValue(var10003, "location(...)");
                        MinecraftUtil.sendPacketTo(player, new EntitySyncMessage(var10003, hostileList, false));
                        NetworkTelemetry.INSTANCE
                           .recordSystemWork(
                              "contact.vehicle_radar",
                              candidates.element,
                              1,
                              hostileList.size(),
                              losChecks.element,
                              scanStarted == 0L ? 0L : System.nanoTime() - scanStarted
                           );
                     }
                  }
               }
            }
         }
      }
   }

   public boolean canFreeze() {
      return false;
   }

   public void updateOBB() {
      HashMap transforms = new HashMap(8);
      Iterable $this$forEach$iv = this.obb;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         OBBInfo obbInfo = (OBBInfo)element$iv;
         int $i$a$_forEach_VehicleEntity$updateOBB$1 = 0;
         Map obb = transforms;
         Object key$iv = obbInfo.getTransform();
         int $i$f$getOrPut = 0;
         Object value$iv = obb.get(key$iv);
         Object var10000;
         if (value$iv == null) {
            int $i$a$_getOrPut_VehicleEntity$updateOBB$1$transform$1 = 0;
            Object answer$iv = this.getTransformFromString(obbInfo.getTransform());
            obb.put(key$iv, answer$iv);
            var10000 = answer$iv;
         } else {
            var10000 = value$iv;
         }

         Matrix4d transform = (Matrix4d)var10000;
         OBB obbx = obbInfo.getOBB();
         key$iv = this.transformPosition(transform, obbInfo.getPosition().x, obbInfo.getPosition().y, obbInfo.getPosition().z);
         if (this.hasTurret()
            && this.getSympatheticDetonated()
            && (
               StringsKt.equals(obbInfo.getTransform(), "Turret", false)
                  || StringsKt.equals(obbInfo.getTransform(), "Barrel", false)
            )) {
            obbx.setExtents(new Vector3d(0.0, 0.0, 0.0));
         }

         obbx.center.set((Vector3dc)VectorToolKt.toVector3d(new Vec3(((Vector4d)key$iv).x, ((Vector4d)key$iv).y, ((Vector4d)key$iv).z)));
         if (this.resolveVehiclePoseProvider() != null) {
            obbx.updateRotation(transform.getNormalizedRotation(new Quaterniond()));
         } else {
            obbx.updateRotation(
               this.isFixedWingFlightVehicle() ? this.getRotationFromString(obbInfo.getRotation(), 1.0F) : this.getRotationFromString(obbInfo.getRotation())
            );
         }
      }

      ProjectileObbTargets.INSTANCE.updated(this);
   }

   private final void resetLegacyInertiaState() {
      this.pitchAngle = 0.0F;
      this.prevPitchAngle = 0.0F;
      this.pitchVelocity = 0.0F;
      this.rollAngle = 0.0F;
      this.prevRollAngle = 0.0F;
      this.rollVelocity = 0.0F;
   }

   private final void resetLegacyInertiaPose() {
      this.resetLegacyInertiaState();
      this.setXRot(0.0F);
      super.xRotO = 0.0F;
      this.setRoll(0.0F);
      this.prevRoll = 0.0F;
   }

   @Nullable
   public final SoundEvent getShootSoundInstance() {
      GunData gunData = this.getGunData(0);
      if (gunData != null) {
         SoundEvent instance = gunData.get(GunProp.SOUND_INFO).getFireSoundInstances();
         return instance != null ? instance : SoundEvents.EMPTY;
      } else {
         return this.getShootSoundInstance("Main");
      }
   }

   @NotNull
   public final SoundEvent getShootSoundInstance(@NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      GunData var10000 = this.getGunData(weaponName);
      if (var10000 == null) {
         SoundEvent var4 = SoundEvents.EMPTY;
         Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
         return var4;
      } else {
         GunData gunData = var10000;
         SoundEvent var3 = gunData.get(GunProp.SOUND_INFO).getFireSoundInstances();
         if (var3 == null) {
            var3 = SoundEvents.EMPTY;
            Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
         }

         return var3;
      }
   }

   public final boolean isFiring() {
      GunData var10000 = this.getGunData(0);
      if (var10000 == null) {
         return false;
      } else {
         GunData gunData = var10000;
         return gunData.shootTimer.get() <= 0 ? false : gunData.get(GunProp.SOUND_INFO).getFireSoundInstances() != null;
      }
   }

   public final float shootingVolume() {
      GunData gunData = this.getGunData(0);
      return gunData != null ? gunData.shootTimer.get() * 0.25F : 0.0F;
   }

   public final float shootingPitch() {
      GunData gunData = this.getGunData(0);
      return gunData != null ? (float)(0.98F + gunData.shootTimer.get() * 0.01F - (gunData.heat.get() > 80.0 ? (gunData.heat.get() - 80) * 0.01 : 0.0)) : 1.0F;
   }

   protected final void updateBackupAmmoCount() {
      Map live = this.getGunDataMap();
      if (!live.isEmpty()) {
         Entity supplier = this.getAmmoSupplier();
         boolean creative = supplier instanceof Player && ((Player)supplier).isCreative() || InventoryTool.hasCreativeAmmoBox(supplier);

         for (Entry var5 : (java.util.Set<Entry>)(java.util.Set)live.entrySet()) {
            String name = (String)var5.getKey();
            GunData currentData = (GunData)var5.getValue();
            int count = creative ? Integer.MAX_VALUE : currentData.countBackupAmmoWithoutCreative(supplier);
            if (currentData.backupAmmoCount.get() != count) {
               this.modifyGunData(name, _a0 -> VehicleEntity.updateBackupAmmoCount$lambda$65(count, _a0));
            }
         }
      }
   }

   @NotNull
   public Entity getAmmoSupplier() {
      return this;
   }

   @Nullable
   public final VehicleModuleDefinition getVehicleModuleDefinition(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return this.vehicleModuleStateService.getDefinition(id);
   }

   @Nullable
   public final VehicleModuleState getVehicleModuleState(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return this.vehicleModuleStateService.getState(id);
   }

   @NotNull
   public final List<VehicleModuleState> getVehicleModuleStates() {
      return this.vehicleModuleStateService.getStates();
   }

   @Nullable
   public final VehicleModuleState damageVehicleModule(@NotNull ResourceLocation id, double damage) {
      Intrinsics.checkNotNullParameter(id, "id");
      return this.vehicleModuleStateService.damage(id, damage);
   }

   @Nullable
   public final VehicleModuleState setVehicleModuleHealth(@NotNull ResourceLocation id, double health) {
      Intrinsics.checkNotNullParameter(id, "id");
      return this.vehicleModuleStateService.setHealth(id, health);
   }

   @Nullable
   public final VehicleModuleState setVehicleModuleState(@NotNull ResourceLocation id, double health, boolean destroyed) {
      Intrinsics.checkNotNullParameter(id, "id");
      return AircraftDamageSections.writeModuleState(
         this,
         id,
         health,
         destroyed,
         (Function3<? super ResourceLocation, ? super Double, ? super Boolean, VehicleModuleState>)(
            new Function3<ResourceLocation, Double, Boolean, VehicleModuleState>() {
               public final VehicleModuleState invoke(ResourceLocation p0, double p1, boolean p2) {
                  Intrinsics.checkNotNullParameter(p0, "p0");
                  return ((VehicleModuleStateService)(this.vehicleModuleStateService)).setState(p0, p1, p2);
               }

            }
         )
      );
   }

   public final void handlePartDamaged(@NotNull OBBEntity obbEntity) {
      Intrinsics.checkNotNullParameter(obbEntity, "obbEntity");

      for (OBB obb : obbEntity.getOBBs()) {
         Vec3 pos = VectorToolKt.toVec3(obb.center);
         switch (obb.part) {
            case TURRET:
               if (this.getTurretDamaged()) {
                  this.onTurretDamaged(pos);
               }
               break;
            case WHEEL_LEFT:
               if (this.getLeftWheelDamaged()) {
                  this.onLeftWheelDamaged(pos);
               }
               break;
            case WHEEL_RIGHT:
               if (this.getRightWheelDamaged()) {
                  this.onRightWheelDamaged(pos);
               }
               break;
            case MAIN_ENGINE:
               if (this.getMainEngineDamaged()) {
                  this.onEngine1Damaged(pos);
               }
               break;
            case SUB_ENGINE:
               if (this.getSubEngineDamaged()) {
                  this.onEngine2Damaged(pos);
               }
         }
      }
   }

   public final void handlePartHealth() {
      VehicleRepairPolicy policy = VehicleRepairPolicies.resolve(this);
      boolean criticalHull = this.getHealth() < 0.05 * this.getMaxHealth();
      switch (policy.getCriticalPartFailureMode()) {
         case LEGACY_VEHICLE_TYPE:
            if (this.hasTurret()
               && (this.getVehicleType() == VehicleType.AA || this.getVehicleType() == VehicleType.APC || this.getVehicleType() == VehicleType.TANK)
               && criticalHull) {
               this.setTurretHealth(0.0F);
               this.setMainEngineHealth(0.0F);
               this.setSubEngineHealth(0.0F);
            }

            if ((this.getVehicleType() == VehicleType.HELICOPTER || this.getVehicleType() == VehicleType.AIRPLANE) && criticalHull) {
               this.setMainEngineHealth(0.0F);
               this.setSubEngineHealth(0.0F);
            }
            break;
         case TURRET_AND_ENGINES:
            if (criticalHull) {
               if (this.hasTurret()) {
                  this.setTurretHealth(0.0F);
               }

               this.setMainEngineHealth(0.0F);
               this.setSubEngineHealth(0.0F);
            }
         case NONE:
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }

      boolean recoverDamaged = policy.getDamagedRecoveryMode() == VehicleDamagedRecoveryMode.HEALTH_THRESHOLD;
      float recoveryThreshold = policy.getDamagedRecoveryThreshold();
      if (this.getTurretHealth() <= 0.0F) {
         this.setTurretDamaged(true);
      } else if (recoverDamaged && this.getTurretHealth() > recoveryThreshold * this.getTurretMaxHealth()) {
         this.setTurretDamaged(false);
      }

      if (this.getLeftWheelHealth() <= 0.0F) {
         this.setLeftWheelDamaged(true);
      } else if (recoverDamaged && this.getLeftWheelHealth() > recoveryThreshold * this.getWheelMaxHealth()) {
         this.setLeftWheelDamaged(false);
      }

      if (this.getRightWheelHealth() <= 0.0F) {
         this.setRightWheelDamaged(true);
      } else if (recoverDamaged && this.getRightWheelHealth() > recoveryThreshold * this.getWheelMaxHealth()) {
         this.setRightWheelDamaged(false);
      }

      if (this.getMainEngineHealth() <= 0.0F) {
         this.setMainEngineDamaged(true);
      } else if (recoverDamaged && this.getMainEngineHealth() > recoveryThreshold * this.getEngineMaxHealth()) {
         this.setMainEngineDamaged(false);
      }

      if (this.getSubEngineHealth() <= 0.0F) {
         this.setSubEngineDamaged(true);
      } else if (recoverDamaged && this.getSubEngineHealth() > recoveryThreshold * this.getEngineMaxHealth()) {
         this.setSubEngineDamaged(false);
      }

      float passiveRepairFraction = policy.getPassiveModuleRepairFractionPerTick();
      if (!this.isWreck() && passiveRepairFraction > 0.0F) {
         this.setTurretHealth(Math.min(this.getTurretHealth() + passiveRepairFraction * this.getTurretMaxHealth(), this.getTurretMaxHealth()));
         this.setLeftWheelHealth(Math.min(this.getLeftWheelHealth() + passiveRepairFraction * this.getWheelMaxHealth(), this.getWheelMaxHealth()));
         this.setRightWheelHealth(Math.min(this.getRightWheelHealth() + passiveRepairFraction * this.getWheelMaxHealth(), this.getWheelMaxHealth()));
         this.setMainEngineHealth(Math.min(this.getMainEngineHealth() + passiveRepairFraction * this.getEngineMaxHealth(), this.getEngineMaxHealth()));
         this.setSubEngineHealth(Math.min(this.getSubEngineHealth() + passiveRepairFraction * this.getEngineMaxHealth(), this.getEngineMaxHealth()));
      }
   }

   public final void addRandomParticle(
      @NotNull ParticleOptions particleOptions, @NotNull Vec3 pos, float randomPos, @NotNull Level level, float speed, int count
   ) {
      Intrinsics.checkNotNullParameter(particleOptions, "particleOptions");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(level, "level");

      for (int var7 = 0; var7 < count; var7++) {
         int $i$a$_repeat_VehicleEntity$addRandomParticle$1 = 0;
         float randomX = 2 * (super.random.nextFloat() - 0.5F);
         float randomY = 2 * (super.random.nextFloat() - 0.5F);
         float randomZ = 2 * (super.random.nextFloat() - 0.5F);
         level.addParticle(
            particleOptions,
            pos.x + randomPos * randomX,
            pos.y + randomPos * randomY,
            pos.z + randomPos * randomZ,
            randomX * speed,
            randomY * speed,
            randomZ * speed
         );
      }
   }

   public final void addRandomParticle(
      @NotNull ParticleOptions particleOptions, @NotNull Vec3 pos, float randomPos, @NotNull Level level, int count, @NotNull Vec3 vec3
   ) {
      Intrinsics.checkNotNullParameter(particleOptions, "particleOptions");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(vec3, "vec3");

      for (int var7 = 0; var7 < count; var7++) {
         int $i$a$_repeat_VehicleEntity$addRandomParticle$2 = 0;
         float randomX = 2 * (super.random.nextFloat() - 0.5F);
         float randomY = 2 * (super.random.nextFloat() - 0.5F);
         float randomZ = 2 * (super.random.nextFloat() - 0.5F);
         level.addParticle(particleOptions, pos.x + randomPos * randomX, pos.y + randomPos * randomY, pos.z + randomPos * randomZ, vec3.x, vec3.y, vec3.z);
      }
   }

   public final void defaultPartDamageEffect(@NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      if (this.level().isClientSide) {
         Object var10001 = ModParticleTypes.FIRE_STAR.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         var10001 = (ParticleOptions)var10001;
         Level var10004 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.0F, var10004, 0.25F, 1);
         var10001 = ParticleTypes.LARGE_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.LARGE_SMOKE, "LARGE_SMOKE");
         var10001 = (ParticleOptions)var10001;
         var10004 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.5F, var10004, 0.001F, 1);
      }
   }

   public final void onTurretDamaged(@NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      this.defaultPartDamageEffect(pos);
   }

   public final void onLeftWheelDamaged(@NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      this.defaultPartDamageEffect(pos);
   }

   public final void onRightWheelDamaged(@NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      this.defaultPartDamageEffect(pos);
   }

   public void onEngine1Damaged(@NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      this.defaultPartDamageEffect(pos);
   }

   public void onEngine2Damaged(@NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      this.defaultPartDamageEffect(pos);
   }

   public final void clearArrow() {
      if (super.tickCount % 5 == 0) {
         List $this$forEach$iv = this.level().getEntities(this, this.getBoundingBox().inflate(0.0, 0.5, 0.0), _a0 -> VehicleEntity.clearArrow$lambda$68((Entity)_a0));
         Intrinsics.checkNotNullExpressionValue($this$forEach$iv, "getEntities(...)");
         Iterable var7 = $this$forEach$iv;
         int $i$f$forEach = 0;

         for (Object element$iv : var7) {
            Entity obj = (Entity)element$iv;
            int $i$a$_forEach_VehicleEntity$clearArrow$2 = 0;
            obj.discard();
         }
      }
   }

   public final void lowHealthWarning() {
      if (!this.isWreck()) {
         if (this.data().compute().getHasLowHealthWarning()) {
            if (this.getHealth() <= 0.4 * this.getMaxHealth()) {
               SimpleParticleType var10001 = ParticleTypes.LARGE_SMOKE;
               Intrinsics.checkNotNullExpressionValue(ParticleTypes.LARGE_SMOKE, "LARGE_SMOKE");
               ParticleOptions var5 = (ParticleOptions)var10001;
               Vec3 var10002 = this.lowHealthSmokeOrigin(0.7F);
               float var10003 = this.lowHealthSmokeSpread(0.35F);
               Level var10004 = this.level();
               Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
               this.addRandomParticle(var5, var10002, var10003, var10004, 0.01F, 1);
            }

            if (this.getHealth() <= 0.25 * this.getMaxHealth()) {
               this.playLowHealthParticle();
            }

            if (this.getHealth() <= 0.15 * this.getMaxHealth()) {
               this.playLowHealthParticle();
            }

            if (this.getHealth() <= 0.1 * this.getMaxHealth()) {
               float random = 2 * (super.random.nextFloat() - 0.5F);
               if (this.level().isClientSide) {
                  SimpleParticleType var6 = ParticleTypes.LARGE_SMOKE;
                  Intrinsics.checkNotNullExpressionValue(ParticleTypes.LARGE_SMOKE, "LARGE_SMOKE");
                  ParticleOptions var7 = (ParticleOptions)var6;
                  Vec3 var14 = this.lowHealthSmokeOrigin(0.7F);
                  float var20 = this.lowHealthSmokeSpread(0.35F);
                  Level var25 = this.level();
                  Intrinsics.checkNotNullExpressionValue(var25, "level(...)");
                  this.addRandomParticle(var7, var14, var20, var25, 0.01F, 2);
                  var6 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
                  Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
                  ParticleOptions var9 = (ParticleOptions)var6;
                  var14 = this.lowHealthSmokeOrigin(0.7F);
                  var20 = this.lowHealthSmokeSpread(0.35F);
                  var25 = this.level();
                  Intrinsics.checkNotNullExpressionValue(var25, "level(...)");
                  this.addRandomParticle(var9, var14, var20, var25, 0.01F, 2);
                  ParticleOptions var10 = new CustomCloudOption(1.0F, 0.1F, 0.0F, (int)(240 + 40 * random), 2.5F + 0.5F * random, -0.07F, true, true);
                  var14 = this.lowHealthSmokeOrigin(0.85F);
                  var20 = this.lowHealthSmokeSpread(0.35F);
                  var25 = this.level();
                  Intrinsics.checkNotNullExpressionValue(var25, "level(...)");
                  this.addRandomParticle(var10, var14, var20, var25, 0.01F, 1);
                  ParticleOptions var11 = new CustomCloudOption(1.0F, 0.35F, 0.0F, (int)(80 + 40 * random), 1.5F + 0.5F * random, -0.07F, false, true);
                  var14 = this.lowHealthSmokeOrigin(0.85F);
                  var20 = this.lowHealthSmokeSpread(0.3F);
                  var25 = this.level();
                  Intrinsics.checkNotNullExpressionValue(var25, "level(...)");
                  this.addRandomParticle(var11, var14, var20, var25, 0.01F, 1);
               }

               if (this.computed().getDestroyInfo().getSympatheticDetonation()
                  && this.getHealth() < 0.05 * this.getMaxHealth()
                  && this.hasTurret()
                  && (this.getVehicleType() == VehicleType.AA || this.getVehicleType() == VehicleType.APC || this.getVehicleType() == VehicleType.TANK)
                  && !this.getSympatheticDetonated()
                  && !this.getTurretBurned()) {
                  this.setTurretBurned(true);
                  this.setTurretBurnTimer(400);
               }

               if (this.getTurretBurnTimer() > 0 && !this.getSympatheticDetonated() && this.getHealth() < 0.05 * this.getMaxHealth()) {
                  if (this.level().isClientSide) {
                     Vec3 pos = this.turretBurnEffectPos();
                     Vec3 dir = this.getUpVec(1.0F);
                     int var10000 = (int)(12 + 10 * random);
                     double var12 = 0.05 * random;
                     Level var18 = this.level();
                     Intrinsics.checkNotNullExpressionValue(var18, "level(...)");
                     ParticleTool.spawnDirectionalParticles(
                        var10000, var12, var18, new CannonMuzzleFlareOption(1.0F, 0.97F, 0.97F, 4, 0.5F, 1, 0.3F), dir, pos, 4.5 + random
                     );
                     var10000 = (int)(4 + 4 * random);
                     var12 = 0.8 * random;
                     var18 = this.level();
                     Intrinsics.checkNotNullExpressionValue(var18, "level(...)");
                     SimpleParticleType var24 = ParticleTypes.FLAME;
                     Intrinsics.checkNotNullExpressionValue(ParticleTypes.FLAME, "FLAME");
                     ParticleTool.spawnDirectionalParticles(var10000, var12, var18, (ParticleOptions)var24, dir, pos, 0.4 + random);
                  }

                  if (this.getTurretBurnTimer() == 400) {
                     this.level()
                        .playSound(null, this.getOnPos(), (SoundEvent)ModSounds.TURRET_BURN_START.get(), SoundSource.BLOCKS, 4.0F, 1.0F + 0.05F * random);
                  }

                  if (this.getTurretBurnTimer() % 5 == 0) {
                     this.level().playSound(null, this.getOnPos(), (SoundEvent)ModSounds.TURRET_BURN.get(), SoundSource.BLOCKS, 1.5F, 1.0F + 0.05F * random);
                  }
               }

               if (this.getHealth() > 0.05 * this.getMaxHealth()) {
                  this.setTurretBurned(false);
                  this.setTurretBurnTimer(0);
               }

               if (super.tickCount % 15 == 0) {
                  this.level().playSound(null, this.getOnPos(), SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 1.0F, 1.0F);
               }
            }
         }
      }
   }

   @Nullable
   public final Vec3 turretBurnEffectPos() {
      Vec3 pos = this.getTurretPos();
      Vector4d var10000;
      if (pos != null) {
         int $i$a$_let_VehicleEntity$turretBurnEffectPos$worldPosition$1 = 0;
         var10000 = this.transformPosition(this.getVehicleTransform(1.0F), pos.x, pos.y, pos.z);
      } else {
         var10000 = null;
      }

      Vector4d worldPosition = var10000;
      Vec3 var6;
      if (worldPosition != null) {
         int $i$a$_let_VehicleEntity$turretBurnEffectPos$1 = 0;
         var6 = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
      } else {
         var6 = null;
      }

      return var6;
   }

   public final void playLowHealthParticle() {
      if (this.level().isClientSide) {
         SimpleParticleType var10001 = ParticleTypes.LARGE_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.LARGE_SMOKE, "LARGE_SMOKE");
         ParticleOptions var1 = (ParticleOptions)var10001;
         Vec3 var10002 = this.lowHealthSmokeOrigin(0.7F);
         float var10003 = this.lowHealthSmokeSpread(0.35F);
         Level var10004 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         this.addRandomParticle(var1, var10002, var10003, var10004, 0.01F, 1);
         var10001 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
         ParticleOptions var3 = (ParticleOptions)var10001;
         var10002 = this.lowHealthSmokeOrigin(0.7F);
         var10003 = this.lowHealthSmokeSpread(0.35F);
         var10004 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         this.addRandomParticle(var3, var10002, var10003, var10004, 0.01F, 1);
      }
   }

   private final Vec3 lowHealthSmokeOrigin(float heightFactor) {
      if (this.getVehicleType() == VehicleType.AIRPLANE || this.getVehicleType() == VehicleType.HELICOPTER) {
         Vec3 var10000 = this.airframePoint();
         if (var10000 != null) {
            Vec3 it = var10000;
            int $i$a$_let_VehicleEntity$lowHealthSmokeOrigin$1 = 0;
            return it;
         }
      }

      return new Vec3(this.getX(), this.getY() + heightFactor * this.getBbHeight(), this.getZ());
   }

   private final float lowHealthSmokeSpread(float widthFactor) {
      return this.getVehicleType() != VehicleType.AIRPLANE && this.getVehicleType() != VehicleType.HELICOPTER ? widthFactor * this.getBbWidth() : 0.15F;
   }

   private final Vec3 airframePoint() {
      List boxes = this.getOBBs();
      if (boxes.isEmpty()) {
         return null;
      } else {
         double total = 0.0;

         for (OBB box : boxes) {
            total += box.extents().x * box.extents().y * box.extents().z;
         }

         double pick = super.random.nextDouble() * total;
         OBB chosen = (OBB)boxes.get(0);

         for (OBB box : boxes) {
            pick -= box.extents().x * box.extents().y * box.extents().z;
            if (pick <= 0.0) {
               chosen = box;
               break;
            }
         }

         Vector3d local = new Vector3d(
            chosen.extents().x * 1.4 * (super.random.nextDouble() - 0.5),
            chosen.extents().y * 1.4 * (super.random.nextDouble() - 0.5),
            chosen.extents().z * 1.4 * (super.random.nextDouble() - 0.5)
         );
         chosen.rotation().transform(local);
         return new Vec3(chosen.center.x + local.x, chosen.center.y + local.y, chosen.center.z + local.z);
      }
   }

   public final void adjustTurretAngle() {
      VehicleWeaponUtils.adjustTurretAngle(this);
   }

   public final int getSelectedWeapon(int seatIndex) {
      return this.vehicleWeaponRuntime.selectedWeaponIndex(seatIndex);
   }

   @Nullable
   public final VehicleWeaponGuidanceContext captureVehicleWeaponGuidanceContext(
      @Nullable LivingEntity controller, @NotNull String weaponName, @NotNull GunData data
   ) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      Intrinsics.checkNotNullParameter(data, "data");
      int seatIndex = this.getSeatIndex((Entity)controller);
      int weaponIndex = seatIndex < 0 ? -1 : this.getWeaponIds(seatIndex).indexOf(weaponName);
      if (seatIndex >= 0 && weaponIndex >= 0 && Intrinsics.areEqual(this.getGunName(seatIndex, weaponIndex), weaponName)) {
         ResourceLocation roundId = VehicleWeaponGuidance.atgmRoundId(data);
         UUID var10002 = super.uuid;
         Intrinsics.checkNotNullExpressionValue(super.uuid, "uuid");
         return new VehicleWeaponGuidanceContext(
            var10002,
            controller != null ? controller.getUUID() : null,
            seatIndex,
            weaponIndex,
            weaponName,
            this.getVehicleType() == VehicleType.HELICOPTER && roundId != null && controller != null,
            roundId
         );
      } else {
         return null;
      }
   }

   @Nullable
   public final VehicleHudAimRay resolveLaunchedWeaponGuidanceRay(@NotNull LivingEntity controller, @NotNull VehicleWeaponGuidanceContext launchContext) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      Intrinsics.checkNotNullParameter(launchContext, "launchContext");
      return Intrinsics.areEqual(launchContext.getLauncherVehicleUUID(), super.uuid)
            && Intrinsics.areEqual(launchContext.getLauncherControllerUUID(), controller.getUUID())
            && controller.getVehicle() == this
            && controller.level() == this.level()
            && this.getSeatIndex((Entity)controller) == launchContext.getSeatIndex()
            && controller.isAlive()
            && !this.isRemoved()
            && !this.isWreck()
            && Intrinsics.areEqual(this.getGunName(launchContext.getSeatIndex(), launchContext.getWeaponIndex()), launchContext.getWeaponName())
         ? this.resolveHelicopterAtgmGuidanceRay(controller, launchContext)
         : null;
   }

   @Nullable
   public final VehicleHudAimRay resolveHelicopterAtgmGuidanceRay(@NotNull LivingEntity controller, @NotNull VehicleWeaponGuidanceContext launchContext) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      Intrinsics.checkNotNullParameter(launchContext, "launchContext");
      if (!Intrinsics.areEqual(launchContext.getLauncherVehicleUUID(), super.uuid)
         || !Intrinsics.areEqual(launchContext.getLauncherControllerUUID(), controller.getUUID())
         || controller.getVehicle() != this
         || controller.level() != this.level()
         || this.getSeatIndex((Entity)controller) != launchContext.getSeatIndex()
         || !controller.isAlive()
         || this.isRemoved()
         || this.isWreck()) {
         return null;
      } else if (!Intrinsics.areEqual(this.getGunName(launchContext.getSeatIndex(), launchContext.getWeaponIndex()), launchContext.getWeaponName())) {
         return null;
      } else {
         ServerPlayer var10000 = controller instanceof ServerPlayer ? (ServerPlayer)controller : null;
         if ((controller instanceof ServerPlayer ? (ServerPlayer)controller : null) == null) {
            return null;
         } else {
            ServerPlayer serverController = var10000;
            if (serverController.isSpectator()) {
               return null;
            } else {
               LinkedHashMap var5 = this.getAcceptedHelicopterAtgmCameraRays();
               UUID var10003 = ((ServerPlayer)controller).getUUID();
               Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
               VehicleHelicopterAtgmCameraRayState var6 = (VehicleHelicopterAtgmCameraRayState)var5.get(
                  new HelicopterAtgmCameraRayKey(var10003, launchContext.getSeatIndex())
               );
               if (var6 == null) {
                  return null;
               } else {
                  VehicleHelicopterAtgmCameraRayState accepted = var6;
                  return Intrinsics.areEqual(accepted.getControllerUuid(), ((ServerPlayer)controller).getUUID())
                        && accepted.getVehicleId() == this.getId()
                        && Intrinsics.areEqual(accepted.getVehicleUuid(), super.uuid)
                        && accepted.getSeatIndex() == launchContext.getSeatIndex()
                        && Intrinsics.areEqual(accepted.getDimension(), this.level().dimension().location())
                        && accepted.getConnection() == serverController.connection.connection
                        && VehicleHelicopterAtgmCameraRayTransport.isFresh(accepted, this.level().getGameTime())
                     ? new VehicleHudAimRay(accepted.getOrigin(), accepted.getDirection())
                     : null;
               }
            }
         }
      }
   }

   @Nullable
   public final VehicleHudAimRay freshHelicopterCameraRay(@NotNull Entity controller, int seatIndex) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      ServerPlayer var10000 = controller instanceof ServerPlayer ? (ServerPlayer)controller : null;
      if ((controller instanceof ServerPlayer ? (ServerPlayer)controller : null) == null) {
         return null;
      } else {
         ServerPlayer serverController = var10000;
         if (!serverController.isSpectator() && serverController.isAlive() && this.getSeatIndex(controller) == seatIndex) {
            LinkedHashMap var5 = this.getAcceptedHelicopterAtgmCameraRays();
            UUID var10003 = ((ServerPlayer)controller).getUUID();
            Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
            VehicleHelicopterAtgmCameraRayState var6 = (VehicleHelicopterAtgmCameraRayState)var5.get(new HelicopterAtgmCameraRayKey(var10003, seatIndex));
            if (var6 == null) {
               return null;
            } else {
               VehicleHelicopterAtgmCameraRayState accepted = var6;
               return Intrinsics.areEqual(accepted.getControllerUuid(), ((ServerPlayer)controller).getUUID())
                     && accepted.getVehicleId() == this.getId()
                     && Intrinsics.areEqual(accepted.getVehicleUuid(), super.uuid)
                     && accepted.getSeatIndex() == seatIndex
                     && Intrinsics.areEqual(accepted.getDimension(), this.level().dimension().location())
                     && accepted.getConnection() == serverController.connection.connection
                     && VehicleHelicopterAtgmCameraRayTransport.isFresh(accepted, this.level().getGameTime())
                  ? new VehicleHudAimRay(accepted.getOrigin(), accepted.getDirection())
                  : null;
            }
         } else {
            return null;
         }
      }
   }

   @Nullable
   public final VehicleAimProxySlot aimProxySlot(@NotNull VehicleAimChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      boolean turret = channel == VehicleAimChannel.TURRET;
      if (turret ? !this.hasTurret() : !this.hasPassengerWeaponStation()) {
         return null;
      } else {
         int seat = turret ? this.getTurretControllerIndex() : this.getPassengerWeaponStationControllerIndex();
         if (seat > 0 && seat < this.getMaxPassengers()) {
            int count = this.getWeaponIds(seat).size();

            for (int index = 0; index < count; index++) {
               VehicleAimProfile var10000 = this.resolveVehicleAimProfile(seat, index);
               if (var10000 != null) {
                  VehicleAimProfile profile = var10000;
                  if (profile.getChannel() == channel && profile.getDefaultMode() != VehicleAimMode.INACTIVE) {
                     return new VehicleAimProxySlot(seat, index);
                  }
               }
            }

            return null;
         } else {
            return null;
         }
      }
   }

   public boolean aimProxyAvailable(@NotNull VehicleAimChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return false;
   }

   public final boolean streamsPilotTurretAim(int seatIndex) {
      if (seatIndex == 0) {
         Iterable $this$any$iv = (Iterable)VehicleAimChannel.getEntries();
         int $i$f$any = 0;
         boolean var10000;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var10000 = false;
         } else {
            Iterator var4 = $this$any$iv.iterator();

            while (true) {
               if (!var4.hasNext()) {
                  var10000 = false;
                  break;
               }

               Object element$iv = var4.next();
               VehicleAimChannel it = (VehicleAimChannel)element$iv;
               int $i$a$_any_VehicleEntity$streamsPilotTurretAim$1 = 0;
               if (this.aimProxyAvailable(it)) {
                  var10000 = true;
                  break;
               }
            }
         }

         if (var10000) {
            return true;
         }
      }

      return false;
   }

   public final void acceptHelicopterAtgmCameraRay(@NotNull VehicleHelicopterAtgmCameraRayState state) {
      Intrinsics.checkNotNullParameter(state, "state");
      if (!this.level().isClientSide
         && state.getVehicleId() == this.getId()
         && Intrinsics.areEqual(state.getVehicleUuid(), super.uuid)
         && Intrinsics.areEqual(state.getDimension(), this.level().dimension().location())) {
         HelicopterAtgmCameraRayKey key = new HelicopterAtgmCameraRayKey(state.getControllerUuid(), state.getSeatIndex());
         this.getAcceptedHelicopterAtgmCameraRays().put(key, state);

         while (this.getAcceptedHelicopterAtgmCameraRays().size() > 16) {
            Iterator iterator = this.getAcceptedHelicopterAtgmCameraRays().entrySet().iterator();
            int $i$a$_let_VehicleEntity$acceptHelicopterAtgmCameraRay$1 = 0;
            if (iterator.hasNext()) {
               iterator.next();
               iterator.remove();
            }
         }
      }
   }

   @Nullable
   public final VehicleWeaponPair getVehicleWeaponPair(int seatIndex) {
      if (seatIndex < 0) {
         return null;
      } else {
         Iterable $this$firstOrNull$iv = this.computed().getWeaponPairs().list;
         int $i$f$firstOrNull = 0;
         Iterator var5 = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if (var5.hasNext()) {
               Object element$iv = var5.next();
               VehicleWeaponPairData it = (VehicleWeaponPairData)element$iv;
               int $i$a$_firstOrNull_VehicleEntity$getVehicleWeaponPair$authored$1 = 0;
               if (it.getSeat() != seatIndex) {
                  continue;
               }

               var10000 = element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         VehicleWeaponPairData authored = (VehicleWeaponPairData)var10000;
         if (authored != null) {
            Object var11 = null;
            VehicleEntity var10 = this;

            try {
               VehicleEntity $this$getVehicleWeaponPair_u24lambda_u2477 = var10;
               int $i$a$_runCatching_VehicleEntity$getVehicleWeaponPair$1 = 0;
               var11 = ((Object)(new VehicleWeaponPair(authored.getPrimary(), authored.getSecondary())));
            } catch (Throwable var9) {
               var11 = ((Object)(ResultKt.createFailure(var9)));
            }

            return (VehicleWeaponPair)(((var11) instanceof kotlin.Result.Failure) ? null : var11);
         } else {
            return (this instanceof VehicleWeaponPairProvider ? (VehicleWeaponPairProvider)this : null) != null
               ? (this instanceof VehicleWeaponPairProvider ? (VehicleWeaponPairProvider)this : null).getVehicleWeaponPair(seatIndex)
               : null;
         }
      }
   }

   @Nullable
   public final ActiveVehicleWeaponPair getActiveVehicleWeaponPair(int seatIndex) {
      int primaryIndex = this.getSelectedWeapon(seatIndex);
      String var10000 = this.getGunName(seatIndex, primaryIndex);
      if (var10000 == null) {
         return null;
      } else {
         String activeId = var10000;
         Integer secondaryIndex = this.getSecondaryWeaponIndex(seatIndex);
         var10000 = activeId;
         String var10001;
         if (secondaryIndex != null) {
            int it = secondaryIndex.intValue();
            int $i$a$_let_VehicleEntity$getActiveVehicleWeaponPair$1 = 0;
            var10001 = this.getGunName(seatIndex, it);
            var10000 = activeId;
         } else {
            var10001 = null;
         }

         String var8 = var10001;
         String var9 = var10000;
         return new ActiveVehicleWeaponPair(var9, var8);
      }
   }

   public final int getPrimaryWeaponIndex(int seatIndex) {
      return this.getSelectedWeapon(seatIndex);
   }

   @Nullable
   public final Integer getSecondaryWeaponIndex(int seatIndex) {
      return this.vehicleWeaponRuntime.secondaryWeaponIndex(seatIndex);
   }

   public final boolean hasSecondaryWeapon(int seatIndex) {
      return this.getSecondaryWeaponIndex(seatIndex) != null;
   }

   @NotNull
   public final String secondaryWeaponContextToken(int seatIndex) {
      List ordered = this.vehicleWeaponRuntime.validWeaponIndices(seatIndex);
      int primary = this.vehicleWeaponRuntime.resolvedPrimaryIndex(seatIndex, ordered);
      Integer secondary = this.vehicleWeaponRuntime.resolvedSecondaryIndex(seatIndex, ordered, primary);
      String ids = CollectionsKt.joinToString(ordered, ",", "", "", -1, "...", _a0 -> VehicleEntity.secondaryWeaponContextToken$lambda$79(this, seatIndex, ((Number)_a0).intValue()));
      StringBuilder var6 = new StringBuilder();
      int $i$a$_buildString_VehicleEntity$secondaryWeaponContextToken$1 = 0;
      var6.append(super.uuid).append('|');
      var6.append(this.level().dimension().location()).append('|');
      var6.append(this.getId()).append('|').append(seatIndex).append('|');
      var6.append(ids).append('|').append(primary).append('|').append(secondary != null ? secondary : -1);
      String var10000 = var6.toString();
      Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
      return var10000;
   }

   public final boolean isSecondaryWeaponContextValid(@Nullable LivingEntity controller, int seatIndex, @NotNull String token) {
      Intrinsics.checkNotNullParameter(token, "token");
      if (controller == null || controller.getVehicle() != this || controller.level() != this.level()) {
         return false;
      } else if (this.getSeatIndex((Entity)controller) != seatIndex || !controller.isAlive() || this.isRemoved() || this.isWreck()) {
         return false;
      } else {
         return !this.hasSecondaryWeapon(seatIndex) ? false : Intrinsics.areEqual(this.secondaryWeaponContextToken(seatIndex), token);
      }
   }

   private final Integer exactWeaponIndex(int seatIndex, String weaponId) {
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(this.computed().seats(), seatIndex);
      if (var10000 != null) {
         List var8 = var10000.weapons();
         if (var8 != null) {
            List weapons = var8;
            int index = weapons.indexOf(weaponId);
            Integer var5 = index;
            int it = var5.intValue();
            int $i$a$_takeIf_VehicleEntity$exactWeaponIndex$1 = 0;
            return it >= 0 && this.getGunData(seatIndex, it) != null ? var5 : null;
         }
      }

      return null;
   }

   public boolean isVehicleAimChannelStowed(@NotNull VehicleAimChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return false;
   }

   public boolean isVehicleAimChannelReloadStowed(int weaponIndex) {
      return false;
   }

   // $VF: synthetic method
   public static boolean isVehicleAimChannelReloadStowed$default(VehicleEntity var0, int var1, int var2, Object var3) {
      if (var3 != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: isVehicleAimChannelReloadStowed");
      } else {
         if ((var2 & 1) != 0) {
            var1 = 0;
         }

         return var0.isVehicleAimChannelReloadStowed(var1);
      }
   }

   @Nullable
   public final VehicleAimProfile resolveVehicleAimProfile(int seatIndex, int selectedWeaponIndex) {
      DefaultVehicleData data = this.computed();
      if (this.getVehicleAimProfileDataOwner() != data) {
         this.setVehicleAimProfileDataOwner(data);
         this.getVehicleAimProfileCache().clear();
      }

      long key = (long)seatIndex << 32 | selectedWeaponIndex & 4294967295L;
      VehicleAimProfile var6 = this.getVehicleAimProfileCache().get(key);
      if (var6 != null) {
         int $i$a$_let_VehicleEntity$resolveVehicleAimProfile$1 = 0;
         return var6;
      } else if (this.getVehicleAimProfileCache().containsKey(key)) {
         return null;
      } else {
         VehicleAimProfileProvider var10 = this instanceof VehicleAimProfileProvider ? (VehicleAimProfileProvider)this : null;
         VehicleAimProfile authored = var10 != null ? var10.createVehicleAimProfile(seatIndex, selectedWeaponIndex) : null;
         int $i$a$_let_VehicleEntity$resolveVehicleAimProfile$2 = 0;
         VehicleAimProfile var10000 = authored;
         if (authored == null) {
            var10000 = !(this instanceof VehicleAimProfileProvider)
                  && this.hasTurret()
                  && this.getBarrelPosition() != null
                  && seatIndex == this.getTurretControllerIndex()
                  && VehicleLaserRangefinder.INSTANCE.enabled(this, seatIndex, selectedWeaponIndex)
               ? VehicleAimProfile.Companion
                  .builder(VehicleAimChannel.TURRET)
                  .rates(java.lang.Math.abs(this.getTurretTurnYSpeed()), java.lang.Math.abs(this.getTurretTurnXSpeed()))
                  .yawRange(-this.getTurretMaxYaw(), -this.getTurretMinYaw())
                  .pitchRange(-this.getTurretMaxPitch(), -this.getTurretMinPitch())
                  .build()
               : null;
         }

         var6 = var10000;
         $i$a$_let_VehicleEntity$resolveVehicleAimProfile$2 = 0;
         Long var9 = key;
         this.getVehicleAimProfileCache().put(var9, var6);
         return var6;
      }
   }

   @Nullable
   public final VehicleAimCameraRay resolveVehicleAimCameraRay(@NotNull Entity controller, @NotNull VehicleAimChannel channel, float partialTicks) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      Intrinsics.checkNotNullParameter(channel, "channel");
      if (!this.level().isClientSide
         && controller instanceof Player
         && ((Player)controller).getVehicle() == this
         && controller.level() == this.level()
         && ((Player)controller).isAlive()
         && !this.isRemoved()
         && !this.isWreck()) {
         int seatIndex = this.getSeatIndex(controller);
         if (seatIndex < 0) {
            return null;
         } else if (this.resolveVehicleFlightStrategy() != null && !HelicopterTurretAim.gunner(this.getVehicleType(), channel, seatIndex)) {
            return null;
         } else {
            VehicleAimProfile origin = this.resolveVehicleAimProfile(seatIndex, this.getSelectedWeapon(seatIndex));
            if (origin != null) {
               int $i$a$_takeIf_VehicleEntity$resolveVehicleAimCameraRay$profile$1 = 0;
               VehicleAimProfile direction = origin.getChannel() == channel && origin.getDefaultMode() == VehicleAimMode.PLAYER_LOOK_AIM ? origin : null;
               if (direction != null) {
                  Vec3 var11 = this.resolveGunnerSightOrigin(controller, partialTicks, this.vehicleAimController.sightZoomed(controller));
                  Vec3 var12 = VehicleAimController.Companion.serverAimLook$superbwarfare(controller);
                  return VehicleAimCameraRay.Companion.validated(var11, var12);
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @NotNull
   public final Vec3 resolveGunnerSightOrigin(@NotNull Entity controller, float partialTicks, boolean zoomed) {
      int seatIndex;
      boolean targetingSight;
      HelicopterWtGunnerView var18;
      label110: {
         Intrinsics.checkNotNullParameter(controller, "controller");
         seatIndex = this.getSeatIndex(controller);
         targetingSight = this.level().isClientSide ? AircraftArmamentClient.isSightActive(this) : AircraftArmamentManager.sightActive(this, seatIndex);
         HelicopterWtSuite var10000 = HelicopterWtSuites.of(this);
         if (var10000 != null) {
            HelicopterWtViewData var17 = var10000.wtViewData();
            if (var17 != null) {
               var18 = var17.getGunner();
               break label110;
            }
         }

         var18 = null;
      }

      HelicopterWtGunnerView suiteGunner = var18;
      if (targetingSight) {
         if (suiteGunner != null) {
            Vector4d sight = this.transformPosition(
               this.getTransformFromString("Vehicle", partialTicks), suiteGunner.getSightX(), suiteGunner.getSightY(), suiteGunner.getSightZ()
            );
            return new Vec3(sight.x, sight.y, sight.z);
         }

         Vec3 policy = this.sightEyePosition(partialTicks);
         if (policy != null) {
            int $i$a$_let_VehicleEntity$resolveGunnerSightOrigin$1 = 0;
            return policy;
         }
      }

      if (suiteGunner == null
         || seatIndex != suiteGunner.getSeat()
         || this.level().isClientSide && !HelicopterWtCamera.gunnerView(controller instanceof Player ? (Player)controller : null, this)) {
         if (!zoomed) {
            Vec3 var22 = this.serverSharedSightEye(controller, partialTicks, false);
            if (var22 == null) {
               var22 = this.getCameraPos(controller, partialTicks);
            }

            return var22;
         } else {
            VehicleAimOpticalCameraPolicy var19 = null;
            label91: {
               VehicleAimReticleProfileProvider var8 = this instanceof VehicleAimReticleProfileProvider ? (VehicleAimReticleProfileProvider)this : null;
               if (var8 != null) {
                  VehicleAimReticleRole it = var8.getVehicleAimReticleRole(seatIndex, this.getSelectedWeapon(seatIndex));
                  if (it != null) {
                     VehicleAimOpticalCameraPolicy view = it.getOpticalCameraPolicy();
                     if (view != null) {
                        var19 = view;
                        break label91;
                     }
                  }
               }

               var19 = VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT;
            }

            VehicleAimOpticalCameraPolicy policy = var19;
            Object var20;

            return switch (policy) {
               case FOV_ONLY -> {
                  yield this.serverSharedSightEye(controller, partialTicks, false);
                  if (var20_4 == null) {
                     yield this.getCameraPos(controller, partialTicks);
                  }
               }
               case WEAPON_ATTACHMENT -> {
                  GunData var21 = this.getGunData(controller);
                  ShootPos view = var21 != null ? var21.get(GunProp.SHOOT_POS) : null;
                  if (view != null) {
                     CharSequence var11 = view.getViewAttachment();
                     if (var11 != null && !StringsKt.isBlank(var11) || view.getViewPosition() != null) {
                        yield this.getViewPos(controller, partialTicks);
                        if (var20_3 == null) {
                           yield this.getZoomPos(controller, partialTicks);
                        }
                     }
                  }

                  yield this.serverSharedSightEye(controller, partialTicks, true);
                  if (var20_2 == null) {
                     yield this.getZoomPos(controller, partialTicks);
                  }
               }
               case SEAT_AUTHORED -> {
                  yield this.serverSharedSightEye(controller, partialTicks, true);
                  if (var20_1 == null) {
                     yield this.getZoomPos(controller, partialTicks);
                  }
               }
               default -> throw new NoWhenBranchMatchedException();
            };
         }
      } else {
         Vector4d sight = this.transformPosition(
            this.getTransformFromString("Vehicle", partialTicks), suiteGunner.getSightX(), suiteGunner.getSightY(), suiteGunner.getSightZ()
         );
         return new Vec3(sight.x, sight.y, sight.z);
      }
   }

   private final Vec3 serverSharedSightEye(Entity controller, float partialTicks, boolean zoomed) {
      if (this.level().isClientSide) {
         return null;
      } else {
         int seatIndex = this.getSeatIndex(controller);
         if (!VehicleSeatEyeRule.INSTANCE.applies(this, controller, seatIndex, this.getSelectedWeapon(seatIndex), zoomed)) {
            return null;
         } else {
            VehicleSeatEyeRule.Eye var5 = VehicleSeatEyeRule.INSTANCE
               .resolve(this, controller, seatIndex, zoomed, (_a0, _a1) -> VehicleEntity.serverSharedSightEye$lambda$87(this, partialTicks, _a0, _a1));
            return var5 != null ? var5.getEye() : null;
         }
      }
   }

   public final boolean setVehicleGeometricZeroDistance(@Nullable Entity controller, int requestedDistanceBlocks) {
      return this.vehicleAimController.setGeometricZeroDistance(controller, requestedDistanceBlocks);
   }

   public final int getVehicleGeometricZeroDistanceBlocks() {
      return this.vehicleAimController.geometricZeroDistanceBlocks();
   }

   @NotNull
   public final VehicleFcsZeroState requestVehicleFcsZero(@Nullable Entity controller, long requestSequence) {
      return this.vehicleAimController.requestFcsZero(controller, requestSequence);
   }

   @NotNull
   public final CompletableFuture<VehicleFcsZeroState> requestVehicleFcsZeroAsync(@Nullable Entity controller, long requestSequence) {
      return this.vehicleAimController.requestFcsZeroAsync(controller, requestSequence);
   }

   public final void acceptVehicleAimOpticalZoom(@NotNull Entity controller, float magnification) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      this.vehicleAimController.acceptOpticalZoom(controller, magnification);
   }

   @NotNull
   public final VehicleFcsZeroState getVehicleFcsZeroState() {
      return this.vehicleAimController.fcsZeroState();
   }

   public float resolveVehicleAimYawRateDegreesPerSecond(@NotNull VehicleAimChannel channel, float configuredRate) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return channel == VehicleAimChannel.TURRET && this.getTurretDamaged() ? configuredRate * 0.2F : configuredRate;
   }

   public float resolveVehicleAimPitchRateDegreesPerSecond(@NotNull VehicleAimChannel channel, float configuredRate) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return channel == VehicleAimChannel.TURRET && this.getTurretDamaged() ? configuredRate * 0.2F : configuredRate;
   }

   @Nullable
   public VehicleGunStabilizerSpec resolveVehicleGunStabilizer(@NotNull VehicleAimChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return null;
   }

   public boolean isVehicleGunStabilizerOperational(@NotNull VehicleAimChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return channel != VehicleAimChannel.TURRET || !this.getTurretDamaged();
   }

   public final float resolveVehicleAimMinPitch(@NotNull VehicleAimChannel channel, float authoredMinimum) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return channel == VehicleAimChannel.TURRET ? authoredMinimum + this.getCustomTurretMaxPitch() : authoredMinimum;
   }

   public final float resolveVehicleAimMaxPitch(@NotNull VehicleAimChannel channel, float authoredMaximum) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return channel == VehicleAimChannel.TURRET ? authoredMaximum - this.getCustomTurretMinPitch() : authoredMaximum;
   }

   @Nullable
   public final VehicleAimSnapshot getVehicleAimSnapshot(int seatIndex, int selectedWeaponIndex) {
      refreshClientAimPresentationFromSyncedData$superbwarfare$default(this, 0.0F, 1, null);
      return this.vehicleAimController.snapshot(seatIndex, selectedWeaponIndex);
   }

   @Nullable
   public final VehicleAimSnapshot getVehicleAimSnapshot(@NotNull VehicleAimChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      refreshClientAimPresentationFromSyncedData$superbwarfare$default(this, 0.0F, 1, null);
      return this.vehicleAimController.snapshot(channel);
   }

   @OnlyIn(Dist.CLIENT)
   @Nullable
   public final VehicleAimProfile getVehicleAimPresentationProfile(@NotNull Entity controller, @NotNull VehicleAimChannel channel) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      Intrinsics.checkNotNullParameter(channel, "channel");
      return this.vehicleAimController.profileFor(controller, channel);
   }

   @NotNull
   public final VehicleAimMode getVehicleAimPresentationMode(int seatIndex, int selectedWeaponIndex) {
      VehicleAimSnapshot controller = this.getVehicleAimSnapshot(seatIndex, selectedWeaponIndex);
      if (controller != null) {
         int $i$a$_let_VehicleEntity$getVehicleAimPresentationMode$1 = 0;
         return controller.getMode();
      } else if (seatIndex >= 0 && this.getSelectedWeapon(seatIndex) == selectedWeaponIndex) {
         Entity controllerx = this.getNthEntity(seatIndex);
         VehicleAimProfile var10000 = this.vehicleAimController.profileFor(controllerx, VehicleAimChannel.TURRET);
         if (var10000 == null) {
            var10000 = this.vehicleAimController.profileFor(controllerx, VehicleAimChannel.PASSENGER_WEAPON);
         }

         VehicleAimProfile profile = var10000;
         if (profile != null) {
            VehicleAimMode var8 = profile.getDefaultMode();
            if (var8 != null) {
               return var8;
            }
         }

         return VehicleAimMode.INACTIVE;
      } else {
         return VehicleAimMode.INACTIVE;
      }
   }

   public final void publishVehicleAimSnapshots(@NotNull String payload) {
      Intrinsics.checkNotNullParameter(payload, "payload");
      if (!this.level().isClientSide && !Intrinsics.areEqual(super.entityData.get(VEHICLE_AIM_SNAPSHOT), payload)) {
         NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "aim.snapshot.published", 0, 0, 0, 0, 0L, 62, null);
         if (NetworkTelemetry.INSTANCE.isAimPresentationTraceEnabled()) {
            List var10000 = VehicleAimSnapshots.decodeStrict(payload);
            if (var10000 != null) {
               Iterable $this$forEach$iv = var10000;
               int $i$f$forEach = 0;

               for (Object element$iv : $this$forEach$iv) {
                  VehicleAimSnapshot snapshot = (VehicleAimSnapshot)element$iv;
                  int $i$a$_forEach_VehicleEntity$publishVehicleAimSnapshots$1 = 0;
                  NetworkTelemetry.INSTANCE
                     .recordAimPresentationTrace(
                        new AimPresentationTraceSample(
                           "PUBLISHED",
                           this.getId(),
                           -1,
                           0,
                           snapshot.getChannel().ordinal(),
                           snapshot.getSeatIndex(),
                           snapshot.getSelectedWeaponIndex(),
                           snapshot.getSequence(),
                           snapshot.getSequence(),
                           snapshot.getServerTick(),
                           snapshot.getServerTick(),
                           -1,
                           "SERVER_AUTHORITY",
                           false,
                           true,
                           false,
                           false,
                           1.0F,
                           true,
                           snapshot.getActualYaw(),
                           snapshot.getActualPitch(),
                           snapshot.getActualYaw(),
                           snapshot.getActualPitch()
                        )
                     );
               }
            }
         }
      }

      this.publishTextSnapshot(VEHICLE_AIM_SNAPSHOT, "vehicle_aim_snapshot", payload);
   }

   public final boolean requestVehicleActionInput(@NotNull Player player, int vehicleId, @NotNull ResourceLocation actionId, int requestSequence, boolean held) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(actionId, "actionId");
      return this.vehicleActionController.requestInput(player, vehicleId, actionId, requestSequence, held);
   }

   @Nullable
   public final VehicleActionSnapshot getVehicleActionSnapshot(@NotNull ResourceLocation actionId) {
      Intrinsics.checkNotNullParameter(actionId, "actionId");
      if (this.level().isClientSide) {
         this.vehicleActionController.consumeClient((String)super.entityData.get(VEHICLE_ACTION_SNAPSHOT));
      }

      return this.vehicleActionController.snapshot(actionId);
   }

   public final void publishVehicleActionSnapshots(@NotNull String payload) {
      Intrinsics.checkNotNullParameter(payload, "payload");
      this.publishTextSnapshot(VEHICLE_ACTION_SNAPSHOT, "vehicle_action_snapshot", payload);
   }

   public final void turretAutoAimFromVector(@Nullable Vec3 shootVec) {
      VehicleWeaponUtils.turretAutoAimFromVector(this, shootVec);
   }

   public final void turretAutoAimFromUuid(@NotNull String uuid, @Nullable LivingEntity pLiving) {
      Intrinsics.checkNotNullParameter(uuid, "uuid");
      VehicleWeaponUtils.turretAutoAimFromUuid(this, uuid, pLiving);
   }

   public final int sightSeatIndex() {
      List seats = this.computed().seats();
      int index = 0;

      for (int var3 = seats.size(); index < var3; index++) {
         CameraPos var10000 = ((SeatInfo)seats.get(index)).getCameraPos();
         if ((var10000 != null ? var10000.getPodMaxZoom() : null) != null) {
            return index;
         }
      }

      return -1;
   }

   public final double sightMaxZoom() {
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(this.computed().seats(), this.sightSeatIndex());
      if (var10000 != null) {
         CameraPos var1 = var10000.getCameraPos();
         if (var1 != null) {
            Double var2 = var1.getPodMaxZoom();
            if (var2 != null) {
               return var2;
            }
         }
      }

      return 1.0;
   }

   @Nullable
   public final Vec3 sightEyePosition(float partialTicks) {
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(this.computed().seats(), this.sightSeatIndex());
      if (var10000 != null) {
         CameraPos var18 = var10000.getCameraPos();
         if (var18 != null) {
            String var20 = null;
            CameraPos camera;
            label88: {
               camera = var18;
               String var19 = camera.getZoomEyeAttachment();
               if (var19 != null) {
                  String var6 = var19;
                  int $i$a$_takeIf_VehicleEntity$sightEyePosition$anchor$1 = 0;
                  var20 = !StringsKt.isBlank(var6) ? var6 : null;
                  if (var20 != null) {
                     break label88;
                  }
               }

               String var21 = camera.getEyeAttachment();
               if (var21 != null) {
                  String it = var21;
                  int $i$a$_takeIf_VehicleEntity$sightEyePosition$anchor$2 = 0;
                  var20 = !StringsKt.isBlank(it) ? it : null;
               } else {
                  var20 = null;
               }
            }

            String anchor = var20;
            Vec3 var22 = camera.getZoomPosition();
            if (var22 == null) {
               var22 = camera.getPosition();
            }

            Vec3 offset = var22;
            if (anchor != null) {
               Vec3 world = this.getVehicleAttachmentSnapshot(partialTicks).point(anchor, offset);
               if (world != null) {
                  int $i$a$_let_VehicleEntity$sightEyePosition$1 = 0;
                  return world;
               }
            }

            Vector4d world = this.transformPosition(this.getTransformFromString(camera.getTransform(), partialTicks), offset.x, offset.y, offset.z);
            Vec3 var12 = new Vec3(world.x, world.y, world.z);
            int $i$a$_takeIf_VehicleEntity$sightEyePosition$2 = 0;
            double var15 = var12.x;
            if (!Double.isInfinite(var15) && !Double.isNaN(var15)) {
               var15 = var12.y;
               if (!Double.isInfinite(var15) && !Double.isNaN(var15)) {
                  var15 = var12.z;
                  if (!Double.isInfinite(var15) && !Double.isNaN(var15)) {
                     return true ? var12 : null;
                  }
               }
            }

            return false ? var12 : null;
         }
      }

      return null;
   }

   public final void alignRiderLookToHull(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Vec3 forward = this.getTransformDirectionFromString(1.0F, entity, "Vehicle");
      entity.setYRot((float)(-VehicleVecUtils.getYRotFromVector(forward)));
      entity.setXRot((float)(-VehicleVecUtils.getXRotFromVector(forward)));
      entity.yRotO = entity.getYRot();
      entity.xRotO = entity.getXRot();
   }

   public boolean seatWeaponAuthorized(int seatIndex, @NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      return true;
   }

   public void onPassengerTurned(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      int seatIndex = this.getSeatIndex(entity);
      if (seatIndex >= 0 && this.clientSightSeat >= 0 && this.level().isClientSide) {
         this.clampZoomSightRotation(entity, this.clientSightSeat, true);
      } else if (seatIndex < 0 || this.level().isClientSide || this.sightSeatIndex() < 0 || !AircraftArmamentManager.sightActive(this, seatIndex)) {
         if (seatIndex >= 0) {
            clampZoomSightRotation$default(this, entity, seatIndex, false, 4, null);
            int weaponIndex = this.getSelectedWeapon(seatIndex);
            VehicleAimMode aimMode = this.getVehicleAimPresentationMode(seatIndex, weaponIndex);
            if (VehicleCameraPoliciesKt.controlsPlayerLookAim(this, entity, seatIndex, weaponIndex, aimMode)) {
               return;
            }

            VehicleSeatPoseSnapshot pose = this.resolveVehicleSeatPose(entity, 1.0F, false);
            if ((pose != null ? pose.cameraMode(aimMode) : null) == VehicleCameraMode.PLAYER_LOOK_AIM) {
               return;
            }
         }

         this.clampRotation(entity);
      }
   }

   private final void clampZoomSightRotation(Entity entity, int seatIndex, boolean sightView) {
      if (this.level().isClientSide && entity == Minecraft.getInstance().player) {
         if (sightView || ClientEventHandler.zoomVehicle) {
            SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(this.computed().seats(), seatIndex);
            if (var10000 != null) {
               CameraPos var12 = var10000.getCameraPos();
               if (var12 != null) {
                  CameraPos camera = var12;
                  Vec2 yawRange = camera.getZoomYawRange();
                  Vec2 pitchRange = camera.getZoomPitchRange();
                  if (yawRange == null && pitchRange == null) {
                     return;
                  }

                  Vec3 forward = this.getTransformDirectionFromString(1.0F, entity, "Vehicle");
                  if (pitchRange != null && pitchRange.x <= pitchRange.y) {
                     float relative = (float)Mth.wrapDegrees(((LocalPlayer)entity).getXRot() - -VehicleVecUtils.getXRotFromVector(forward));
                     float clamped = Mth.clamp(relative, -pitchRange.y, -pitchRange.x);
                     entity.xRotO += clamped - relative;
                     ((LocalPlayer)entity).setXRot(((LocalPlayer)entity).getXRot() + clamped - relative);
                  }

                  if (yawRange != null && yawRange.x <= yawRange.y) {
                     float relative = (float)Mth.wrapDegrees(((LocalPlayer)entity).getYRot() - -VehicleVecUtils.getYRotFromVector(forward));
                     float clamped = Mth.clamp(relative, yawRange.x, yawRange.y);
                     entity.yRotO += clamped - relative;
                     ((LocalPlayer)entity).setYRot(((LocalPlayer)entity).getYRot() + clamped - relative);
                  }

                  return;
               }
            }
         }
      }
   }

   // $VF: synthetic method
   static void clampZoomSightRotation$default(VehicleEntity var0, Entity var1, int var2, boolean var3, int var4, Object var5) {
      if (var5 != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: clampZoomSightRotation");
      } else {
         if ((var4 & 4) != 0) {
            var3 = false;
         }

         var0.clampZoomSightRotation(var1, var2, var3);
      }
   }

   public float getCustomTurretMinPitch() {
      return 0.0F;
   }

   public final float getCustomTurretMaxPitch() {
      return 0.0F;
   }

   private final void clampRotation(Entity entity) {
      int index = this.getSeatIndex(entity);
      List seats = this.computed().seats();
      if (index >= 0 && index < seats.size()) {
         SeatInfo seat = (SeatInfo)seats.get(index);
         Vec3 vec3 = this.getTransformDirection(1.0F, entity);
         if (Intrinsics.areEqual(seat.transform, "Barrel") && this.getTurretControllerIndex() == this.getSeatIndex(entity)
            || Intrinsics.areEqual(seat.transform, "WeaponStationBarrel") && this.getPassengerWeaponStationControllerIndex() == this.getSeatIndex(entity)) {
            String stationBase = Intrinsics.areEqual(seat.transform, "WeaponStationBarrel") && this.isHullParentedPassengerWeaponStation()
               ? "Vehicle"
               : "Turret";
            vec3 = this.getTransformDirectionFromString(1.0F, entity, stationBase);
         }

         float minPitch = -seat.getMaxPitch() + this.getCustomTurretMaxPitch();
         float maxPitch = -seat.getMinPitch() - this.getCustomTurretMinPitch();
         float f = (float)Mth.wrapDegrees(entity.getXRot() - -VehicleVecUtils.getXRotFromVector(vec3));
         float f1 = Mth.clamp(f, minPitch, maxPitch);
         entity.xRotO += f1 - f;
         entity.setXRot(entity.getXRot() + f1 - f);
         float minYaw = seat.getMinYaw();
         float maxYaw = seat.getMaxYaw();
         float f2 = (float)Mth.wrapDegrees(entity.getYRot() - -VehicleVecUtils.getYRotFromVector(vec3));
         float f3 = Mth.clamp(f2, minYaw, maxYaw);
         entity.yRotO += f3 - f2;
         entity.setYRot(entity.getYRot() + f3 - f2);
         if (Intrinsics.areEqual(seat.transform, "Turret") && this.getTurretControllerIndex() == this.getSeatIndex(entity)) {
            if (!entity.level().isClientSide) {
               return;
            }

            if (Minecraft.getInstance().options.getCameraType() != CameraType.FIRST_PERSON) {
               return;
            }

            float f4 = (float)Mth.wrapDegrees(entity.getYRot() - -VehicleVecUtils.getYRotFromVector(vec3));
            float f5 = Mth.clamp(f2, -16.0F, 16.0F);
            entity.yRotO += f5 - f4;
            entity.setYRot(entity.getYRot() + f5 - f4);
         }
      }
   }

   public final void copyEntityData(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      entity.setYRot(entity.getYRot() + this.destroyRot);
      int index = this.getSeatIndex(entity);
      SeatInfo seat = this.computed().seats().get(index);
      Vec3 vec3 = this.getTransformDirection(1.0F, entity);
      float yaw = -((float)VehicleVecUtils.getYRotFromVector(vec3));
      if ((Intrinsics.areEqual(seat.transform, "Vehicle") || Intrinsics.areEqual(seat.transform, "VehicleFlat")) && !seat.getCanRotateHead()) {
         int weaponIndex = this.getSelectedWeapon(index);
         VehicleAimMode aimMode = this.getVehicleAimPresentationMode(index, weaponIndex);
         boolean controlsAim = VehicleCameraPoliciesKt.controlsPlayerLookAim(this, entity, index, weaponIndex, aimMode);
         VehicleCameraMode var10000;
         if (controlsAim) {
            var10000 = null;
         } else {
            VehicleSeatPoseSnapshot var10 = this.resolveVehicleSeatPose(entity, 1.0F, false);
            var10000 = var10 != null ? var10.cameraMode(aimMode) : null;
         }

         VehicleCameraMode poseCameraMode = var10000;
         if (VehicleCameraPoliciesKt.shouldLockSeatHeadYawToVehicle(seat.transform, seat.getCanRotateHead(), controlsAim, poseCameraMode)) {
            entity.setYRot(yaw);
         }
      }

      if (!seat.getCanRotateBody()) {
         entity.setYBodyRot(yaw);
      }
   }

   @NotNull
   public final Vec3 getTransformDirection(float ticks, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      int index = this.getSeatIndex(entity);
      SeatInfo seat = this.computed().seats().get(index);
      float passengerRot = seat.getOrientation();
      Matrix4d transform = this.getTransformFromString(seat.transform, ticks).rotate((Quaternionfc)Axis.YP.rotationDegrees(-passengerRot));
      Intrinsics.checkNotNull(transform);
      Vector4d posO = this.transformPosition(transform, 0.0, 0.0, 0.0);
      Vector4d pos = this.transformPosition(transform, 0.0, 0.0, 1.0);
      Vec3 var10000 = new Vec3(posO.x, posO.y, posO.z).vectorTo(new Vec3(pos.x, pos.y, pos.z));
      Intrinsics.checkNotNullExpressionValue(var10000, "vectorTo(...)");
      return var10000;
   }

   @NotNull
   public final Vec3 getTransformDirectionNoOrientation(float ticks, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      int index = this.getSeatIndex(entity);
      SeatInfo seat = this.computed().seats().get(index);
      Matrix4d transform = this.getTransformFromString(seat.transform, ticks);
      Vector4d posO = this.transformPosition(transform, 0.0, 0.0, 0.0);
      Vector4d pos = this.transformPosition(transform, 0.0, 0.0, 1.0);
      Vec3 var10000 = new Vec3(posO.x, posO.y, posO.z).vectorTo(new Vec3(pos.x, pos.y, pos.z));
      Intrinsics.checkNotNullExpressionValue(var10000, "vectorTo(...)");
      return var10000;
   }

   @NotNull
   public final Vec3 getTransformDirectionFromString(float ticks, @NotNull Entity entity, @NotNull String string) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(string, "string");
      int index = this.getSeatIndex(entity);
      SeatInfo seat = this.computed().seats().get(index);
      float passengerRot = seat.getOrientation();
      Matrix4d transform = this.getTransformFromString(string, ticks).rotate((Quaternionfc)Axis.YP.rotationDegrees(-passengerRot));
      Intrinsics.checkNotNull(transform);
      Vector4d posO = this.transformPosition(transform, 0.0, 0.0, 0.0);
      Vector4d pos = this.transformPosition(transform, 0.0, 0.0, 1.0);
      Vec3 var10000 = new Vec3(posO.x, posO.y, posO.z).vectorTo(new Vec3(pos.x, pos.y, pos.z));
      Intrinsics.checkNotNullExpressionValue(var10000, "vectorTo(...)");
      return var10000;
   }

   @Nullable
   public final VehicleSeatPoseSnapshot resolveVehicleSeatPose(@NotNull Entity passenger, float partialTicks, boolean zooming) {
      Intrinsics.checkNotNullParameter(passenger, "passenger");
      return VehicleSeatPoseResolver.INSTANCE.resolve(this, passenger, partialTicks, zooming);
   }

   public void positionRider(@NotNull Entity passenger, @NotNull MoveFunction callback) {
      Intrinsics.checkNotNullParameter(passenger, "passenger");
      Intrinsics.checkNotNullParameter(callback, "callback");
      if (this.hasPassenger(passenger)) {
         int index = this.getSeatIndex(passenger);
         List seats = this.computed().seats();
         if (index >= 0 && index < seats.size()) {
            VehicleSeatPoseSnapshot resolved = this.resolveVehicleSeatPose(passenger, 1.0F, false);
            if (resolved != null) {
               Vec3 body = resolved.getBodyPosition();
               passenger.setPos(body.x, body.y, body.z);
               callback.accept(passenger, body.x, body.y, body.z);
               this.copyEntityData(passenger);
            } else if (this.level().isClientSide && this.resolveVehiclePoseProvider() != null && this.resolveVehicleFlightStrategy() == null) {
               callback.accept(passenger, passenger.getX(), passenger.getY(), passenger.getZ());
            } else {
               SeatInfo seat = (SeatInfo)seats.get(index);
               this.passengerPos(passenger, callback, seat.getPosition(), seat.transform);
            }
         }
      }
   }

   public final void passengerPos(@NotNull Entity passenger, @NotNull MoveFunction callback, @NotNull Vec3 vec3, @Nullable String string) {
      Intrinsics.checkNotNullParameter(passenger, "passenger");
      Intrinsics.checkNotNullParameter(callback, "callback");
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      Vector4d worldPosition = this.transformPosition(this.getTransformFromString(string), vec3.x, vec3.y, vec3.z);
      passenger.setPos(worldPosition.x, worldPosition.y, worldPosition.z);
      callback.accept(passenger, worldPosition.x, worldPosition.y, worldPosition.z);
      this.copyEntityData(passenger);
   }

   @NotNull
   protected final HashMap<String, Function<Float, Matrix4d>> getPositionTransform() {
      return this.positionTransform;
   }

   protected final void setPositionTransform(@NotNull HashMap<String, Function<Float, Matrix4d>> var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      this.positionTransform = var1;
   }

   @NotNull
   protected final HashMap<String, Function<Float, Vec3>> getVectorTransform() {
      return this.vectorTransform;
   }

   protected final void setVectorTransform(@NotNull HashMap<String, Function<Float, Vec3>> var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      this.vectorTransform = var1;
   }

   @NotNull
   protected final HashMap<String, Function<Float, Quaterniond>> getRotationTransform() {
      return this.rotationTransform;
   }

   protected final void setRotationTransform(@NotNull HashMap<String, Function<Float, Quaterniond>> var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      this.rotationTransform = var1;
   }

   protected final void registerTransforms() {
      this.positionTransform.put("VehicleFlat", _a0 -> VehicleEntity.registerTransforms$lambda$94(this, _a0));
      this.positionTransform.put("Turret", _a0 -> VehicleEntity.registerTransforms$lambda$95(this, _a0));
      this.positionTransform.put("Barrel", _a0 -> VehicleEntity.registerTransforms$lambda$96(this, _a0));
      this.positionTransform.put("WeaponStation", _a0 -> VehicleEntity.registerTransforms$lambda$97(this, _a0));
      this.positionTransform.put("WeaponStationBarrel", _a0 -> VehicleEntity.registerTransforms$lambda$98(this, _a0));
      this.positionTransform.put("Default", _a0 -> VehicleEntity.registerTransforms$lambda$99(this, _a0));
      this.vectorTransform.put("Turret", _a0 -> VehicleEntity.registerTransforms$lambda$100(this, _a0));
      this.vectorTransform.put("Barrel", _a0 -> VehicleEntity.registerTransforms$lambda$101(this, _a0));
      this.vectorTransform.put("WeaponStationBarrel", _a0 -> VehicleEntity.registerTransforms$lambda$102(this, _a0));
      this.vectorTransform.put("DeltaMovement", _a0 -> VehicleEntity.registerTransforms$lambda$103(this, _a0));
      this.vectorTransform.put("Up", _a0 -> VehicleEntity.registerTransforms$lambda$104(this, _a0));
      this.vectorTransform.put("Default", _a0 -> VehicleEntity.registerTransforms$lambda$105(this, _a0));
      this.rotationTransform.put("WeaponStation", _a0 -> VehicleEntity.registerTransforms$lambda$106(this, _a0));
      this.rotationTransform.put("WeaponStationBarrel", _a0 -> VehicleEntity.registerTransforms$lambda$107(this, _a0));
      this.rotationTransform.put("Turret", _a0 -> VehicleEntity.registerTransforms$lambda$108(this, _a0));
      this.rotationTransform.put("Barrel", _a0 -> VehicleEntity.registerTransforms$lambda$109(this, _a0));
      this.rotationTransform.put("RotationsYaw", _a0 -> VehicleEntity.registerTransforms$lambda$110(this, _a0));
      this.rotationTransform.put("Default", _a0 -> VehicleEntity.registerTransforms$lambda$111(this, _a0));
   }

   @NotNull
   public final Matrix4d getTransformFromString(@Nullable String string) {
      return this.getTransformFromString(string, 1.0F);
   }

   @NotNull
   public final Matrix4d getTransformFromString(@Nullable String string, float ticks) {
      Object var10000 = this.positionTransform.getOrDefault(string, this.positionTransform.get("Default"));
      Intrinsics.checkNotNull(var10000);
      var10000 = ((Function)var10000).apply(ticks);
      Intrinsics.checkNotNullExpressionValue(var10000, "apply(...)");
      return (Matrix4d)var10000;
   }

   @NotNull
   public final Vec3 getVectorFromString(@Nullable String string) {
      return this.getVectorFromString(string, 0.0F);
   }

   @NotNull
   public final Vec3 getVectorFromString(@Nullable String string, float ticks) {
      Object var10000 = this.vectorTransform.getOrDefault(string, this.vectorTransform.get("Default"));
      Intrinsics.checkNotNull(var10000);
      var10000 = ((Function)var10000).apply(ticks);
      Intrinsics.checkNotNullExpressionValue(var10000, "apply(...)");
      return (Vec3)var10000;
   }

   @NotNull
   public final Vec3 getVectorFromString(@NotNull String string, float ticks, int seatIndex) {
      Intrinsics.checkNotNullParameter(string, "string");
      Entity entity = this.getNthEntity(seatIndex);
      switch (string.hashCode()) {
         case -1744063760:
            if (string.equals("ClientCamera")) {
               Vec3 var7;
               if (entity != null && entity.level().isClientSide) {
                  var7 = this.cameraDirection();
               } else {
                  var7 = this.getViewVector(ticks);
                  Intrinsics.checkNotNullExpressionValue(var7, "getViewVector(...)");
               }

               return var7;
            }
            break;
         case 2076354:
            if (string.equals("Bomb")) {
               Vec3 var10000 = this.bombHitPos(this.getNthEntity(seatIndex)).subtract(this.getShootPosForHud(this.getNthEntity(seatIndex), 1.0F));
               Intrinsics.checkNotNullExpressionValue(var10000, "subtract(...)");
               return var10000;
            }
            break;
         case 1059157114:
            if (string.equals("Passenger")) {
               Vec3 var6 = entity != null ? entity.getViewVector(ticks) : this.getViewVector(ticks);
               Intrinsics.checkNotNull(var6);
               return var6;
            }
      }

      return this.getVectorFromString(string, ticks);
   }

   @NotNull
   public final Vec3 cameraDirection() {
      return new Vec3(Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector());
   }

   @NotNull
   public final Quaterniond getRotationFromString(@Nullable String string) {
      return this.getRotationFromString(string, 0.0F);
   }

   @NotNull
   public final Quaterniond getRotationFromString(@Nullable String string, float ticks) {
      Object var10000 = this.rotationTransform.getOrDefault(string, this.rotationTransform.get("Default"));
      Intrinsics.checkNotNull(var10000);
      var10000 = ((Function)var10000).apply(ticks);
      Intrinsics.checkNotNullExpressionValue(var10000, "apply(...)");
      return (Quaterniond)var10000;
   }

   @NotNull
   public final Vec3 getShootPos(int seatIndex, float ticks) {
      return this.getShootPos(this.getNthEntity(seatIndex), ticks);
   }

   @NotNull
   public final Vec3 bombHitPos(@Nullable Entity entity) {
      GunData gunData = this.getGunData(entity);
      Vec3 var10000;
      if (gunData != null && this.level().isClientSide) {
         Vec3 baseVelocity = this.getShootVec(entity, 1.0F).normalize().scale(gunData.get(GunProp.VELOCITY).doubleValue());
         Vec3 launchVelocity = gunData.get(GunProp.ADD_SHOOTER_DELTA_MOVEMENT) ? baseVelocity.add(this.getDeltaMovement()) : baseVelocity;
         Level var6 = this.level();
         Intrinsics.checkNotNullExpressionValue(var6, "level(...)");
         Vec3 var10001 = this.getShootPosForHud(entity, 1.0F);
         Vec3 var10002 = launchVelocity.normalize();
         Intrinsics.checkNotNullExpressionValue(var10002, "normalize(...)");
         var10000 = ProjectileCalculator.calculatePreciseImpactPoint(var6, var10001, var10002, launchVelocity.length(), -this.getProjectileGravity(entity));
      } else {
         Vec3 baseVelocity = Vec3.ZERO;
         Intrinsics.checkNotNull(baseVelocity);
         var10000 = baseVelocity;
      }

      return var10000;
   }

   @NotNull
   public final Vec3 getShootPos(@Nullable Entity entity, float ticks) {
      int seatIndex = this.getSeatIndex(entity);
      String var10000 = this.getGunName(seatIndex);
      if (var10000 != null) {
         String name = var10000;
         int $i$a$_let_VehicleEntity$getShootPos$1 = 0;
         if (StringsKt.startsWith(name, "AircraftStore:", false)) {
            Vec3 var8 = AircraftArmamentManager.activeLaunchPosition(this, name, ticks);
            if (var8 != null) {
               int $i$a$_let_VehicleEntity$getShootPos$1$1 = 0;
               return var8;
            }
         }
      }

      GunData data = this.getGunData(seatIndex);
      if (data != null) {
         Vec3 vec3 = this.attachmentPosition(data.firePositionAttachment(), ticks);
         if (vec3 != null) {
            int $i$a$_let_VehicleEntity$getShootPos$2 = 0;
            return vec3;
         } else {
            vec3 = data.firePosition();
            Vector4d worldPosition = this.transformPosition(
               this.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), ticks), vec3.x, vec3.y, vec3.z
            );
            return new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
         }
      } else {
         Vec3 var14 = this.getEyePosition(ticks);
         Intrinsics.checkNotNullExpressionValue(var14, "getEyePosition(...)");
         return var14;
      }
   }

   @NotNull
   public final Vec3 getShootPos(@NotNull String weaponName, float ticks) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      if (StringsKt.startsWith(weaponName, "AircraftStore:", false)) {
         Vec3 data = AircraftArmamentManager.activeLaunchPosition(this, weaponName, ticks);
         if (data != null) {
            int $i$a$_let_VehicleEntity$getShootPos$3 = 0;
            return data;
         }
      }

      GunData data = this.getGunData(weaponName);
      if (data != null) {
         Vec3 vec3 = this.attachmentPosition(data.firePositionAttachment(), ticks);
         if (vec3 != null) {
            int $i$a$_let_VehicleEntity$getShootPos$4 = 0;
            return vec3;
         } else {
            vec3 = data.firePosition();
            Vector4d worldPosition = this.transformPosition(
               this.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), ticks), vec3.x, vec3.y, vec3.z
            );
            return new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
         }
      } else {
         Vec3 var10000 = this.getEyePosition(ticks);
         Intrinsics.checkNotNullExpressionValue(var10000, "getEyePosition(...)");
         return var10000;
      }
   }

   @Nullable
   public final VehicleMuzzleFrame resolveMuzzleFrame(@Nullable Entity entity, float partialTicks) {
      int seatIndex = this.getSeatIndex(entity);
      int weaponIndex = this.getSelectedWeapon(seatIndex);
      String var10000 = this.getGunName(seatIndex, weaponIndex);
      if (var10000 == null) {
         return null;
      } else {
         String weaponName = var10000;
         GunData var11 = this.getGunData(weaponName);
         if (var11 == null) {
            return null;
         } else {
            GunData data = var11;
            if (this.computed().getPassengerWeaponStationBinding() != null
               && seatIndex == this.getPassengerWeaponStationControllerIndex()
               && !this.isPassengerWeaponStationWeapon(seatIndex, weaponIndex)
               && this.usesPassengerStationFrame(data)) {
               if (STATION_FRAME_REUSE_REPORTED.add(this.getType() + "|" + weaponName)) {
                  Mod.LOGGER
                     .error(
                        "Vehicle {} seat {}: weapon '{}' is authored on the weapon station's frame ({}) but is not the station's weapon; it cannot fire",
                        this.getType(),
                        seatIndex,
                        weaponName,
                        data.get(GunProp.SHOOT_POS).getTransform()
                     );
               }

               return null;
            } else {
               Vec3 position = this.getShootPos(entity, partialTicks);
               Vec3 direction = this.getShootVec(entity, partialTicks);
               Vec3 effectPosition = this.getShootEffectPos(entity, partialTicks);
               Vec3 effectDirection = this.getShootEffectVec(entity, partialTicks);
               return new VehicleMuzzleFrame(
                  weaponName, position, direction, effectPosition, effectDirection, this.resolveShotFrameReference(weaponName, data, partialTicks)
               );
            }
         }
      }
   }

   private final boolean usesPassengerStationFrame(GunData data) {
      String transform = data.get(GunProp.SHOOT_POS).getTransform();
      return Intrinsics.areEqual(transform, "WeaponStation") || Intrinsics.areEqual(transform, "WeaponStationBarrel");
   }

   @Nullable
   public final VehicleMuzzleFrame resolveMuzzleFrame(@NotNull String weaponName, float partialTicks) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      GunData var10000 = this.getGunData(weaponName);
      if (var10000 == null) {
         return null;
      } else {
         GunData data = var10000;
         Vec3 position = this.getShootPos(weaponName, partialTicks);
         Vec3 direction = this.getShootVec(weaponName, partialTicks);
         Vec3 effectPosition = this.getShootEffectPos(weaponName, partialTicks);
         Vec3 effectDirection = this.getShootEffectVec(weaponName, partialTicks);
         return new VehicleMuzzleFrame(
            weaponName, position, direction, effectPosition, effectDirection, this.resolveShotFrameReference(weaponName, data, partialTicks)
         );
      }
   }

   private final ShotFrameReference resolveShotFrameReference(String weaponName, GunData data, float partialTicks) {
      VehicleAttachmentSnapshot snapshot = this.getVehicleAttachmentSnapshot(partialTicks);
      return new ShotFrameReference(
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
      );
   }

   @NotNull
   public final Vec3 getShootPosForHud(@Nullable Entity entity, float ticks) {
      int seatIndex = this.getSeatIndex(entity);
      String var10000 = this.getGunName(seatIndex);
      if (var10000 != null) {
         String name = var10000;
         int $i$a$_let_VehicleEntity$getShootPosForHud$1 = 0;
         if (StringsKt.startsWith(name, "AircraftStore:", false)) {
            Vec3 var8 = AircraftArmamentManager.activeLaunchPosition(this, name, ticks);
            if (var8 != null) {
               int $i$a$_let_VehicleEntity$getShootPosForHud$1$1 = 0;
               return var8;
            }
         }
      }

      GunData data = this.getGunData(seatIndex);
      if (data != null) {
         Vec3 vec3 = this.attachmentPosition(data.get(GunProp.SHOOT_POS).getHudOriginAttachment(), ticks);
         if (vec3 != null) {
            int $i$a$_let_VehicleEntity$getShootPosForHud$2 = 0;
            return vec3;
         } else {
            vec3 = data.firePositionForHud();
            Vector4d worldPosition = this.transformPosition(
               this.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), ticks), vec3.x, vec3.y, vec3.z
            );
            return new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
         }
      } else {
         Vec3 var14 = this.getEyePosition(ticks);
         Intrinsics.checkNotNullExpressionValue(var14, "getEyePosition(...)");
         return var14;
      }
   }

   @NotNull
   public final Vec3 getShootDirectionForHud(@NotNull Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      GunData var10000 = this.getGunData(this.getSeatIndex(entity));
      if (var10000 == null) {
         Vec3 var14 = this.getViewVector(partialTicks);
         Intrinsics.checkNotNullExpressionValue(var14, "getViewVector(...)");
         return var14;
      } else {
         GunData data = var10000;
         Vec3 stringOrVec3 = this.attachmentDirection(data.get(GunProp.SHOOT_POS).getHudDirectionAttachment(), partialTicks);
         if (stringOrVec3 != null) {
            int $i$a$_let_VehicleEntity$getShootDirectionForHud$1 = 0;
            return stringOrVec3;
         } else {
            StringOrVec3 stringOrVec3x = data.fireDirectionForHud();
            if (stringOrVec3x == null) {
               return this.getViewVec(entity, partialTicks);
            } else if (stringOrVec3x.isString()) {
               String var10001 = stringOrVec3x.getString();
               Intrinsics.checkNotNull(var10001);
               return this.getVectorFromString(var10001, partialTicks, this.getSeatIndex(entity));
            } else {
               Vec3 var12 = stringOrVec3x.getVec3();
               Intrinsics.checkNotNull(var12);
               Vec3 vec3 = var12;
               Vector4d worldPosition = this.transformPosition(
                  this.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), partialTicks),
                  vec3.x + stringOrVec3x.getVec3().x,
                  vec3.y + stringOrVec3x.getVec3().y,
                  vec3.z + stringOrVec3x.getVec3().z
               );
               Vector4d worldPositionO = this.transformPosition(
                  this.getTransformFromString(data.get(GunProp.SHOOT_POS).getTransform(), partialTicks), vec3.x, vec3.y, vec3.z
               );
               Vec3 startPos = new Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z);
               Vec3 endPos = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
               Vec3 var13 = startPos.vectorTo(endPos).normalize();
               Intrinsics.checkNotNullExpressionValue(var13, "normalize(...)");
               return var13;
            }
         }
      }
   }

   @Nullable
   public final Vec3 getShootVec(int seatIndex, float ticks) {
      return this.getShootVec(this.getNthEntity(seatIndex), ticks);
   }

   @NotNull
   public final Vec3 getShootVec(@Nullable Entity entity, float partialTicks) {
      GunData data = this.getGunData(this.getSeatIndex(entity));
      Vec3 var10000 = this.attachmentDirection(data != null ? data.fireDirectionAttachment() : null, partialTicks);
      if (var10000 != null) {
         Vec3 it = var10000;
         int $i$a$_let_VehicleEntity$getShootVec$1 = 0;
         return it;
      } else {
         return VehicleVecUtils.INSTANCE.getShootVec(this, entity, partialTicks);
      }
   }

   @NotNull
   public final Vec3 getShootVec(@NotNull String weaponName, float partialTicks) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      GunData data = this.getGunData(weaponName);
      Vec3 var10000 = this.attachmentDirection(data != null ? data.fireDirectionAttachment() : null, partialTicks);
      if (var10000 != null) {
         Vec3 it = var10000;
         int $i$a$_let_VehicleEntity$getShootVec$2 = 0;
         return it;
      } else {
         return VehicleVecUtils.INSTANCE.getShootVec(this, weaponName, partialTicks);
      }
   }

   @NotNull
   public final Vec3 getViewVec(@NotNull Entity entity, float partialTicks) {
      String var6;
      label16: {
         Intrinsics.checkNotNullParameter(entity, "entity");
         GunData data = this.getGunData(this.getSeatIndex(entity));
         if (data != null) {
            ShootPos var10001 = data.get(GunProp.SHOOT_POS);
            if (var10001 != null) {
               var6 = var10001.getViewDirectionAttachment();
               break label16;
            }
         }

         var6 = null;
      }

      Vec3 var10000 = this.attachmentDirection(var6, partialTicks);
      if (var10000 != null) {
         Vec3 it = var10000;
         int $i$a$_let_VehicleEntity$getViewVec$1 = 0;
         return it;
      } else {
         return VehicleVecUtils.INSTANCE.getViewVec(this, entity, partialTicks);
      }
   }

   @Nullable
   public final Vec3 getViewPos(@NotNull Entity entity, float partialTicks) {
      String var6;
      label16: {
         Intrinsics.checkNotNullParameter(entity, "entity");
         GunData data = this.getGunData(this.getSeatIndex(entity));
         if (data != null) {
            ShootPos var10001 = data.get(GunProp.SHOOT_POS);
            if (var10001 != null) {
               var6 = var10001.getViewAttachment();
               break label16;
            }
         }

         var6 = null;
      }

      Vec3 var10000 = this.attachmentPosition(var6, partialTicks);
      if (var10000 != null) {
         Vec3 it = var10000;
         int $i$a$_let_VehicleEntity$getViewPos$1 = 0;
         return it;
      } else {
         return VehicleVecUtils.INSTANCE.getViewPos(this, entity, partialTicks);
      }
   }

   @Nullable
   public final Vec3 getSeekVec(@Nullable Entity entity, float partialTicks) {
      String var6;
      label16: {
         GunData data = this.getGunData(this.getSeatIndex(entity));
         if (data != null) {
            ShootPos var10001 = data.get(GunProp.SHOOT_POS);
            if (var10001 != null) {
               var6 = var10001.getSeekDirectionAttachment();
               break label16;
            }
         }

         var6 = null;
      }

      Vec3 var10000 = this.attachmentDirection(var6, partialTicks);
      if (var10000 != null) {
         Vec3 it = var10000;
         int $i$a$_let_VehicleEntity$getSeekVec$1 = 0;
         return it;
      } else {
         return VehicleVecUtils.INSTANCE.getSeekVec(this, entity, partialTicks);
      }
   }

   @Nullable
   public final Vec3 getSeekVec(int seatIndex, float partialTicks) {
      return this.getSeekVec(this.getNthEntity(seatIndex), partialTicks);
   }

   @NotNull
   public final Vec3 getShootEffectPos(@Nullable Entity entity, float partialTicks) {
      GunData data = this.getGunData(this.getSeatIndex(entity));
      Vec3 var10000 = this.attachmentPosition(data != null ? data.fireEffectAttachment() : null, partialTicks);
      if (var10000 == null) {
         var10000 = this.getShootPos(entity, partialTicks);
      }

      return var10000;
   }

   @NotNull
   public final Vec3 getShootEffectPos(@NotNull String weaponName, float partialTicks) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      GunData data = this.getGunData(weaponName);
      Vec3 var10000 = this.attachmentPosition(data != null ? data.fireEffectAttachment() : null, partialTicks);
      if (var10000 == null) {
         var10000 = this.getShootPos(weaponName, partialTicks);
      }

      return var10000;
   }

   @NotNull
   public final Vec3 getShootEffectVec(@Nullable Entity entity, float partialTicks) {
      GunData data = this.getGunData(this.getSeatIndex(entity));
      Vec3 var10000 = this.attachmentDirection(data != null ? data.fireEffectDirectionAttachment() : null, partialTicks);
      if (var10000 == null) {
         var10000 = this.getShootVec(entity, partialTicks);
      }

      return var10000;
   }

   @NotNull
   public final Vec3 getShootEffectVec(@NotNull String weaponName, float partialTicks) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      GunData data = this.getGunData(weaponName);
      Vec3 var10000 = this.attachmentDirection(data != null ? data.fireEffectDirectionAttachment() : null, partialTicks);
      if (var10000 == null) {
         var10000 = this.getShootVec(weaponName, partialTicks);
      }

      return var10000;
   }

   @Nullable
   public final Vec3 getSeekPos(@Nullable Entity entity, float partialTicks) {
      GunData var10000 = this.getGunData(this.getSeatIndex(entity));
      if (var10000 == null) {
         return null;
      } else {
         GunData data = var10000;
         return this.attachmentPosition(data.get(GunProp.SHOOT_POS).getSeekAttachment(), partialTicks);
      }
   }

   private final Vec3 attachmentPosition(String name, float partialTicks) {
      if (name != null) {
         int $i$a$_takeIf_VehicleEntity$attachmentPosition$frame$1 = 0;
         String var10000 = !StringsKt.isBlank(name) ? name : null;
         if (var10000 != null) {
            String frame = var10000;
            VehicleAttachmentSnapshot var7 = this.getVehicleAttachmentSnapshot(partialTicks);
            Vec3 var10002 = Vec3.ZERO;
            Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
            return var7.point(frame, var10002);
         }
      }

      return null;
   }

   private final Vec3 attachmentDirection(String name, float partialTicks) {
      if (name != null) {
         int $i$a$_takeIf_VehicleEntity$attachmentDirection$frame$1 = 0;
         String var10000 = !StringsKt.isBlank(name) ? name : null;
         if (var10000 != null) {
            String frame = var10000;
            Vec3 var9 = this.getVehicleAttachmentSnapshot(partialTicks).direction(frame, new Vec3(0.0, 0.0, 1.0));
            if (var9 == null) {
               return null;
            }

            Vec3 direction = var9;
            int $i$a$_takeIf_VehicleEntity$attachmentDirection$1 = 0;
            Vec3 var10 = direction.lengthSqr() > 1.0E-12 ? direction : null;
            return var10 != null ? var10.normalize() : null;
         }
      }

      return null;
   }

   @Nullable
   public final Entity getPlayerLookAtEntityOnVehicle(@NotNull Entity shooter, double entityReach, float partialTick) {
      Intrinsics.checkNotNullParameter(shooter, "shooter");
      Vec3 eye = this.getShootPosForHud(shooter, partialTick);
      double distance = entityReach * entityReach;
      HitResult hitResult = TraceTool.pickNew(eye, 512.0, this);
      Vec3 viewVec = this.getViewVec(shooter, partialTick);
      Vec3 toVec = eye.add(viewVec.x * entityReach, viewVec.y * entityReach, viewVec.z * entityReach);
      AABB aabb = this.getBoundingBox().expandTowards(viewVec.scale(entityReach)).inflate(1.0);
      EntityHitResult entityHitResult = ProjectileUtil.getEntityHitResult(
         this, eye, toVec, aabb, _a0 -> VehicleEntity.getPlayerLookAtEntityOnVehicle$lambda$129(shooter, _a0), distance
      );
      if (entityHitResult != null) {
         hitResult = (HitResult)entityHitResult;
      }

      Intrinsics.checkNotNull(hitResult);
      return hitResult.getType() == Type.ENTITY && entityHitResult != null ? entityHitResult.getEntity() : null;
   }

   public final float getProjectileVelocity(@Nullable Entity entity) {
      return this.getProjectileVelocity(this.getGunData(this.getSeatIndex(entity)));
   }

   public final float getProjectileVelocity(int seatIndex) {
      return this.getProjectileVelocity(this.getGunData(seatIndex));
   }

   public final float getProjectileVelocity(@NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      return this.getProjectileVelocity(this.getGunData(weaponName));
   }

   public final float getProjectileVelocity(@Nullable GunData gunData) {
      return gunData != null ? (float)gunData.get(GunProp.VELOCITY).doubleValue() : 25.0F;
   }

   public final float getProjectileGravity(@Nullable Entity entity) {
      GunData var10000 = this.getGunData(this.getSeatIndex(entity));
      if (var10000 == null) {
         return 0.0F;
      } else {
         GunData gunData = var10000;
         return (float)gunData.get(GunProp.GRAVITY).doubleValue();
      }
   }

   public final float getProjectileGravity(int seatIndex) {
      GunData var10000 = this.getGunData(seatIndex);
      if (var10000 == null) {
         return 0.0F;
      } else {
         GunData gunData = var10000;
         return (float)gunData.get(GunProp.GRAVITY).doubleValue();
      }
   }

   public final float getProjectileGravity(@NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      GunData var10000 = this.getGunData(weaponName);
      if (var10000 == null) {
         return 0.0F;
      } else {
         GunData gunData = var10000;
         return (float)gunData.get(GunProp.GRAVITY).doubleValue();
      }
   }

   public final float getProjectileGravity(@Nullable GunData gunData) {
      return gunData == null ? 0.0F : (float)gunData.get(GunProp.GRAVITY).doubleValue();
   }

   public final float getProjectileSpread(@Nullable Entity entity) {
      GunData var10000 = this.getGunData(this.getSeatIndex(entity));
      if (var10000 == null) {
         return 0.5F;
      } else {
         GunData gunData = var10000;
         return (float)gunData.get(GunProp.SPREAD).doubleValue();
      }
   }

   public final float getProjectileSpread(int seatIndex) {
      GunData var10000 = this.getGunData(seatIndex);
      if (var10000 == null) {
         return 0.5F;
      } else {
         GunData gunData = var10000;
         return (float)gunData.get(GunProp.SPREAD).doubleValue();
      }
   }

   public final float getProjectileSpread(@NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      GunData var10000 = this.getGunData(weaponName);
      if (var10000 == null) {
         return 0.5F;
      } else {
         GunData gunData = var10000;
         return (float)gunData.get(GunProp.SPREAD).doubleValue();
      }
   }

   public final float getProjectileSpread(@Nullable GunData gunData) {
      return gunData == null ? 0.5F : (float)gunData.get(GunProp.SPREAD).doubleValue();
   }

   public final void passengerWeaponAutoAimFormUuid(@Nullable String uuid, @NotNull LivingEntity pLiving) {
      Intrinsics.checkNotNullParameter(pLiving, "pLiving");
      Level var10000 = this.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      Entity target = EntityFindUtil.findEntity(var10000, uuid);
      if (target != null) {
         if (target.getVehicle() != null) {
            target = target.getVehicle();
         }

         Intrinsics.checkNotNull(target);
         Vec3 targetPos = target.getBoundingBox().getCenter();
         Vec3 targetVel = target.getDeltaMovement();
         if (target instanceof LivingEntity) {
            double gravity = ((LivingEntity)target).getAttributeValue((Attribute)ForgeMod.ENTITY_GRAVITY.get());
            targetVel = targetVel.add(0.0, gravity, 0.0);
         }

         if (target instanceof Player) {
            targetVel = targetVel.multiply(2.0, 1.0, 2.0);
         }

         Vec3 var9 = this.getShootPos((Entity)pLiving, 1.0F)
            .subtract(this.getShootVec((Entity)pLiving, 1.0F).scale(this.getShootPos((Entity)pLiving, 1.0F).distanceTo(pLiving.position())));
         Intrinsics.checkNotNullExpressionValue(var9, "subtract(...)");
         Intrinsics.checkNotNull(targetPos);
         Intrinsics.checkNotNull(targetVel);
         Vec3 targetVec = RangeTool.calculateFiringSolution(
            var9, targetPos, targetVel, this.getProjectileVelocity((Entity)pLiving), this.getProjectileGravity((Entity)pLiving)
         );
         this.passengerWeaponAutoAimFormVector(targetVec);
      }
   }

   public final void passengerWeaponAutoAimFormVector(@NotNull Vec3 shootVec) {
      Intrinsics.checkNotNullParameter(shootVec, "shootVec");
      float ySpeed = this.getPassengerWeaponYSpeed();
      float xSpeed = this.getPassengerWeaponXSpeed();
      float diffY = (float)Mth.wrapDegrees(
         -VehicleVecUtils.getYRotFromVector(shootVec) + VehicleVecUtils.getYRotFromVector(this.getPassengerWeaponStationVector(1.0F))
      );
      float diffX = (float)Mth.wrapDegrees(
         -VehicleVecUtils.getXRotFromVector(shootVec) + VehicleVecUtils.getXRotFromVector(this.getPassengerWeaponStationVector(1.0F))
      );
      this.turretTurnSound(diffX, diffY, 0.95F);
      float pitch = Mth.clamp(this.gunXRot + Mth.clamp(diffX, -xSpeed, xSpeed), -this.getPassengerWeaponMaxPitch(), -this.getPassengerWeaponMinPitch());
      float yaw = Mth.clamp(this.gunYRot - Mth.clamp(diffY, -ySpeed, ySpeed), -this.getPassengerWeaponMaxYaw(), -this.getPassengerWeaponMinYaw());
      float[] stopped = this.stopPassengerWeaponSlew(this.gunYRot, this.gunXRot, yaw, pitch);
      this.gunXRot = stopped[1];
      this.gunYRot = stopped[0];
   }

   public final void adjustWeaponControllerAngle() {
      Entity entity = this.getNthEntity(this.getPassengerWeaponStationControllerIndex());
      Vec3 pos = this.getPassengerWeaponStationBarrelPosition();
      if (entity != null && pos != null) {
         Vec3 aimPos = this.getBoundingBox().getCenter().add(entity.getViewVector(1.0F).scale(512.0));
         Matrix4d transform = this.getGunTransform(1.0F);
         Vector4d worldPosition = this.transformPosition(transform, pos.x, pos.y, pos.z);
         Vec3 aimVec = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z).vectorTo(aimPos);
         Intrinsics.checkNotNull(aimVec);
         this.passengerWeaponAutoAimFormVector(aimVec);
      }

      if (entity == null) {
         this.gunYRot = this.gunYRot + this.turretYRotLock;
      }
   }

   public void destroy() {
      this.vehicleDestructionLifecycleService.destroyBase();
   }

   public boolean allowsTurretEjection() {
      return true;
   }

   public final void destroy(@NotNull VehicleDestructionContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      this.vehicleDestructionLifecycleService.destroy(context);
   }

   public final boolean deathFireball() {
      return this.computed().getDeathChargeKg() > 0.0 && TntBlast.active(this.computed().getDeathChargeKg());
   }

   @NotNull
   public final VehicleDestructionContext defaultDestructionContext() {
      VehicleDestructionContext var10000 = VehicleDestructionContext.builder()
         .directSource(this)
         .attacker(this.getLastAttacker())
         .explosionCause(Mod.Companion.loc("vehicle_destruction"))
         .wreckVisual(ForgeRegistries.ENTITY_TYPES.getKey(this.getType()))
         .build();
      Intrinsics.checkNotNullExpressionValue(var10000, "build(...)");
      return var10000;
   }

   public final void vehicleExplosion(@NotNull DestroyInfo destroyInfo) {
      Intrinsics.checkNotNullParameter(destroyInfo, "destroyInfo");
      this.vehicleDestructionLifecycleService.vehicleExplosion(destroyInfo);
   }

   public final void vehicleExplosion(@NotNull DestroyInfo destroyInfo, @NotNull VehicleDestructionContext context) {
      Intrinsics.checkNotNullParameter(destroyInfo, "destroyInfo");
      Intrinsics.checkNotNullParameter(context, "context");
      this.vehicleDestructionLifecycleService.vehicleExplosion(destroyInfo, context);
   }

   @NotNull
   public final CustomExplosion.Builder createCustomExplosion() {
      return new CustomExplosion.Builder(this).tntEquivalent(0.0).attacker(this.getLastAttacker());
   }

   @NotNull
   public final CustomExplosion.Builder createCustomExplosion(@NotNull VehicleDestructionContext context) {
      Intrinsics.checkNotNullParameter(context, "context");
      Entity var10000 = context.directSource();
      if (var10000 == null) {
         var10000 = this;
      }

      Entity directSource = var10000;
      CustomExplosion.Builder var3 = new CustomExplosion.Builder(directSource).source(directSource).attacker(context.attacker());
      Vec3 var10001 = context.gameplayPosition();
      if (var10001 == null) {
         var10001 = new Vec3(this.getX(), this.getEyeY(), this.getZ());
      }

      return var3.position(var10001).tntEquivalent(0.0);
   }

   protected final void crashPassengers() {
      for (Entity entity : this.getPassengers()) {
         if (entity instanceof LivingEntity) {
            LivingEntity var10000 = (LivingEntity)VehicleConfig.AIR_CRASH_EXPLOSION_COUNT.get();
            Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
            int var3 = ((Number)var10000).intValue();

            for (int var4 = 0; var4 < var3; var4++) {
               int $i$a$_repeat_VehicleEntity$crashPassengers$1 = 0;
               Entity tempAttacker = entity == this.getLastAttacker() ? null : this.getLastAttacker();
               ((LivingEntity)entity).invulnerableTime = 0;
               var10000 = (LivingEntity)entity;
               RegistryAccess var10001 = this.level().registryAccess();
               Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
               var10000.hurt(
                  ModDamageTypes.causeAirCrashDamage(var10001, null, tempAttacker), ((Number)VehicleConfig.AIR_CRASH_EXPLOSION_DAMAGE.get()).intValue()
               );
            }
         }
      }
   }

   public final void invokeCrashPassengers$superbwarfare() {
      this.crashPassengers();
   }

   protected final void explodePassengers() {
      for (Entity entity : this.getPassengers()) {
         if (entity instanceof LivingEntity) {
            LivingEntity var10000 = (LivingEntity)VehicleConfig.SELF_EXPLOSION_COUNT.get();
            Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
            int var3 = ((Number)var10000).intValue();

            for (int var4 = 0; var4 < var3; var4++) {
               int $i$a$_repeat_VehicleEntity$explodePassengers$1 = 0;
               Entity tempAttacker = entity == this.getLastAttacker() ? null : this.getLastAttacker();
               ((LivingEntity)entity).invulnerableTime = 0;
               var10000 = (LivingEntity)entity;
               RegistryAccess var10001 = this.level().registryAccess();
               Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
               var10000.hurt(
                  ModDamageTypes.causeVehicleExplosionDamage(var10001, null, tempAttacker), ((Number)VehicleConfig.SELF_EXPLOSION_DAMAGE.get()).intValue()
               );
            }
         }
      }
   }

   public final void invokeExplodePassengers$superbwarfare() {
      this.explodePassengers();
   }

   public final double sampleTurretWreckImpulseNoise$superbwarfare() {
      return super.random.triangle(0.0, 0.20673);
   }

   public final void applyTrackGroundMotion$superbwarfare(@NotNull EngineInfo.Track engineInfo) {
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      this.vehicleGroundMotionService.stepTrack(engineInfo);
   }

   public final void applyWheelGroundMotion$superbwarfare(@NotNull EngineInfo.Wheel engineInfo) {
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      this.vehicleGroundMotionService.stepWheel(engineInfo);
   }

   public void travel() {
      this.vehicleFlightController.beginTick();
      if (super.passengers.isEmpty()) {
         VehicleExternalDriver externalDriver = VehicleExternalDriver.Companion.of(this);
         if (externalDriver != null) {
            externalDriver.applyControls(this);
         } else {
            this.processInput((short)0);
            this.setMouseMoveSpeedX(0.0F);
            this.setMouseMoveSpeedY(0.0F);
         }
      }

      DefaultVehicleData computed = this.computed();
      EngineType engineType = computed.getEngineType();
      boolean hadEngineInfo = this.engineInfo != null;
      boolean engineConfigurationChanged = this.vehicleEngineRuntime.bind(computed, engineType, computed.getEngineInfo(), this.engineInfo);
      if (engineConfigurationChanged) {
         this.engineInfo = this.vehicleEngineRuntime.getEngine();
      }

      this.tickFixedWingLandingGear();
      this.tickFixedWingWingSweep();
      if (!this.isWreck()
         || this.getVehicleType() != VehicleType.AIRPLANE && this.getVehicleType() != VehicleType.HELICOPTER
         || !this.vehicleFlightController.apply(null)) {
         FixedWingFlightStrategyProvider strategy = this instanceof FixedWingFlightStrategyProvider ? (FixedWingFlightStrategyProvider)this : null;
         FixedWingFlightStrategy fixedWingStrategy = strategy != null ? strategy.createFixedWingFlightStrategy(this) : null;
         if (fixedWingStrategy == null || !this.vehicleFlightController.apply(fixedWingStrategy)) {
            if (computed.getDriveAuthority() || engineType != EngineType.WHEEL && engineType != EngineType.TRACK && engineType != EngineType.WHEELCHAIR) {
               if (engineType == EngineType.EMPTY) {
                  this.vehicleFlightController.apply(null);
               } else if (engineType == EngineType.FIXED) {
                  this.vehicleFlightController.apply(null);
                  this.fixedEngine();
               } else {
                  VehicleFlightStrategy strategyx = this.resolveVehicleFlightStrategy();
                  if (!this.vehicleFlightController.apply(strategyx)) {
                     if (hadEngineInfo && !engineConfigurationChanged) {
                        if (this.engineInfo != null) {
                           this.engineInfo.work(this);
                        }
                     }
                  }
               }
            } else {
               Vec3 motion = this.getDeltaMovement();
               this.setDeltaMovement(new Vec3(0.0, motion.y, 0.0));
               this.setTargetSpeed(0.0);
               this.setPower(0.0F);
               this.vehicleFlightController.apply(null);
            }
         }
      }
   }

   @Nullable
   public final VehicleFlightStrategy resolveVehicleFlightStrategy() {
      VehicleFlightStrategyProvider var10000 = this instanceof VehicleFlightStrategyProvider ? (VehicleFlightStrategyProvider)this : null;
      if ((this instanceof VehicleFlightStrategyProvider ? (VehicleFlightStrategyProvider)this : null) != null) {
         VehicleFlightStrategy var1 = var10000.createVehicleFlightStrategy(this);
         if (var1 != null) {
            return var1;
         }
      }

      return (this instanceof FixedWingFlightStrategyProvider ? (FixedWingFlightStrategyProvider)this : null) != null
         ? (this instanceof FixedWingFlightStrategyProvider ? (FixedWingFlightStrategyProvider)this : null).createFixedWingFlightStrategy(this)
         : null;
   }

   public final boolean isFixedWingFlightVehicle() {
      return this instanceof FixedWingFlightStrategyProvider;
   }

   public final boolean hasFixedWingLandingGear() {
      if (!this.isFixedWingFlightVehicle()) {
         return false;
      } else {
         JsonElement var10000 = this.computed().getEngineInfo().get("HasGear");
         if (var10000 == null) {
            return false;
         } else {
            JsonElement value = var10000;
            return value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean() && value.getAsBoolean();
         }
      }
   }

   public final boolean requestFixedWingLandingGearToggle(@NotNull Player operator) {
      Intrinsics.checkNotNullParameter(operator, "operator");
      if (!this.level().isClientSide
         && !this.isWreck()
         && operator.isAlive()
         && operator.getVehicle() == this
         && this.getSeatIndex((Entity)operator) == 0
         && this.hasFixedWingLandingGear()
         && this.vehicleActionController.allowsMovement()
         && this.vehicleActionController.allowsFire()
         && FixedWingLandingGear.canToggle(this.getSynchedGearRot(), this.onGround(), this.getGearUp())) {
         this.setGearUp(!this.getGearUp());
         return true;
      } else {
         return false;
      }
   }

   private final void tickFixedWingLandingGear() {
      if (this.isFixedWingFlightVehicle()) {
         boolean available = this.hasFixedWingLandingGear();
         if (!this.level().isClientSide) {
            boolean var10000;
            label60: {
               float var3 = this.getSynchedGearRot();
               if (!Float.isInfinite(var3) && !Float.isNaN(var3)) {
                  var3 = this.getSynchedGearRot();
                  if (0.0F <= var3 ? var3 <= 1.0F : false) {
                     var10000 = true;
                     break label60;
                  }
               }

               var10000 = false;
            }

            boolean valid = var10000;
            if (!available || !valid) {
               this.setGearUp(false);
            }

            this.setSynchedGearRot(available ? FixedWingLandingGear.nextFraction(this.getSynchedGearRot(), this.getGearUp(), this.onGround()) : 0.0F);
         }

         float var10001;
         label49: {
            if (available) {
               float var4 = this.getSynchedGearRot();
               if (!Float.isInfinite(var4) && !Float.isNaN(var4)) {
                  var10001 = RangesKt.coerceIn(this.getSynchedGearRot(), 0.0F, 1.0F);
                  break label49;
               }
            }

            var10001 = 0.0F;
         }

         this.gearRot = var10001;
      }
   }

   @Nullable
   public final FixedWingSweepProfile fixedWingSweepProfile() {
      VehicleFlightStrategy var1 = this.resolveVehicleFlightStrategy();
      FixedWingFlightStrategy var10000 = var1 instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)var1 : null;
      if ((var1 instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)var1 : null) != null) {
         FixedWingHandlingProfile var2 = var10000.getHandling();
         if (var2 != null) {
            return var2.getWingSweep();
         }
      }

      return null;
   }

   public final boolean hasVariableWingSweep() {
      return this.fixedWingSweepProfile() != null;
   }

   public final boolean isWingSweepSwept() {
      Object var10000 = super.entityData.get(WING_SWEEP_SWEPT);
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Boolean)var10000;
   }

   public final boolean requestFixedWingWingSweepToggle(@NotNull Player operator) {
      Intrinsics.checkNotNullParameter(operator, "operator");
      FixedWingSweepProfile var10000 = this.fixedWingSweepProfile();
      if (var10000 == null) {
         return false;
      } else {
         FixedWingSweepProfile profile = var10000;
         if (!this.level().isClientSide
            && !this.isWreck()
            && operator.isAlive()
            && operator.getVehicle() == this
            && this.getSeatIndex((Entity)operator) == 0
            && this.vehicleActionController.allowsMovement()
            && FixedWingWingSweep.canToggle(this.getSynchedWingSweep())) {
            boolean targetSwept = !this.isWingSweepSwept();
            this.setWingSweepSwept(targetSwept);
            this.level().playSound(null, this, targetSwept ? SoundEvents.PISTON_EXTEND : SoundEvents.PISTON_CONTRACT, this.getSoundSource(), 0.65F, 0.72F);
            double targetDegrees = targetSwept ? profile.getMaxSweepDegrees() : profile.getMinSweepDegrees();
            String var11;
            if (java.lang.Math.abs(targetDegrees - java.lang.Math.rint(targetDegrees)) < 0.05) {
               var11 = (int)java.lang.Math.rint(targetDegrees) + "°";
            } else {
               Locale var8 = Locale.ROOT;
               String var9 = "%.1f°";
               Object[] var10 = new Object[]{targetDegrees};
               var11 = String.format(var8, var9, Arrays.copyOf(var10, var10.length));
               Intrinsics.checkNotNullExpressionValue(var11, "format(...)");
            }

            String degText = var11;
            String notice = targetSwept ? "Wings sweeping back (" + degText + ")" : "Wings extending (" + degText + ")";
            operator.displayClientMessage((Component)Component.literal(notice), true);
            return true;
         } else {
            return false;
         }
      }
   }

   private final void tickFixedWingWingSweep() {
      if (this.isFixedWingFlightVehicle()) {
         FixedWingSweepProfile profile = this.fixedWingSweepProfile();
         boolean available = profile != null;
         if (!this.level().isClientSide) {
            float previous = this.getSynchedWingSweep();
            boolean valid = !Float.isInfinite(previous) && !Float.isNaN(previous) && (0.0F <= previous ? previous <= 1.0F : false);
            if (!available || !valid) {
               this.setWingSweepSwept(false);
            }

            float var10000;
            if (available) {
               boolean var10001 = this.isWingSweepSwept();
               Intrinsics.checkNotNull(profile);
               var10000 = FixedWingWingSweep.nextFraction(previous, var10001, (float)profile.getTravelPerTick());
            } else {
               var10000 = 0.0F;
            }

            float next = var10000;
            this.setSynchedWingSweep(next);
            if (available && valid && !this.isWreck() && (previous < 1.0F && next == 1.0F || previous > 0.0F && next == 0.0F)) {
               this.level().playSound(null, this, SoundEvents.IRON_TRAPDOOR_CLOSE, this.getSoundSource(), 0.3F, 0.75F);
            }
         }

         float var7;
         label66: {
            if (available) {
               float var6 = this.getSynchedWingSweep();
               if (!Float.isInfinite(var6) && !Float.isNaN(var6)) {
                  var7 = RangesKt.coerceIn(this.getSynchedWingSweep(), 0.0F, 1.0F);
                  break label66;
               }
            }

            var7 = 0.0F;
         }

         this.wingSweep = var7;
      }
   }

   @NotNull
   public final VehicleFlightInstrumentSnapshot getVehicleFlightInstrumentSnapshot(float partialTicks) {
      return this.vehicleFlightController.snapshot(partialTicks);
   }

   @NotNull
   public final VehicleFlightInstrumentSnapshot getVehicleFlightPresentationSnapshot(float partialTicks) {
      return this.vehicleFlightController.presentationSnapshot(partialTicks);
   }

   @Nullable
   public final FixedWingControlSurfaceSnapshot getVehicleFlightControlSurfaceSnapshot(float partialTicks) {
      if (this.level().isClientSide && FarVehicleCopies.isCopy(this)) {
         FarVehiclePresentation var3 = FarVehicleCopies.frame(this);
         if (var3 != null) {
            FarFixedWingVisualState var4 = var3.getFixedWingControls();
            if (var4 != null) {
               return new FixedWingControlSurfaceSnapshot(
                  var4.getServerTick(),
                  var4.getElevator(),
                  var4.getAileron(),
                  var4.getRudder(),
                  var4.getAirbrake(),
                  RangesKt.coerceIn((float)var4.getThrottle(), 0.0F, 1.0F),
                  var4.getAfterburner(),
                  false,
                  128,
                  null
               );
            }
         }

         return null;
      } else {
         return this.vehicleFlightController.controlSurfacePresentationSnapshot(partialTicks);
      }
   }

   public final boolean getFlightStrategyOwnsAttitudeThisTick() {
      return this.vehicleFlightController.getStrategyOwnsAttitudeThisTick();
   }

   @NotNull
   public final String readVehicleFlightInstrumentPayload() {
      Object var10000 = super.entityData.get(VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT);
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (String)var10000;
   }

   public final void publishVehicleFlightInstrumentPayload(@NotNull String payload) {
      Intrinsics.checkNotNullParameter(payload, "payload");
      this.publishTextSnapshot(VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT, "vehicle_flight_snapshot", payload);
   }

   public final void applyVehicleFlightMotion(@NotNull Vec3 motion, boolean clientTelemetry) {
      Intrinsics.checkNotNullParameter(motion, "motion");
      if (!this.isFixedWingFlightVehicle() || this.hasFiniteFixedWingMotion(motion)) {
         this.setDeltaMovement(motion);
         this.deltaMovementO = motion;
         double horizontal = motion.horizontalDistance();
         this.lastTickSpeed = horizontal;
         this.lastTickVerticalSpeed = motion.y;
         if (clientTelemetry) {
            this.absoluteSpeedO = horizontal;
            this.absoluteSpeedLerp = horizontal;
            this.absoluteSpeed = horizontal;
         }
      }
   }

   public final void applyVehicleFlightAttitude(float yaw, float pitch, float bodyRoll) {
      if (Float.isInfinite(yaw) || Float.isNaN(yaw) || Float.isInfinite(pitch) || Float.isNaN(pitch) || Float.isInfinite(bodyRoll) || Float.isNaN(bodyRoll)) {
         int $i$a$_require_VehicleEntity$applyVehicleFlightAttitude$1 = 0;
         String var11 = "Flight attitude must be finite";
         throw new IllegalArgumentException(var11.toString());
      } else {
         if (this.level().isClientSide) {
            super.yRotO = this.getYRot();
            super.xRotO = this.getXRot();
            this.prevRoll = this.roll;
         }

         int $i$f$withBoundsBatch = 0;
         int var6 = this.boundsBatch++;

         try {
            int $i$a$_withBoundsBatch_VehicleEntity$applyVehicleFlightAttitude$2 = 0;
            this.setYRot(yaw);
            this.setXRot(pitch);
            this.setZRot(bodyRoll);
            if (this.isFixedWingFlightVehicle() || this.getVehicleType() == VehicleType.HELICOPTER) {
               this.setYRot(VehicleFlightAttitude.INSTANCE.wrap(this.getYRot()));
               this.setXRot(VehicleFlightAttitude.INSTANCE.wrap(this.getXRot()));
               this.setZRot(VehicleFlightAttitude.INSTANCE.wrap(this.roll));
               super.yRotO = VehicleFlightAttitude.INSTANCE.alignedPrevious(super.yRotO, this.getYRot());
               super.xRotO = VehicleFlightAttitude.INSTANCE.alignedPrevious(super.xRotO, this.getXRot());
               this.prevRoll = VehicleFlightAttitude.INSTANCE.alignedPrevious(this.prevRoll, this.roll);
            }
         } finally {
            this.boundsBatch += -1;
            if (this.boundsBatch == 0 && this.boundsPending) {
               this.boundsPending = false;
               this.refreshPhysicalCollisionBounds();
            }
         }
      }
   }

   public boolean usesRotorCoupledHelicopterControls() {
      return false;
   }

   public final float helicopterEngineLoad() {
      float p = java.lang.Math.abs(this.getPower());
      return RangesKt.coerceIn(this.usesRotorCoupledHelicopterControls() ? p / 0.12F : p, 0.0F, 1.0F);
   }

   public final long getRotorCoupledHelicopterControlEpoch() {
      return this.rotorCoupledHelicopterControlEpoch;
   }

   public final short getVehicleFlightControlBits() {
      return this.getVehicleInputBits();
   }

   private final void clearFlightPilotControls() {
      this.clearFixedWingPilotControls();
      if (!this.level().isClientSide && this.usesRotorCoupledHelicopterControls()) {
         this.processInput((short)0);
         this.mouseInput(0.0, 0.0);
         this.setHoverMode(false);
         this.rotorCoupledHelicopterControlEpoch = this.rotorCoupledHelicopterControlEpoch == Long.MAX_VALUE
            ? 0L
            : this.rotorCoupledHelicopterControlEpoch + 1L;
      }
   }

   public final boolean prepareRotorCoupledHelicopterDrive() {
      if (!this.level().isClientSide && this.usesRotorCoupledHelicopterControls()) {
         EngineInfo var3 = this.engineInfo;
         EngineInfo.Helicopter var10000 = var3 instanceof EngineInfo.Helicopter ? (EngineInfo.Helicopter)var3 : null;
         if ((var3 instanceof EngineInfo.Helicopter ? (EngineInfo.Helicopter)var3 : null) == null) {
            return false;
         } else {
            EngineInfo.Helicopter info = var10000;
            if (!(info instanceof EngineInfo.Aircraft)) {
               double var2 = info.getEnergyCostRate();
               if (!Double.isInfinite(var2) && !Double.isNaN(var2) && !(info.getEnergyCostRate() < 0.0) && !(info.getEnergyCostRate() > 2.147483647E9)) {
                  float var4 = info.getPitchSpeed();
                  if (!Float.isInfinite(var4) && !Float.isNaN(var4)) {
                     float var5 = info.getPitchSpeed();
                     if (0.0F <= var5 ? var5 <= 1.0F : false) {
                        float var6 = info.getYawSpeed();
                        if (!Float.isInfinite(var6) && !Float.isNaN(var6)) {
                           float var7 = info.getYawSpeed();
                           if (0.0F <= var7 ? var7 <= 1.0F : false) {
                              float var8 = info.getRollSpeed();
                              if (!Float.isInfinite(var8) && !Float.isNaN(var8)) {
                                 float var9 = info.getRollSpeed();
                                 if (0.0F <= var9 ? var9 <= 1.0F : false) {
                                    if (this.isInFluidType() && super.tickCount % 4 == 0 && VehicleVecUtils.getSubmergedHeight(this) > 0.5 * this.getBbHeight()
                                       )
                                     {
                                       RegistryAccess var10001 = this.level().registryAccess();
                                       Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
                                       Entity var10002 = this;
                                       Entity var10003 = this.getNthEntity(0);
                                       if (var10003 == null) {
                                          var10003 = this;
                                       }

                                       this.hurt(
                                          ModDamageTypes.causeVehicleStrikeDamage(var10001, var10002, var10003),
                                          6.0F + (float)(20.0 * (this.lastTickSpeed - 0.4) * (this.lastTickSpeed - 0.4))
                                       );
                                       this.crash = true;
                                    }

                                    return !this.isWreck()
                                       && this.getHealth() > 0.1F * this.getMaxHealth()
                                       && this.hasOperationalPower((int)info.getEnergyCostRate());
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public final boolean applyRotorCoupledHelicopterPresentation(double rotorPower, boolean engineDriving) {
      if (!this.level().isClientSide
         && this.usesRotorCoupledHelicopterControls()
         && !Double.isInfinite(rotorPower)
         && !Double.isNaN(rotorPower)
         && (0.0 <= rotorPower ? rotorPower <= 1.0 : false)) {
         EngineInfo startVolume = this.engineInfo;
         EngineInfo.Helicopter var10000 = startVolume instanceof EngineInfo.Helicopter ? (EngineInfo.Helicopter)startVolume : null;
         if ((startVolume instanceof EngineInfo.Helicopter ? (EngineInfo.Helicopter)startVolume : null) == null) {
            return false;
         } else {
            EngineInfo.Helicopter info = var10000;
            if (!(info instanceof EngineInfo.Aircraft)) {
               double gain = info.getEnergyCostRate();
               if (!Double.isInfinite(gain) && !Double.isNaN(gain) && !(info.getEnergyCostRate() < 0.0) && !(info.getEnergyCostRate() > 2.147483647E9)) {
                  if (engineDriving && !this.engineStart) {
                     Float var7 = info.getEngineSoundVolume();
                     float it = var7.floatValue();
                     int $i$a$_takeIf_VehicleEntity$applyRotorCoupledHelicopterPresentation$gain$1 = 0;
                     Float var13 = !Float.isInfinite(it) && !Float.isNaN(it) && it >= 0.0F ? var7 : null;
                     float gainx = var13 != null ? var13 : 0.0F;
                     float startVolumex = RangesKt.coerceAtMost(gainx * 0.12F, 1.0F);
                     if (startVolumex > 0.0F) {
                        this.level().playSound(null, this, info.getEngineStartSound(), this.getSoundSource(), startVolumex, 1.0F);
                     }
                  }

                  this.engineStart = engineDriving;
                  this.engineStartOver = engineDriving && rotorPower > 0.0;
                  this.setPower((float)(rotorPower * 0.12));
                  this.setSynchedPropellerRot(this.getPower());
                  this.advanceHelicopterRotorDegrees(225.0F * this.getSynchedPropellerRot());
                  if (engineDriving) {
                     this.consumeOperationalPower((int)(info.getEnergyCostRate() * rotorPower));
                  }

                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public final void advanceHelicopterRotorDegrees(float stepDegrees) {
      if (!Float.isInfinite(stepDegrees) && !Float.isNaN(stepDegrees)) {
         float next = this.propellerRot + stepDegrees;
         float wrapped = Mth.positiveModulo(next, 360.0F);
         this.propellerRotO += wrapped - next;
         this.propellerRot = wrapped;
      }
   }

   public final boolean applyHelicopterControlLifecycleForFlightStrategy() {
      if (this.level().isClientSide) {
         return false;
      } else {
         EngineInfo var2 = this.engineInfo;
         EngineInfo.Helicopter var10000 = var2 instanceof EngineInfo.Helicopter ? (EngineInfo.Helicopter)var2 : null;
         if ((var2 instanceof EngineInfo.Helicopter ? (EngineInfo.Helicopter)var2 : null) == null) {
            return false;
         } else {
            EngineInfo.Helicopter helicopter = var10000;
            VehicleEngineUtils.helicopterControlLifecycle(this, helicopter);
            return true;
         }
      }
   }

   @NotNull
   public final VehicleFlightInputContext createVehicleFlightInputContext() {
      boolean fixedWing = this.isFixedWingFlightVehicle();
      long var10002 = this.level().getGameTime();
      short var10003 = this.getVehicleInputBits();
      double var10004 = this.getMouseMoveSpeedX();
      double var10005 = this.getMouseMoveSpeedY();
      Vec3 var10006 = this.deltaMovementO;
      Vec3 var10007 = this.getDeltaMovement();
      Intrinsics.checkNotNullExpressionValue(var10007, "getDeltaMovement(...)");
      Vec3 var10008 = this.getViewVector(1.0F);
      Intrinsics.checkNotNullExpressionValue(var10008, "getViewVector(...)");
      Vec3 var10009 = this.getUpVec(1.0F);
      double var10010 = this.getPower();
      ImmutableList var10011 = super.passengers;
      Intrinsics.checkNotNullExpressionValue(super.passengers, "passengers");
      boolean var2 = !((Collection)var10011).isEmpty();
      boolean var10012 = this.isWreck();
      boolean var10013 = this.getHoverMode();
      double var10014 = this.computed().getGravity();
      Vec3 var10015 = this.getDeltaMovement();
      Intrinsics.checkNotNullExpressionValue(var10015, "getDeltaMovement(...)");
      return new VehicleFlightInputContext(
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
         this.forwardInputDown() && !this.backInputDown() ? 1.0 : 0.0,
         -this.getMouseMoveSpeedY(),
         this.rightInputDown() && !this.leftInputDown() ? 1.0 : (this.leftInputDown() && !this.rightInputDown() ? -1.0 : 0.0),
         this.getMouseMoveSpeedX(),
         this.sprintInputDown(),
         this.downInputDown() || this.backInputDown(),
         this.onGround(),
         this.isInFluidType(),
         this.getYRot(),
         this.getXRot(),
         this.roll,
         this.currentFixedWingThrottleAxis(),
         fixedWing ? 0.0 : -this.getMouseMoveSpeedY(),
         fixedWing ? 0.0 : this.getMouseMoveSpeedX(),
         this.rightInputDown() && !this.leftInputDown() ? 1.0 : (this.leftInputDown() && !this.rightInputDown() ? -1.0 : 0.0),
         false,
         this.downInputDown(),
         !fixedWing && this.upInputDown()
      );
   }

   protected void applyUnoccupiedParkingBrake() {
      if (!this.isFixedWingFlightVehicle()) {
         if (!this.level().isClientSide && !this.isWreck()) {
            ImmutableList var10000 = super.passengers;
            Intrinsics.checkNotNullExpressionValue(super.passengers, "passengers");
            if (((Collection)var10000).isEmpty() && VehicleExternalDriver.Companion.of(this) == null) {
               if (!this.computed().getParkingBrakeWhenUnoccupied()) {
                  return;
               }

               if (this.onGround() && !this.isInFluidType()) {
                  this.setForwardInputDown(false);
                  this.setBackInputDown(false);
                  this.setLeftInputDown(false);
                  this.setRightInputDown(false);
                  this.setTargetSpeed(0.0);
                  this.setPower(0.0F);
                  Vec3 motion = this.getDeltaMovement();
                  if (java.lang.Math.abs(motion.x) > 1.0E-4 || java.lang.Math.abs(motion.z) > 1.0E-4) {
                     this.setDeltaMovement(new Vec3(0.0, motion.y, 0.0));
                  }

                  return;
               }

               return;
            }
         }
      }
   }

   public float getEngineSoundVolume() {
      DefaultVehicleData computed = this.computed();
      if (!this.isFixedWingFlightVehicle()) {
         EngineType engineType = computed.getEngineType();
         if (engineType == EngineType.EMPTY || engineType == EngineType.FIXED) {
            return 0.0F;
         } else if (this.engineInfo == null) {
            return 0.0F;
         } else {
            EngineInfo engineInfo = this.engineInfo;

            return switch (engineType) {
               case TRACK -> Math.max(Mth.abs(this.getPower()), Mth.abs(1.4F * this.getDeltaRot())) * engineInfo.getEngineSoundVolume();
               case HELICOPTER -> this.getSynchedPropellerRot() * engineInfo.getEngineSoundVolume();
               default -> Mth.abs(this.getPower()) * engineInfo.getEngineSoundVolume();
            };
         }
      } else {
         float var10000;
         label70: {
            JsonElement engineInfo = computed.getEngineInfo().get("EngineSoundVolume");
            if (engineInfo != null) {
               int $i$a$_takeIf_VehicleEntity$getEngineSoundVolume$gain$1 = 0;
               JsonElement var4 = engineInfo.isJsonPrimitive() && engineInfo.getAsJsonPrimitive().isNumber() ? engineInfo : null;
               if (var4 != null) {
                  Float var13 = var4.getAsFloat();
                  float it = var13.floatValue();
                  int $i$a$_takeIf_VehicleEntity$getEngineSoundVolume$gain$2 = 0;
                  Float itx = !Float.isInfinite(it) && !Float.isNaN(it) && it >= 0.0F ? var13 : null;
                  if (itx != null) {
                     var10000 = itx;
                     break label70;
                  }
               }
            }

            var10000 = 0.4F;
         }

         float gain = var10000;
         return this.fixedWingEngineSoundPower() * gain;
      }
   }

   @NotNull
   public final Matrix4d getVehicleTransform(float ticks) {
      Matrix4d transformV = this.getVehicleYOffsetTransform(ticks);
      Matrix4d transform = new Matrix4d();
      Vector4d worldPosition = this.transformPosition(transform, 0.0, -this.getRotateOffsetHeight(), 0.0);
      transformV.translate(worldPosition.x, worldPosition.y, worldPosition.z);
      return this.applyVehiclePoseExtension(transformV, ticks);
   }

   @NotNull
   public final Matrix4d getVehicleTransformWithCustomPitch(float ticks) {
      Matrix4d transformV = this.getVehicleYOffsetTransform(ticks);
      Matrix4d transform = new Matrix4d();
      Vector4d worldPosition = this.transformPosition(transform, 0.0, -this.getRotateOffsetHeight(), 0.0);
      transformV.translate(worldPosition.x, worldPosition.y, worldPosition.z);
      transformV.rotate((Quaternionfc)Axis.XP.rotationDegrees(this.getTurretCustomPitch()));
      return this.applyVehiclePoseExtension(transformV, ticks);
   }

   @NotNull
   public final Matrix4d getVehicleYOffsetTransform(float partialTicks) {
      return !this.getFlightStrategyOwnsAttitudeThisTick() && this.resolveVehiclePoseProvider() != null
         ? this.getVehiclePoseSnapshot(partialTicks).applyBaseAttitude(VehicleVecUtils.INSTANCE.getVehicleYawOffsetTransform(this, partialTicks))
         : VehicleVecUtils.INSTANCE.getVehicleYOffsetTransform(this, partialTicks);
   }

   public final double getRotateOffsetHeight() {
      return this.computed().getRotateOffsetHeight();
   }

   @NotNull
   public final Matrix4d getVehicleFlatTransform(float partialTicks) {
      return VehicleVecUtils.INSTANCE.getVehicleFlatTransform(this, partialTicks);
   }

   @NotNull
   public final Matrix4d getClientVehicleTransform(float partialTicks) {
      if (!this.getFlightStrategyOwnsAttitudeThisTick() && this.resolveVehiclePoseProvider() != null) {
         VehiclePoseSnapshot pose = this.getVehiclePoseSnapshot(partialTicks);
         Matrix4d transform = VehicleVecUtils.INSTANCE.getClientVehicleYawOffsetTransform(this, partialTicks);
         transform.rotate((Quaternionfc)Axis.XP.rotationDegrees((float)(pose.getBasePitchDegrees() + ClientMouseHandler.freeCameraPitch)));
         return pose.applyExtension(transform, this.getRotateOffsetHeight());
      } else {
         return VehicleVecUtils.INSTANCE.getClientVehicleTransform(this, partialTicks);
      }
   }

   private final Matrix4d applyVehiclePoseExtension(Matrix4d transform, float partialTicks) {
      if (this.getFlightStrategyOwnsAttitudeThisTick()) {
         return transform;
      } else {
         return this.resolveVehiclePoseProvider() == null
            ? transform
            : this.getVehiclePoseSnapshot(partialTicks).applyExtension(transform, this.getRotateOffsetHeight());
      }
   }

   @NotNull
   public final TerrainSupportPose getTerrainSupportPose() {
      return this.terrainSupportPose;
   }

   @Nullable
   public final VehiclePoseProvider resolveVehiclePoseProvider() {
      VehiclePoseProvider var10000 = this instanceof VehiclePoseProvider ? (VehiclePoseProvider)this : null;
      if ((this instanceof VehiclePoseProvider ? (VehiclePoseProvider)this : null) == null) {
         var10000 = this.computed().getTerrainCompatFitPlane() ? this.terrainSupportPose : null;
      }

      return var10000;
   }

   @NotNull
   public final VehiclePoseSnapshot getVehiclePoseSnapshot(float partialTicks) {
      return this.resolveChassisPresentation(partialTicks).getPose();
   }

   @NotNull
   public final Vec3 getLegacyInterpolatedPosition(float partialTicks) {
      return new Vec3(
         Mth.lerp(partialTicks, super.xo, this.getX()), Mth.lerp(partialTicks, super.yo, this.getY()), Mth.lerp(partialTicks, super.zo, this.getZ())
      );
   }

   @NotNull
   public final VehicleChassisPresentation resolveChassisPresentation(float partialTicks) {
      FarVehiclePresentation var10000 = FarVehicleCopies.frame(this);
      if (var10000 != null) {
         FarVehiclePresentation it = var10000;
         int $i$a$_let_VehicleEntity$resolveChassisPresentation$1 = 0;
         return it.getChassis();
      } else {
         return this.vehicleClientPresentationService.resolveChassisPresentation(partialTicks);
      }
   }

   @Nullable
   public final VehicleAimPresentationFrame resolveAimPresentationFrame(@Nullable Entity controller, float partialTicks) {
      return this.vehicleClientPresentationService.resolveAimPresentationFrame(controller, partialTicks);
   }

   @Nullable
   public final VehicleAimPresentationFrame resolveAimPresentationFrame(@NotNull VehicleAimChannel channel, int seatIndex, int weaponIndex, float partialTicks) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return this.vehicleClientPresentationService.resolveAimPresentationFrame(channel, seatIndex, weaponIndex, partialTicks);
   }

   public final void recordAimPresentationFrameTrace$superbwarfare(
      @NotNull AimPresentationCacheKey key, @Nullable VehicleAimPresentationFrame frame, int partialBits, int epoch, boolean cacheHit
   ) {
      Intrinsics.checkNotNullParameter(key, "key");
      if (NetworkTelemetry.INSTANCE.isAimPresentationTraceEnabled()) {
         NetworkTelemetry var68 = null;
         VehicleAimPresentationSample aim = frame != null ? frame.getAim() : null;
         boolean continuity = frame != null ? frame.getContinuityReprojected() : false;
         String var10000;
         if (continuity) {
            var10000 = "CONTINUITY";
         } else {
            label159:
            if (frame != null) {
               AimPresentationAdmissionReason var66 = this.getAimPresentationAdmissionReasons().get(key);
               if (var66 != null) {
                  var10000 = var66.name();
                  if (var10000 != null) {
                     break label159;
                  }
               }

               var10000 = "RESOLVED";
            } else {
               label154: {
                  AimPresentationAdmissionReason var67 = this.getAimPresentationAdmissionReasons().get(key);
                  if (var67 != null) {
                     var10000 = var67.name();
                     if (var10000 != null) {
                        break label154;
                     }
                  }

                  var10000 = "NULL";
               }
            }
         }

         String reason;
         long var69;
         String var10001;
         int var10002;
         int var10003;
         int var10004;
         int var10005;
         int var10006;
         int var10007;
         int var10008;
         int var10009;
         label148: {
            reason = var10000;
            var68 = NetworkTelemetry.INSTANCE;
            var10001 = "RESOLVED";
            var10002 = this.getId();
            var10003 = super.tickCount;
            var10004 = partialBits;
            var10005 = key.getChannel().ordinal();
            var10006 = key.getSeatIndex();
            var10007 = key.getWeaponIndex();
            var10008 = aim != null ? aim.getUpperSequence() : -1;
            var10009 = aim != null ? aim.getUpperSequence() : -1;
            if (aim != null) {
               Double var9 = aim.getSourceServerTick();
               double it = var9.doubleValue();
               int var24 = var10009;
               int var23 = var10008;
               int var22 = var10007;
               int var21 = var10006;
               int var20 = var10005;
               int var18 = var10003;
               int var17 = var10002;
               String var16 = "RESOLVED";
               NetworkTelemetry var15 = var68;
               int $i$a$_takeIf_VehicleEntity$recordAimPresentationFrameTrace$1 = 0;
               boolean var25 = !Double.isInfinite(it) && !Double.isNaN(it);
               var68 = var15;
               var10001 = var16;
               var10002 = var17;
               var10003 = var18;
               var10004 = partialBits;
               var10005 = var20;
               var10006 = var21;
               var10007 = var22;
               var10008 = var23;
               var10009 = var24;
               Double var10010 = var25 ? var9 : null;
               if ((var25 ? var9 : null) != null) {
                  var69 = (long)var10010.doubleValue();
                  break label148;
               }
            }

            var69 = -1L;
         }

         double var70;
         label137: {
            if (aim != null) {
               Double var53 = aim.getSourceServerTick();
               double var54 = var53.doubleValue();
               long var65 = var69;
               int var64 = var10009;
               int var63 = var10008;
               int var62 = var10007;
               int var61 = var10006;
               int var60 = var10005;
               int var19 = var10004;
               int var59 = var10003;
               int var58 = var10002;
               String var57 = var10001;
               NetworkTelemetry var56 = var68;
               int $i$a$_takeIf_VehicleEntity$recordAimPresentationFrameTrace$2 = 0;
               boolean var27 = !Double.isInfinite(var54) && !Double.isNaN(var54);
               var68 = var56;
               var10001 = var57;
               var10002 = var58;
               var10003 = var59;
               var10004 = var19;
               var10005 = var60;
               var10006 = var61;
               var10007 = var62;
               var10008 = var63;
               var10009 = var64;
               var69 = var65;
               Double var10011 = var27 ? var53 : null;
               if ((var27 ? var53 : null) != null) {
                  var70 = var10011;
                  break label137;
               }
            }

            var70 = -1.0;
         }

         boolean var10015 = frame != null && !continuity && (aim != null ? !aim.getTailHeld() : true) && (aim != null ? !aim.getContextRebound() : true);
         boolean var10017 = aim != null ? aim.getTailHeld() : false;
         float var10018 = aim != null ? aim.getAlpha() : 1.0F;
         boolean var10019 = frame != null;
         float var10020 = aim != null ? aim.getActualYaw() : 0.0F;
         float var10021 = aim != null ? aim.getActualPitch() : 0.0F;
         float var28 = frame != null ? frame.getPresentedTurretPitch() : 0.0F;
         float var29 = frame != null ? frame.getPresentedTurretYaw() : 0.0F;
         float var30 = var10021;
         float var31 = var10020;
         boolean var32 = var10019;
         float var33 = var10018;
         boolean var34 = var10017;
         boolean var36 = var10015;
         double var40 = var70;
         long var42 = var69;
         int var44 = var10009;
         int var45 = var10008;
         int var46 = var10007;
         int var47 = var10006;
         int var48 = var10005;
         int var49 = var10004;
         int var50 = var10003;
         int var51 = var10002;
         String var52 = var10001;
         var68.recordAimPresentationTrace(
            new AimPresentationTraceSample(
               var52,
               var51,
               var50,
               var49,
               var48,
               var47,
               var46,
               var45,
               var44,
               var42,
               var40,
               epoch,
               reason,
               cacheHit,
               var36,
               continuity,
               var34,
               var33,
               var32,
               var31,
               var30,
               var29,
               var28
            )
         );
      }
   }

   public final void recordAimPresentationAdmission$superbwarfare(@NotNull AimPresentationCacheKey key, @NotNull AimPresentationAdmissionReason reason) {
      Intrinsics.checkNotNullParameter(key, "key");
      Intrinsics.checkNotNullParameter(reason, "reason");
      if (NetworkTelemetry.INSTANCE.isEnabled() && this.getAimPresentationAdmissionReasons().get(key) != reason) {
         if (!this.getAimPresentationAdmissionReasons().containsKey(key) && this.getAimPresentationAdmissionReasons().size() >= 8) {
            Iterator $this$recordAimPresentationAdmission_u24lambda_u24140 = this.getAimPresentationAdmissionReasons().entrySet().iterator();
            int $i$a$_run_VehicleEntity$recordAimPresentationAdmission$1 = 0;
            if ($this$recordAimPresentationAdmission_u24lambda_u24140.hasNext()) {
               $this$recordAimPresentationAdmission_u24lambda_u24140.next();
               $this$recordAimPresentationAdmission_u24lambda_u24140.remove();
            }
         }

         this.getAimPresentationAdmissionReasons().put(key, reason);
         NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, reason.getMetricName(), 0, 0, 0, 0, 0L, 62, null);
      }
   }

   @Nullable
   public final VehicleAimPresentationFrame reprojectAimPresentationContinuity(@NotNull VehicleAimPresentationFrame previous, float partialTicks) {
      Intrinsics.checkNotNullParameter(previous, "previous");
      if (this.isPassengerStationLocalAim(previous.getSeatIndex(), previous.getSelectedWeaponIndex())) {
         return null;
      } else if (this.level().isClientSide
         && !this.isWreck()
         && this.resolveVehicleFlightStrategy() == null
         && Intrinsics.areEqual(previous.getVehicleUuid(), super.uuid)
         && previous.getPresentationEpoch() == this.getAimPresentationEpoch()
         && this.getSelectedWeapon(previous.getSeatIndex()) == previous.getSelectedWeaponIndex()
         && Intrinsics.areEqual(this.getGunName(previous.getSeatIndex(), previous.getSelectedWeaponIndex()), previous.getWeaponName())) {
         GunData var10000 = this.getGunData(previous.getSeatIndex(), previous.getSelectedWeaponIndex());
         if (var10000 == null) {
            return null;
         } else {
            String var65 = null;
            GunData gunData;
            label279: {
               gunData = var10000;
               String var64 = gunData.fireDirectionAttachment();
               if (var64 != null) {
                  String ageTicks = var64;
                  int $i$a$_takeIf_VehicleEntity$reprojectAimPresentationContinuity$directionFrameName$1 = 0;
                  var65 = !StringsKt.isBlank(ageTicks) ? ageTicks : null;
                  if (var65 != null) {
                     break label279;
                  }
               }

               var65 = previous.getChannel() == VehicleAimChannel.TURRET ? "Barrel" : "WeaponStationBarrel";
            }

            String directionFrameName = var65;
            if (this.vehicleAttachmentResolver.followsTurretPitch(directionFrameName)) {
               return null;
            } else {
               float partial = RangesKt.coerceIn(partialTicks, 0.0F, 1.0F);
               VehicleChassisPresentation presentedChassis = this.resolveChassisPresentation(partial);
               int ageTicks = super.tickCount - previous.getCapturedClientTick();
               if (0 <= ageTicks ? ageTicks >= 21 : true) {
                  return null;
               } else {
                  boolean var66 = false;
                  Vec3 presentedTurretYaw;
                  label265: {
                     presentedTurretYaw = previous.getAuthoritativeWorldDirection();
                     int $i$a$_takeIf_VehicleEntity$reprojectAimPresentationContinuity$authoritativeDirection$1 = 0;
                     double presentedStationPitch = presentedTurretYaw.x;
                     if (!Double.isInfinite(presentedStationPitch) && !Double.isNaN(presentedStationPitch)) {
                        presentedStationPitch = presentedTurretYaw.y;
                        if (!Double.isInfinite(presentedStationPitch) && !Double.isNaN(presentedStationPitch)) {
                           presentedStationPitch = presentedTurretYaw.z;
                           if (!Double.isInfinite(presentedStationPitch) && !Double.isNaN(presentedStationPitch) && presentedTurretYaw.lengthSqr() > 1.0E-12) {
                              var66 = true;
                              break label265;
                           }
                        }
                     }

                     var66 = false;
                  }

                  Vec3 var28 = var66 ? presentedTurretYaw : null;
                  if (var28 != null) {
                     presentedTurretYaw = var28.normalize();
                     if (presentedTurretYaw != null) {
                        String var71 = null;
                        VehicleTransformSnapshot var67 = this.vehicleAttachmentResolver.resolveAimBaseTransform(this, presentedChassis);
                        if (var67 == null) {
                           return null;
                        }

                        VehicleTransformSnapshot base = var67;
                        float presentedTurretYawx = 0.0F;
                        float presentedTurretPitch = 0.0F;
                        Float presentedStationYaw = null;
                        Float presentedStationPitch = null;
                        float var32;
                        if (previous.getChannel() == VehicleAimChannel.TURRET) {
                           Vec3 local = base.worldDirectionToLocal(presentedTurretYaw);
                           VehicleAimMath.DirectionAngles angles = VehicleAimMath.INSTANCE.directionAngles(local.x, local.y, local.z);
                           var32 = angles.getYaw();
                           presentedTurretPitch = angles.getPitch();
                        } else {
                           boolean var68 = false;
                           Vec3 var39 = previous.getAttachments().direction("Barrel", new Vec3(0.0, 0.0, 1.0));
                           if (var39 == null) {
                              return null;
                           }

                           label234: {
                              int $i$a$_takeIf_VehicleEntity$reprojectAimPresentationContinuity$turretWorldDirection$1 = 0;
                              double frameReference = var39.x;
                              if (!Double.isInfinite(frameReference) && !Double.isNaN(frameReference)) {
                                 frameReference = var39.y;
                                 if (!Double.isInfinite(frameReference) && !Double.isNaN(frameReference)) {
                                    frameReference = var39.z;
                                    if (!Double.isInfinite(frameReference) && !Double.isNaN(frameReference) && var39.lengthSqr() > 1.0E-12) {
                                       var68 = true;
                                       break label234;
                                    }
                                 }
                              }

                              var68 = false;
                           }

                           Vec3 muzzlePosition = var68 ? var39 : null;
                           if (muzzlePosition == null) {
                              return null;
                           }

                           Vec3 presentedDirection = muzzlePosition.normalize();
                           if (presentedDirection == null) {
                              return null;
                           }

                           var39 = base.worldDirectionToLocal(presentedDirection);
                           VehicleAimMath.DirectionAngles turretAngles = VehicleAimMath.INSTANCE.directionAngles(var39.x, var39.y, var39.z);
                           var32 = turretAngles.getYaw();
                           presentedTurretPitch = turretAngles.getPitch();
                           presentedDirection = base.worldDirectionToLocal(presentedTurretYaw);
                           VehicleAimMath.DirectionAngles stationAngles = VehicleAimMath.INSTANCE
                              .directionAngles(presentedDirection.x, presentedDirection.y, presentedDirection.z);
                           presentedStationYaw = stationAngles.getYaw();
                           presentedStationPitch = stationAngles.getPitch();
                        }

                        VehicleAttachmentSnapshot var69 = VehicleAttachmentResolver.resolveAimPresentation$default(
                           this.vehicleAttachmentResolver,
                           this,
                           presentedChassis,
                           var32,
                           presentedTurretPitch,
                           presentedStationYaw,
                           presentedStationPitch,
                           false,
                           64,
                           null
                        );
                        if (var69 == null) {
                           return null;
                        }

                        VehicleAttachmentSnapshot presentedAttachments;
                        label208: {
                           presentedAttachments = var69;
                           String var70 = gunData.firePositionAttachment();
                           if (var70 != null) {
                              String var46 = var70;
                              int $i$a$_takeIf_VehicleEntity$reprojectAimPresentationContinuity$positionFrameName$1 = 0;
                              var71 = !StringsKt.isBlank(var46) ? var46 : null;
                              if (var71 != null) {
                                 break label208;
                              }
                           }

                           var71 = directionFrameName;
                        }

                        String positionFrameName = var71;
                        Vec3 var10002 = Vec3.ZERO;
                        Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                        Vec3 var72 = presentedAttachments.point(positionFrameName, var10002);
                        if (var72 == null) {
                           return null;
                        }

                        Vec3 muzzlePositionx = var72;
                        Vec3 effectPosition = presentedAttachments.direction(directionFrameName, new Vec3(0.0, 0.0, 1.0));
                        if (effectPosition != null) {
                           int $i$a$_takeIf_VehicleEntity$reprojectAimPresentationContinuity$presentedDirection$1 = 0;
                           Vec3 effectDirection = effectPosition.lengthSqr() > 1.0E-12 ? effectPosition : null;
                           if (effectDirection != null) {
                              Vec3 var55 = effectDirection.normalize();
                              if (var55 != null) {
                                 Object var73 = null;
                                 Object var74 = null;
                                 if (var55.dot(presentedTurretYaw) < 0.99999) {
                                    return null;
                                 }

                                 label195: {
                                    String var50 = gunData.fireEffectAttachment();
                                    if (var50 != null) {
                                       int $i$a$_takeIf_VehicleEntity$reprojectAimPresentationContinuity$effectPosition$1 = 0;
                                       String var56 = !StringsKt.isBlank(var50) ? var50 : null;
                                       if (var56 != null) {
                                          int $i$a$_let_VehicleEntity$reprojectAimPresentationContinuity$effectPosition$2 = 0;
                                          var10002 = Vec3.ZERO;
                                          Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                                          Vec3 it = presentedAttachments.point(var56, var10002);
                                          if (it != null) {
                                             var73 = it;
                                             break label195;
                                          }
                                       }
                                    }

                                    var73 = muzzlePositionx;
                                 }

                                 label188: {
                                    effectPosition = var73;
                                    String var57 = gunData.fireEffectDirectionAttachment();
                                    if (var57 != null) {
                                       int $i$a$_takeIf_VehicleEntity$reprojectAimPresentationContinuity$effectDirection$1 = 0;
                                       String var59 = !StringsKt.isBlank(var57) ? var57 : null;
                                       if (var59 != null) {
                                          int $i$a$_let_VehicleEntity$reprojectAimPresentationContinuity$effectDirection$2 = 0;
                                          Vec3 var60 = presentedAttachments.direction(var59, new Vec3(0.0, 0.0, 1.0));
                                          if (var60 != null) {
                                             int $i$a$_takeIf_VehicleEntity$reprojectAimPresentationContinuity$effectDirection$3 = 0;
                                             Vec3 var61 = var60.lengthSqr() > 1.0E-12 ? var60 : null;
                                             if (var61 != null) {
                                                Vec3 var63 = var61.normalize();
                                                if (var63 != null) {
                                                   var74 = var63;
                                                   break label188;
                                                }
                                             }
                                          }
                                       }
                                    }

                                    var74 = var55;
                                 }

                                 effectDirection = var74;
                                 ShotFrameReference frameReference = new ShotFrameReference(
                                    previous.getWeaponName(),
                                    gunData.firePositionSlot(),
                                    gunData.fireDirectionSlot(),
                                    gunData.firePositionAttachment(),
                                    gunData.fireDirectionAttachment(),
                                    gunData.fireEffectAttachment(),
                                    gunData.fireEffectDirectionAttachment(),
                                    presentedAttachments.getSequence(),
                                    presentedAttachments.getServerTick(),
                                    this.level().getGameTime()
                                 );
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
                                    presentedTurretPitch,
                                    presentedStationYaw,
                                    presentedStationPitch,
                                    presentedTurretYaw,
                                    presentedAttachments,
                                    new VehicleMuzzleFrame(
                                       previous.getWeaponName(), muzzlePositionx, presentedTurretYaw, effectPosition, effectDirection, frameReference
                                    ),
                                    0,
                                    true,
                                    131455,
                                    null
                                 );
                              }
                           }
                        }

                        return null;
                     }
                  }

                  return null;
               }
            }
         }
      } else {
         return null;
      }
   }

   private final boolean isLocallyOwnedAimPresentation(VehicleAimChannel channel, int seatIndex) {
      if (!this.level().isClientSide) {
         return false;
      } else {
         LocalPlayer var10000 = Minecraft.getInstance().player;
         if (var10000 == null) {
            return false;
         } else {
            LocalPlayer player = var10000;
            if (player.level() == this.level() && player.getVehicle() == this) {
               int localSeat = this.getSeatIndex((Entity)player);
               return localSeat == seatIndex
                  ? true
                  : channel == VehicleAimChannel.TURRET
                     && this.hasPassengerWeaponStation()
                     && localSeat == this.getPassengerWeaponStationControllerIndex()
                     && seatIndex == this.getTurretControllerIndex();
            } else {
               return false;
            }
         }
      }
   }

   @Nullable
   public final VehicleAimPresentationFrame buildAimPresentationFrame$superbwarfare(@NotNull AimPresentationCacheKey key, float partialTicks) {
      Intrinsics.checkNotNullParameter(key, "key");
      VehicleAimChannel channel = key.component1();
      int seatIndex = key.component2();
      int weaponIndex = key.component3();
      String var10000 = this.getGunName(seatIndex, weaponIndex);
      if (var10000 == null) {
         return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_WEAPON);
      } else {
         String weaponName = var10000;
         GunData var91 = this.getGunData(seatIndex, weaponIndex);
         if (var91 == null) {
            return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_WEAPON);
         } else {
            GunData gunData = var91;
            boolean hullStation = channel == VehicleAimChannel.PASSENGER_WEAPON && this.isHullParentedPassengerWeaponStation();
            boolean stationLocal = hullStation && this.isPassengerStationLocalAim(seatIndex, weaponIndex);
            boolean stampedFlight = this.usesStampedFlightPresentation();
            boolean providerBacked = stampedFlight || this.resolveVehiclePoseProvider() != null && !stationLocal;
            VehicleChassisPresentation presentedChassis = this.resolveChassisPresentation(partialTicks);
            boolean local = !stampedFlight && this.isLocallyOwnedAimPresentation(channel, seatIndex);
            float presentedHullYaw = presentedChassis.getChassisYawDegrees();
            float presentedHullPitch = channel == VehicleAimChannel.TURRET && !providerBacked ? presentedChassis.getPose().getBasePitchDegrees() : Float.NaN;
            float presentedHullRoll = presentedChassis.getPose().getBaseRollDegrees();
            VehicleAimPresentationSample exactAim = providerBacked && !local
               ? this.vehicleAimController
                  .resolveClientPresentationAt$superbwarfare(channel, seatIndex, weaponIndex, presentedChassis.getPresentationServerTick())
               : this.vehicleAimController
                  .resolveLatestClientPresentation$superbwarfare(
                     channel,
                     seatIndex,
                     weaponIndex,
                     partialTicks,
                     presentedChassis.getPresentationServerTick(),
                     channel == VehicleAimChannel.TURRET ? presentedHullYaw : Float.NaN,
                     presentedHullPitch,
                     presentedHullRoll,
                     this.getTurretCustomPitch()
                  );
            VehicleAimPresentationSample var92 = exactAim;
            if (exactAim == null) {
               VehicleEntity $this$buildAimPresentationFrame_u24lambda_u24151 = this;
               int $i$a$_run_VehicleEntity$buildAimPresentationFrame$aim$1 = 0;
               VehicleAimPresentationSample var93 = providerBacked && !local
                  ? $this$buildAimPresentationFrame_u24lambda_u24151.vehicleAimController
                     .resolveClientChannelPresentationAt$superbwarfare(channel, presentedChassis.getPresentationServerTick())
                  : $this$buildAimPresentationFrame_u24lambda_u24151.vehicleAimController
                     .resolveLatestClientChannelPresentation$superbwarfare(
                        channel,
                        partialTicks,
                        presentedChassis.getPresentationServerTick(),
                        channel == VehicleAimChannel.TURRET ? presentedHullYaw : Float.NaN,
                        presentedHullPitch,
                        presentedHullRoll,
                        $this$buildAimPresentationFrame_u24lambda_u24151.getTurretCustomPitch()
                     );
               if (var93 == null) {
                  return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_AIM);
               }

               VehicleAimPresentationSample physical = var93;
               if (physical.getSeatIndex() != seatIndex
                  || !$this$buildAimPresentationFrame_u24lambda_u24151.sharesClientPhysicalAimSemantics$superbwarfare(
                     seatIndex, physical.getSelectedWeaponIndex(), weaponIndex
                  )) {
                  return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_AIM);
               }

               var92 = VehicleAimPresentationSample.copy$default(
                  physical, null, 0, weaponIndex, null, 0.0F, 0.0F, 0.0, 0.0, false, true, 0, 0, 0.0F, false, 0.0F, 24059, null
               );
            }

            VehicleAimPresentationSample aim = var92;
            VehicleAimMode expectedMode = this.getVehicleAimPresentationMode(seatIndex, weaponIndex);
            if (aim.getMode() != expectedMode) {
               return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_MODE);
            } else {
               boolean heldAim = aim.getTailHeld() || aim.getContextRebound();
               if (!stampedFlight || !heldAim && !(java.lang.Math.abs(aim.getSourceServerTick() - presentedChassis.getPresentationServerTick()) > 1.0E-6)) {
                  VehicleChassisPresentation var94;
                  if (providerBacked && !local && !heldAim) {
                     var94 = this.getVehicleChassisPresentationTimeline().resolveAuthoritativeAt(aim.getSourceServerTick());
                     if (var94 == null) {
                        return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_CHASSIS);
                     }
                  } else {
                     var94 = presentedChassis;
                  }

                  VehicleChassisPresentation sourceChassis = var94;
                  VehicleAimPresentationSample var95;

                  var95 = switch (channel) {
                     case TURRET -> aim;
                     case PASSENGER_WEAPON -> {
                        if (hullStation) {
                           yield aim;
                        } else if (providerBacked) {
                           yield local
                              ? VehicleAimController.resolveLatestClientChannelPresentation$superbwarfare$default(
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
                              : this.vehicleAimController.resolveClientChannelPresentationAt$superbwarfare(VehicleAimChannel.TURRET, aim.getSourceServerTick());
                           if (var95 == null) {
                              yield heldAim
                                 ? VehicleAimController.resolveLatestClientChannelPresentation$superbwarfare$default(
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
                                 : null;
                           }
                        } else {
                           yield VehicleAimController.resolveLatestClientChannelPresentation$superbwarfare$default(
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
                           );
                        }
                     }
                     default -> throw new NoWhenBranchMatchedException();
                  };

                  if (var95 == null) {
                     return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_PARENT);
                  } else {
                     VehicleAimPresentationSample sourceTurretAim = var95;
                     if (channel == VehicleAimChannel.PASSENGER_WEAPON
                        && !hullStation
                        && !heldAim
                        && !sourceTurretAim.getTailHeld()
                        && !sourceTurretAim.getContextRebound()
                        && java.lang.Math.abs(sourceTurretAim.getSourceServerTick() - aim.getSourceServerTick()) > 1.0E-6) {
                        return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_PARENT_TIME);
                     } else {
                        boolean eventBoundHeld = heldAim || sourceTurretAim.getTailHeld() || sourceTurretAim.getContextRebound();
                        if (stampedFlight && eventBoundHeld) {
                           return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_PARENT_TIME);
                        } else {
                           if (providerBacked && eventBoundHeld) {
                              sourceChassis = presentedChassis;
                           }

                           Float sourceStationPitch = aim.getActualYaw();
                           float it = sourceStationPitch.floatValue();
                           int $i$a$_takeIf_VehicleEntity$buildAimPresentationFrame$sourceStationYaw$1 = 0;
                           Float sourceStationYaw = channel == VehicleAimChannel.PASSENGER_WEAPON ? sourceStationPitch : null;
                           Float var54 = aim.getActualPitch();
                           float itx = var54.floatValue();
                           int $i$a$_takeIf_VehicleEntity$buildAimPresentationFrame$sourceStationPitch$1 = 0;
                           sourceStationPitch = channel == VehicleAimChannel.PASSENGER_WEAPON ? var54 : null;
                           float sourceTurretYaw = hullStation ? 0.0F : sourceTurretAim.getActualYaw();
                           float sourceTurretPitch = hullStation ? 0.0F : sourceTurretAim.getActualPitch();
                           VehicleAttachmentSnapshot var96 = VehicleAttachmentResolver.resolveAimPresentation$default(
                              this.vehicleAttachmentResolver,
                              this,
                              sourceChassis,
                              sourceTurretYaw,
                              sourceTurretPitch,
                              sourceStationYaw,
                              sourceStationPitch,
                              false,
                              64,
                              null
                           );
                           if (var96 == null) {
                              return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_ATTACHMENTS);
                           } else {
                              Object sourceAttachments = null;
                              label446: {
                                 sourceAttachments = var96;
                                 var10000 = gunData.fireDirectionAttachment();
                                 if (var10000 != null) {
                                    String presentedTurretYaw = var10000;
                                    int $i$a$_takeIf_VehicleEntity$buildAimPresentationFrame$directionFrameName$1 = 0;
                                    var10000 = !StringsKt.isBlank(presentedTurretYaw) ? presentedTurretYaw : null;
                                    if (var10000 != null) {
                                       break label446;
                                    }
                                 }

                                 var10000 = channel == VehicleAimChannel.TURRET ? "Barrel" : "WeaponStationBarrel";
                              }

                              String directionFrameName = var10000;
                              VehicleAttachmentSnapshot var99;
                              if (providerBacked && sourceChassis != presentedChassis) {
                                 var99 = VehicleAttachmentResolver.resolveAimPresentation$default(
                                    this.vehicleAttachmentResolver,
                                    this,
                                    presentedChassis,
                                    sourceTurretYaw,
                                    sourceTurretPitch,
                                    sourceStationYaw,
                                    sourceStationPitch,
                                    false,
                                    64,
                                    null
                                 );
                                 if (var99 == null) {
                                    return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_ATTACHMENTS);
                                 }
                              } else {
                                 var99 = sourceAttachments;
                              }

                              VehicleAttachmentSnapshot currentBasisAttachments = var99;
                              Vec3 var59 = providerBacked
                                 ? currentBasisAttachments.direction(directionFrameName, new Vec3(0.0, 0.0, 1.0))
                                 : sourceAttachments.direction(directionFrameName, new Vec3(0.0, 0.0, 1.0));
                              if (var59 != null) {
                                 boolean var100 = false;
                                 label427: {
                                    int $i$a$_takeIf_VehicleEntity$buildAimPresentationFrame$authoritativeDirection$1 = 0;
                                    double presentedAttachments = var59.x;
                                    if (!Double.isInfinite(presentedAttachments) && !Double.isNaN(presentedAttachments)) {
                                       presentedAttachments = var59.y;
                                       if (!Double.isInfinite(presentedAttachments) && !Double.isNaN(presentedAttachments)) {
                                          presentedAttachments = var59.z;
                                          if (!Double.isInfinite(presentedAttachments) && !Double.isNaN(presentedAttachments) && var59.lengthSqr() > 1.0E-12) {
                                             var100 = true;
                                             break label427;
                                          }
                                       }
                                    }

                                    var100 = false;
                                 }

                                 Vec3 presentedTurretPitch = var100 ? var59 : null;
                                 if (presentedTurretPitch != null) {
                                    Vec3 var62 = presentedTurretPitch.normalize();
                                    if (var62 != null) {
                                       float var60 = sourceTurretYaw;
                                       float var61 = sourceTurretPitch;
                                       Float var63 = sourceStationYaw;
                                       Float presentedStationPitch = sourceStationPitch;
                                       VehicleAimPresentationFrame.Source var101;
                                       if (!providerBacked) {
                                          var101 = VehicleAimPresentationFrame.Source.AUTHORITATIVE_LEGACY_CHASSIS;
                                       } else {
                                          VehicleTransformSnapshot var102 = this.vehicleAttachmentResolver.resolveAimBaseTransform(this, presentedChassis);
                                          if (var102 == null) {
                                             return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_ATTACHMENTS);
                                          }

                                          VehicleTransformSnapshot base = var102;
                                          if (channel == VehicleAimChannel.TURRET) {
                                             VehicleAimMath.DirectionAngles angles = VehicleAimPresentationAxes.INSTANCE
                                                .turret(
                                                   stampedFlight,
                                                   this.vehicleAttachmentResolver.followsTurretPitch(directionFrameName),
                                                   sourceTurretYaw,
                                                   sourceTurretPitch,
                                                   base.worldDirectionToLocal(var62)
                                                );
                                             var60 = angles.getYaw();
                                             var61 = angles.getPitch();
                                          } else if (!hullStation) {
                                             Vec3 muzzlePosition = currentBasisAttachments.direction("Barrel", new Vec3(0.0, 0.0, 1.0));
                                             if (muzzlePosition == null) {
                                                return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_DIRECTION);
                                             }

                                             Vec3 presentedDirection = muzzlePosition.normalize();
                                             if (presentedDirection == null) {
                                                return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_DIRECTION);
                                             }

                                             muzzlePosition = base.worldDirectionToLocal(presentedDirection);
                                             VehicleAimMath.DirectionAngles turretAngles = VehicleAimMath.INSTANCE
                                                .directionAngles(muzzlePosition.x, muzzlePosition.y, muzzlePosition.z);
                                             var60 = turretAngles.getYaw();
                                             var61 = turretAngles.getPitch();
                                             Vec3 effectPosition = base.worldDirectionToLocal(var62);
                                             VehicleAimMath.DirectionAngles stationAngles = VehicleAimMath.INSTANCE
                                                .directionAngles(effectPosition.x, effectPosition.y, effectPosition.z);
                                             var63 = stationAngles.getYaw();
                                             presentedStationPitch = stationAngles.getPitch();
                                          }

                                          var101 = local
                                             ? VehicleAimPresentationFrame.Source.AUTHORITATIVE_LOCAL_REPROJECTED
                                             : VehicleAimPresentationFrame.Source.AUTHORITATIVE_REMOTE;
                                       }

                                       VehicleAimPresentationFrame.Source source = var101;
                                       VehicleAttachmentSnapshot var103;
                                       if (sourceChassis == presentedChassis
                                          && var60 == sourceTurretYaw
                                          && var61 == sourceTurretPitch
                                          && Intrinsics.areEqual(var63, sourceStationYaw)
                                          && Intrinsics.areEqual(presentedStationPitch, sourceStationPitch)) {
                                          var103 = sourceAttachments;
                                       } else {
                                          var103 = VehicleAttachmentResolver.resolveAimPresentation$default(
                                             this.vehicleAttachmentResolver,
                                             this,
                                             presentedChassis,
                                             var60,
                                             var61,
                                             var63,
                                             presentedStationPitch,
                                             false,
                                             64,
                                             null
                                          );
                                          if (var103 == null) {
                                             return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_ATTACHMENTS);
                                          }
                                       }

                                       VehicleAttachmentSnapshot presentedAttachments;
                                       label384: {
                                          presentedAttachments = var103;
                                          var10000 = gunData.firePositionAttachment();
                                          if (var10000 != null) {
                                             String var74 = var10000;
                                             int $i$a$_takeIf_VehicleEntity$buildAimPresentationFrame$positionFrameName$1 = 0;
                                             var10000 = !StringsKt.isBlank(var74) ? var74 : null;
                                             if (var10000 != null) {
                                                break label384;
                                             }
                                          }

                                          var10000 = directionFrameName;
                                       }

                                       String positionFrameName = var10000;
                                       Vec3 var10002 = Vec3.ZERO;
                                       Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                                       Vec3 var106 = presentedAttachments.point(positionFrameName, var10002);
                                       if (var106 == null) {
                                          return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_MUZZLE);
                                       }

                                       Vec3 muzzlePositionx = var106;
                                       Vec3 effectPosition = presentedAttachments.direction(directionFrameName, new Vec3(0.0, 0.0, 1.0));
                                       if (effectPosition != null) {
                                          int $i$a$_takeIf_VehicleEntity$buildAimPresentationFrame$presentedDirection$1 = 0;
                                          Vec3 effectDirection = effectPosition.lengthSqr() > 1.0E-12 ? effectPosition : null;
                                          if (effectDirection != null) {
                                             Vec3 var80 = effectDirection.normalize();
                                             if (var80 != null) {
                                                Object var107 = null;
                                                Object var108 = null;
                                                if (var80.dot(var62) < 0.99999) {
                                                   return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_DIRECTION);
                                                }

                                                label371: {
                                                   String var78 = gunData.fireEffectAttachment();
                                                   if (var78 != null) {
                                                      int $i$a$_takeIf_VehicleEntity$buildAimPresentationFrame$effectPosition$1 = 0;
                                                      String var81 = !StringsKt.isBlank(var78) ? var78 : null;
                                                      if (var81 != null) {
                                                         int $i$a$_let_VehicleEntity$buildAimPresentationFrame$effectPosition$2 = 0;
                                                         var10002 = Vec3.ZERO;
                                                         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                                                         Vec3 muzzle = presentedAttachments.point(var81, var10002);
                                                         if (muzzle != null) {
                                                            var107 = muzzle;
                                                            break label371;
                                                         }
                                                      }
                                                   }

                                                   var107 = muzzlePositionx;
                                                }

                                                label364: {
                                                   effectPosition = var107;
                                                   String var82 = gunData.fireEffectDirectionAttachment();
                                                   if (var82 != null) {
                                                      int $i$a$_takeIf_VehicleEntity$buildAimPresentationFrame$effectDirection$1 = 0;
                                                      String var84 = !StringsKt.isBlank(var82) ? var82 : null;
                                                      if (var84 != null) {
                                                         int $i$a$_let_VehicleEntity$buildAimPresentationFrame$effectDirection$2 = 0;
                                                         Vec3 var86 = presentedAttachments.direction(var84, new Vec3(0.0, 0.0, 1.0));
                                                         if (var86 != null) {
                                                            int $i$a$_takeIf_VehicleEntity$buildAimPresentationFrame$effectDirection$3 = 0;
                                                            Vec3 var88 = var86.lengthSqr() > 1.0E-12 ? var86 : null;
                                                            if (var88 != null) {
                                                               Vec3 var90 = var88.normalize();
                                                               if (var90 != null) {
                                                                  var108 = var90;
                                                                  break label364;
                                                               }
                                                            }
                                                         }
                                                      }
                                                   }

                                                   var108 = var80;
                                                }

                                                effectDirection = var108;
                                                ShotFrameReference frameReference = new ShotFrameReference(
                                                   weaponName,
                                                   gunData.firePositionSlot(),
                                                   gunData.fireDirectionSlot(),
                                                   gunData.firePositionAttachment(),
                                                   gunData.fireDirectionAttachment(),
                                                   gunData.fireEffectAttachment(),
                                                   gunData.fireEffectDirectionAttachment(),
                                                   presentedAttachments.getSequence(),
                                                   presentedAttachments.getServerTick(),
                                                   this.level().getGameTime()
                                                );
                                                VehicleMuzzleFrame muzzle = new VehicleMuzzleFrame(
                                                   weaponName, muzzlePositionx, var62, effectPosition, effectDirection, frameReference
                                                );
                                                VehicleAimPresentationSample admittedAim = eventBoundHeld
                                                   ? VehicleAimPresentationSample.copy$default(
                                                      aim, null, 0, 0, null, 0.0F, 0.0F, 0.0, 0.0, false, false, 0, 0, 0.0F, false, 0.0F, 24575, null
                                                   )
                                                   : aim;
                                                this.recordAimPresentationAdmission$superbwarfare(
                                                   key,
                                                   !aim.getContextRebound() && !sourceTurretAim.getContextRebound()
                                                      ? (
                                                         (aim.getTailHeld() || sourceTurretAim.getTailHeld()) && aim.getAlpha() < 1.0F
                                                            ? AimPresentationAdmissionReason.ADMIT_BLEND
                                                            : (
                                                               !aim.getTailHeld() && !sourceTurretAim.getTailHeld()
                                                                  ? AimPresentationAdmissionReason.ADMIT_EXACT
                                                                  : AimPresentationAdmissionReason.ADMIT_HELD
                                                            )
                                                      )
                                                      : AimPresentationAdmissionReason.ADMIT_REBOUND
                                                );
                                                UUID var110 = super.uuid;
                                                Intrinsics.checkNotNullExpressionValue(super.uuid, "uuid");
                                                return new VehicleAimPresentationFrame(
                                                   var110,
                                                   this.vehicleAimController.getClientPresentationEpoch$superbwarfare(),
                                                   channel,
                                                   seatIndex,
                                                   weaponIndex,
                                                   weaponName,
                                                   source,
                                                   admittedAim,
                                                   sourceChassis,
                                                   presentedChassis,
                                                   var60,
                                                   var61,
                                                   var63,
                                                   presentedStationPitch,
                                                   var62,
                                                   presentedAttachments,
                                                   muzzle,
                                                   super.tickCount,
                                                   providerBacked && eventBoundHeld
                                                );
                                             }
                                          }
                                       }

                                       return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_DIRECTION);
                                    }
                                 }
                              }

                              return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_DIRECTION);
                           }
                        }
                     }
                  }
               } else {
                  return buildAimPresentationFrame$reject(this, key, AimPresentationAdmissionReason.REJECT_AIM);
               }
            }
         }
      }
   }

   public final boolean sharesClientPhysicalAimSemantics$superbwarfare(int seatIndex, int previousWeaponIndex, int selectedWeaponIndex) {
      if (previousWeaponIndex == selectedWeaponIndex) {
         return true;
      } else {
         VehicleAimProfile var10000 = this.resolveVehicleAimProfile(seatIndex, previousWeaponIndex);
         if (var10000 == null) {
            return false;
         } else {
            VehicleAimProfile previous = var10000;
            var10000 = this.resolveVehicleAimProfile(seatIndex, selectedWeaponIndex);
            if (var10000 == null) {
               return false;
            } else {
               VehicleAimProfile selected = var10000;
               return previous.getChannel() == selected.getChannel()
                  && previous.getDirectionFrame() == selected.getDirectionFrame()
                  && previous.getYawRateDegreesPerSecond() == selected.getYawRateDegreesPerSecond()
                  && previous.getPitchRateDegreesPerSecond() == selected.getPitchRateDegreesPerSecond()
                  && previous.getMinYaw() == selected.getMinYaw()
                  && previous.getMaxYaw() == selected.getMaxYaw()
                  && previous.getMinPitch() == selected.getMinPitch()
                  && previous.getMaxPitch() == selected.getMaxPitch()
                  && previous.getSoftYawLimitDegrees() == selected.getSoftYawLimitDegrees()
                  && previous.getSoftPitchLimitDegrees() == selected.getSoftPitchLimitDegrees()
                  && previous.getDefaultMode() == selected.getDefaultMode()
                  && previous.getSnapToNeutralWhenInactive() == selected.getSnapToNeutralWhenInactive()
                  && previous.getNeutralYaw() == selected.getNeutralYaw()
                  && previous.getNeutralPitch() == selected.getNeutralPitch();
            }
         }
      }
   }

   public final int getAimPresentationEpoch() {
      refreshClientAimPresentationFromSyncedData$superbwarfare$default(this, 0.0F, 1, null);
      this.prepareClientAimPresentationContext(VehicleAimChannel.TURRET, this.getTurretControllerIndex());
      if (this.hasPassengerWeaponStation()) {
         this.prepareClientAimPresentationContext(VehicleAimChannel.PASSENGER_WEAPON, this.getPassengerWeaponStationControllerIndex());
      }

      return this.vehicleAimController.getClientPresentationEpoch$superbwarfare();
   }

   private final void prepareClientAimPresentationContext(VehicleAimChannel channel, int seatIndex) {
      if (this.level().isClientSide && seatIndex >= 0) {
         int weaponIndex = this.getSelectedWeapon(seatIndex);
         if (weaponIndex >= 0) {
            VehicleAimProfile mode = this.resolveVehicleAimProfile(seatIndex, weaponIndex);
            if (mode != null) {
               int $i$a$_takeIf_VehicleEntity$prepareClientAimPresentationContext$profile$1 = 0;
               VehicleAimProfile var6 = mode.getChannel() == channel ? mode : null;
               if (var6 != null) {
                  VehicleAimMode var11;
                  label30: {
                     VehicleAimSnapshot var10000 = this.vehicleAimController.snapshot(seatIndex, weaponIndex);
                     if (var10000 != null) {
                        var11 = var10000.getMode();
                        if (var11 != null) {
                           break label30;
                        }
                     }

                     var11 = var6.getDefaultMode();
                  }

                  VehicleAimMode modex = var11;
                  this.vehicleAimController
                     .rebindCompatibleClientPresentation$superbwarfare(
                        channel, seatIndex, weaponIndex, modex, _a0 -> VehicleEntity.prepareClientAimPresentationContext$lambda$164(this, seatIndex, weaponIndex, _a0)
                     );
                  return;
               }
            }
         }
      }
   }

   @NotNull
   public final Vec3 getResolvedChassisPosition(float partialTicks) {
      return this.resolveChassisPresentation(partialTicks).getAnchor();
   }

   public final float getResolvedChassisYaw(float partialTicks) {
      return this.resolveChassisPresentation(partialTicks).getChassisYawDegrees();
   }

   @NotNull
   public final Vec3 getResolvedChassisRenderOffset(float partialTicks) {
      Vec3 var10000 = this.getResolvedChassisPosition(partialTicks).subtract(this.getLegacyInterpolatedPosition(partialTicks));
      Intrinsics.checkNotNullExpressionValue(var10000, "subtract(...)");
      return var10000;
   }

   public final double getResolvedChassisWorldY(float partialTicks) {
      VehicleChassisPresentation sample = this.resolveChassisPresentation(partialTicks);
      return !this.getFlightStrategyOwnsAttitudeThisTick() && this.resolveVehiclePoseProvider() != null ? sample.getResolvedWorldY() : sample.getAnchor().y;
   }

   public final int getVehiclePoseReceiptTick() {
      return this.getVehiclePoseClientUpdateTick();
   }

   @NotNull
   public final Vec3 getVehiclePositionTarget() {
      return new Vec3(this.xO, this.yO, this.zO);
   }

   public final int getVehiclePositionInterpolationSteps() {
      return this.interpolationSteps;
   }

   @NotNull
   public final VehicleTransformSnapshot getVehicleTransformSnapshot(float partialTicks) {
      VehiclePoseSnapshot pose = this.getVehiclePoseSnapshot(partialTicks);
      return new VehicleTransformSnapshot("Vehicle", pose.getSequence(), pose.getServerTick(), this.getVehicleTransform(partialTicks));
   }

   @NotNull
   public final Vec3 vehicleLocalToWorld(@NotNull Vec3 localPoint, float partialTicks) {
      Intrinsics.checkNotNullParameter(localPoint, "localPoint");
      return this.getVehicleTransformSnapshot(partialTicks).localToWorld(localPoint);
   }

   @NotNull
   public final Vec3 worldToVehicleLocal(@NotNull Vec3 worldPoint, float partialTicks) {
      Intrinsics.checkNotNullParameter(worldPoint, "worldPoint");
      return this.getVehicleTransformSnapshot(partialTicks).worldToLocal(worldPoint);
   }

   @NotNull
   public final Vec3 worldDirectionToVehicleLocal(@NotNull Vec3 worldDirection, float partialTicks) {
      Intrinsics.checkNotNullParameter(worldDirection, "worldDirection");
      return this.getVehicleTransformSnapshot(partialTicks).worldDirectionToLocal(worldDirection);
   }

   @NotNull
   public final VehicleTransformSnapshot getTurretBaseTransformSnapshot(float partialTicks) {
      VehiclePoseSnapshot pose = this.getVehiclePoseSnapshot(partialTicks);
      return new VehicleTransformSnapshot("TurretBase", pose.getSequence(), pose.getServerTick(), this.getVehicleTransformWithCustomPitch(partialTicks));
   }

   @NotNull
   public final Vec3 worldDirectionToTurretBaseLocal(@NotNull Vec3 worldDirection, float partialTicks) {
      Intrinsics.checkNotNullParameter(worldDirection, "worldDirection");
      return this.getTurretBaseTransformSnapshot(partialTicks).worldDirectionToLocal(worldDirection);
   }

   @NotNull
   public final VehicleAttachmentSnapshot getVehicleAttachmentSnapshot(float partialTicks) {
      if (this.hasStampedFlightBody()) {
         VehicleAttachmentSnapshot var2 = this.resolveStampedFlightAttachments(partialTicks);
         if (var2 != null) {
            int $i$a$_let_VehicleEntity$getVehicleAttachmentSnapshot$1 = 0;
            return var2;
         }

         var2 = this.vehicleAttachmentResolver.resolveChassisPresentation(this, this.resolveChassisPresentation(partialTicks));
         if (var2 != null) {
            int $i$a$_let_VehicleEntity$getVehicleAttachmentSnapshot$2 = 0;
            return var2;
         }
      }

      return this.vehicleAttachmentResolver.resolve(this, partialTicks);
   }

   @Nullable
   public final VehicleAttachmentSnapshot resolveStampedFlightAttachments(float partialTicks) {
      Double var10000 = this.stampedFlightPresentationTime(partialTicks);
      if (var10000 != null) {
         double time = var10000;
         if (!this.level().isClientSide) {
            return this.vehicleAttachmentResolver.resolve(this, partialTicks);
         } else {
            this.refreshClientAimPresentationFromSyncedData$superbwarfare(partialTicks);
            VehicleAimPresentationSample var11;
            if (this.hasTurret()) {
               VehicleAimPresentationSample station = this.vehicleAimController
                  .resolveClientChannelPresentationAt$superbwarfare(VehicleAimChannel.TURRET, time);
               if (station != null) {
                  int $i$a$_takeIf_VehicleEntity$resolveStampedFlightAttachments$turret$1 = 0;
                  var11 = StampedFlightPresentation.INSTANCE.certifies(station, time) ? station : null;
               } else {
                  var11 = null;
               }
            } else {
               var11 = null;
            }

            VehicleAimPresentationSample turret = var11;
            VehicleAimPresentationSample var12;
            if (this.hasPassengerWeaponStation()) {
               VehicleAimPresentationSample var6 = this.vehicleAimController
                  .resolveClientChannelPresentationAt$superbwarfare(VehicleAimChannel.PASSENGER_WEAPON, time);
               if (var6 != null) {
                  int $i$a$_takeIf_VehicleEntity$resolveStampedFlightAttachments$station$1 = 0;
                  var12 = StampedFlightPresentation.INSTANCE.certifies(var6, time) ? var6 : null;
               } else {
                  var12 = null;
               }
            } else {
               var12 = null;
            }

            VehicleAimPresentationSample station = var12;
            return this.vehicleAttachmentResolver
               .resolveAimPresentation(
                  this,
                  this.resolveChassisPresentation(partialTicks),
                  turret != null ? turret.getActualYaw() : 0.0F,
                  turret != null ? turret.getActualPitch() : 0.0F,
                  station != null ? station.getActualYaw() : null,
                  station != null ? station.getActualPitch() : null,
                  turret != null
               );
         }
      } else {
         return null;
      }
   }

   @Nullable
   public final VehicleAttachmentSnapshot resolveStampedFlightAttachments(float partialTicks, @NotNull String requiredTransform) {
      Intrinsics.checkNotNullParameter(requiredTransform, "requiredTransform");
      VehicleAttachmentSnapshot var10000 = this.resolveStampedFlightAttachments(partialTicks);
      if (var10000 != null) {
         VehicleAttachmentSnapshot var3 = var10000;
         int $i$a$_takeIf_VehicleEntity$resolveStampedFlightAttachments$1 = 0;
         var10000 = var3.transform(requiredTransform) != null ? var3 : null;
      } else {
         var10000 = null;
      }

      return var10000;
   }

   private final boolean usesCoherentCameraAttachmentTimeline(Entity controller) {
      if (this.level().isClientSide
         && (this.resolveVehicleFlightStrategy() == null || this.usesStampedFlightPresentation() || this.isPassengerStationLocalAimController(controller))) {
         if (this.usesStampedFlightPresentation()) {
            return true;
         } else if (this.resolveVehiclePoseProvider() != null) {
            return true;
         } else {
            Player var10000 = controller instanceof Player ? (Player)controller : null;
            if ((controller instanceof Player ? (Player)controller : null) == null) {
               return false;
            } else {
               Player player = var10000;
               int seatIndex = this.getSeatIndex((Entity)player);
               if (seatIndex < 0) {
                  return false;
               } else {
                  int weaponIndex = this.getSelectedWeapon(seatIndex);
                  return weaponIndex >= 0 && this.resolveVehicleAimProfile(seatIndex, weaponIndex) != null;
               }
            }
         }
      } else {
         return false;
      }
   }

   @Nullable
   public final VehicleAttachmentSnapshot resolveCameraAttachmentSnapshot(@NotNull Entity controller, float partialTicks) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      if (this.hasStampedFlightBody()) {
         return this.getVehicleAttachmentSnapshot(partialTicks);
      } else if (!this.usesCoherentCameraAttachmentTimeline(controller)) {
         return this.getVehicleAttachmentSnapshot(partialTicks);
      } else {
         VehicleAimPresentationFrame var3 = this.resolveAimPresentationFrame(controller, partialTicks);
         if (var3 != null) {
            int $i$a$_takeIf_VehicleEntity$resolveCameraAttachmentSnapshot$1 = 0;
            VehicleAimPresentationFrame var4 = var3.getPresentationEpoch() == this.getAimPresentationEpoch() ? var3 : null;
            if (var4 != null) {
               VehicleAttachmentSnapshot var5 = var4.getAttachments();
               if (var5 != null) {
                  return var5;
               }
            }
         }

         return this.vehicleAttachmentResolver.resolveChassisPresentation(this, this.resolveChassisPresentation(partialTicks));
      }
   }

   @Nullable
   public final VehicleAttachmentSnapshot resolveChassisCameraAttachmentSnapshot(@NotNull Entity controller, float partialTicks) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      return !this.usesCoherentCameraAttachmentTimeline(controller)
         ? null
         : this.vehicleAttachmentResolver.resolveChassisPresentation(this, this.resolveChassisPresentation(partialTicks));
   }

   public final boolean hasTurret() {
      return this.getTurretPos() != null;
   }

   @Nullable
   public final Vec3 getTurretPos() {
      return this.computed().getTurretPos();
   }

   public int getTurretControllerIndex() {
      return this.computed().getTurretControllerIndex();
   }

   public final float getTurretTurnXSpeed() {
      return this.computed().getTurretTurnSpeed().x * 1.15F;
   }

   public final float getTurretTurnYSpeed() {
      return this.computed().getTurretTurnSpeed().y * 1.15F;
   }

   public final float getTurretMinYaw() {
      return this.computed().getTurretYawRange().x;
   }

   public final float getTurretMaxYaw() {
      return this.computed().getTurretYawRange().y;
   }

   public final float getTurretMinPitch() {
      return this.computed().getTurretPitchRange().x;
   }

   public final float getTurretMaxPitch() {
      return this.computed().getTurretPitchRange().y;
   }

   @Nullable
   public final Vec3 getBarrelPosition() {
      return this.computed().getBarrelPos();
   }

   public final boolean hasPassengerWeaponStation() {
      DefaultVehicleData data = this.computed();
      PassengerWeaponStationBinding binding = data.getPassengerWeaponStationBinding();
      if (data.getPassengerWeaponStationPos() == null) {
         return false;
      } else if (binding == null) {
         return true;
      } else if (!binding.hasTypedIdentity()) {
         return false;
      } else if (binding.getParent() != PassengerWeaponStationParent.HULL) {
         return true;
      } else {
         String var10000 = binding.getCameraAttachment();
         if (var10000 != null) {
            String muzzleInfo = var10000;
            int $i$a$_takeIf_VehicleEntity$hasPassengerWeaponStation$camera$1 = 0;
            var10000 = !StringsKt.isBlank(muzzleInfo) ? muzzleInfo : null;
            if (var10000 != null) {
               String camera = var10000;
               var10000 = binding.getMuzzleAttachment();
               if (var10000 != null) {
                  String cameraParented = var10000;
                  int $i$a$_takeIf_VehicleEntity$hasPassengerWeaponStation$muzzle$1 = 0;
                  var10000 = !StringsKt.isBlank(cameraParented) ? cameraParented : null;
                  if (var10000 != null) {
                     String muzzle = var10000;
                     VehicleAttachmentInfo var16 = data.getAttachments().get(camera);
                     if (var16 == null) {
                        return false;
                     }

                     VehicleAttachmentInfo cameraInfo = var16;
                     VehicleAttachmentInfo var17 = data.getAttachments().get(muzzle);
                     if (var17 == null) {
                        return false;
                     }

                     VehicleAttachmentInfo muzzleInfox = var17;
                     boolean cameraParentedx = Intrinsics.areEqual(cameraInfo.getParent(), "WeaponStation")
                        || Intrinsics.areEqual(cameraInfo.getParent(), "WeaponStationBarrel");
                     boolean muzzleParented = Intrinsics.areEqual(muzzleInfox.getParent(), "WeaponStation")
                        || Intrinsics.areEqual(muzzleInfox.getParent(), "WeaponStationBarrel");
                     return cameraParentedx && muzzleParented;
                  }
               }

               return false;
            }
         }

         return false;
      }
   }

   @NotNull
   public final PassengerWeaponStationParent getPassengerWeaponStationParent() {
      return this.isHullParentedPassengerWeaponStation() ? PassengerWeaponStationParent.HULL : PassengerWeaponStationParent.TURRET;
   }

   @Nullable
   public final String getPassengerWeaponStationWeaponId() {
      PassengerWeaponStationBinding var1 = this.computed().getPassengerWeaponStationBinding();
      if (var1 != null) {
         int $i$a$_takeIf_VehicleEntity$passengerWeaponStationWeaponId$1 = 0;
         PassengerWeaponStationBinding var2 = var1.hasTypedIdentity() && this.hasPassengerWeaponStation() ? var1 : null;
         if (var2 != null) {
            return var2.getWeaponId();
         }
      }

      return null;
   }

   @Nullable
   public final PassengerWeaponStationWeaponKind getPassengerWeaponStationWeaponKind() {
      PassengerWeaponStationBinding var1 = this.computed().getPassengerWeaponStationBinding();
      if (var1 != null) {
         int $i$a$_takeIf_VehicleEntity$passengerWeaponStationWeaponKind$1 = 0;
         PassengerWeaponStationBinding var2 = var1.hasTypedIdentity() && this.hasPassengerWeaponStation() ? var1 : null;
         if (var2 != null) {
            return var2.getWeaponKind();
         }
      }

      return null;
   }

   public final boolean isHullParentedPassengerWeaponStation() {
      PassengerWeaponStationBinding var10000 = this.computed().getPassengerWeaponStationBinding();
      if (var10000 == null) {
         return false;
      } else {
         PassengerWeaponStationBinding binding = var10000;
         return this.hasPassengerWeaponStation() && binding.getParent() == PassengerWeaponStationParent.HULL;
      }
   }

   @NotNull
   public final float[] stopPassengerWeaponSlew(float previousYaw, float previousPitch, float yaw, float pitch) {
      PassengerWeaponStationBinding binding = this.computed().getPassengerWeaponStationBinding();
      if (binding != null && !binding.getSlewStops().isEmpty() && this.isHullParentedPassengerWeaponStation()) {
         float[] authored = new float[]{-Mth.wrapDegrees(yaw), -pitch};
         float[] authoredx = binding.stopSlew(-Mth.wrapDegrees(previousYaw), -previousPitch, authored[0], authored[1]);
         return Arrays.equals(authoredx, authored) ? new float[]{yaw, pitch} : new float[]{-authoredx[0], -authoredx[1]};
      } else {
         return new float[]{yaw, pitch};
      }
   }

   public final float getPassengerWeaponStationBaseYawDegrees() {
      PassengerWeaponStationBinding var1 = this.computed().getPassengerWeaponStationBinding();
      if (var1 != null) {
         int $i$a$_takeIf_VehicleEntity$passengerWeaponStationBaseYawDegrees$1 = 0;
         PassengerWeaponStationBinding var2 = var1.hasTypedIdentity() && this.isHullParentedPassengerWeaponStation() ? var1 : null;
         if (var2 != null) {
            return var2.getBaseYawDegrees();
         }
      }

      return 0.0F;
   }

   public final boolean isPassengerStationLocalAim(int seatIndex, int weaponIndex) {
      if (seatIndex > 0 && this.isHullParentedPassengerWeaponStation() && this.isPassengerWeaponStationWeapon(seatIndex, weaponIndex)) {
         VehicleAimProfile var10000 = this.resolveVehicleAimProfile(seatIndex, weaponIndex);
         if (var10000 == null) {
            return false;
         } else {
            VehicleAimProfile profile = var10000;
            return profile.getChannel() == VehicleAimChannel.PASSENGER_WEAPON
               && profile.getDirectionFrame() == VehicleAimDirectionFrame.PASSENGER_STATION_LOCAL;
         }
      } else {
         return false;
      }
   }

   public final boolean isPassengerStationLocalAimController(@Nullable Entity controller) {
      if (controller != null
         && controller.getVehicle() == this
         && !this.isRemoved()
         && !this.isWreck()
         && controller.isAlive()
         && controller.level() == this.level()) {
         int seat = this.getSeatIndex(controller);
         return seat >= 0 && this.isPassengerStationLocalAim(seat, this.getSelectedWeapon(seat));
      } else {
         return false;
      }
   }

   @Nullable
   public final Matrix4d getPassengerStationAimBase(float partialTicks) {
      if (!this.isHullParentedPassengerWeaponStation()) {
         return null;
      } else {
         Vec3 var10000 = this.getPassengerWeaponStationPosition();
         if (var10000 == null) {
            return null;
         } else {
            Vec3 pivot = var10000;
            return VehiclePassengerStationFrame.base(this.getVehicleTransform(partialTicks), pivot, this.getPassengerWeaponStationBaseYawDegrees());
         }
      }
   }

   public final boolean isPassengerWeaponStationWeapon(int seatIndex, int weaponIndex) {
      if (this.hasPassengerWeaponStation() && seatIndex == this.getPassengerWeaponStationControllerIndex()) {
         String var10000 = this.getGunName(seatIndex, weaponIndex);
         if (var10000 == null) {
            return false;
         } else {
            String weaponName = var10000;
            PassengerWeaponStationBinding binding = this.computed().getPassengerWeaponStationBinding();
            return binding == null ? Intrinsics.areEqual(weaponName, "PassengerMachineGun") : binding.containsWeapon(weaponName);
         }
      } else {
         return false;
      }
   }

   public final boolean isPassengerWeaponStationHeavyMachineGun(int seatIndex, int weaponIndex) {
      if (!this.isPassengerWeaponStationWeapon(seatIndex, weaponIndex)) {
         return false;
      } else {
         PassengerWeaponStationBinding binding = this.computed().getPassengerWeaponStationBinding();
         return binding == null || binding.getWeaponKind() == PassengerWeaponStationWeaponKind.HEAVY_MACHINE_GUN;
      }
   }

   public final boolean isTankMountedHeavyMachineGun(int seatIndex, int weaponIndex) {
      return this.getVehicleType() != VehicleType.TANK ? false : this.isPassengerWeaponStationHeavyMachineGun(seatIndex, weaponIndex);
   }

   public final boolean isTankMountedHeavyMachineGun(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (this.getVehicleType() != VehicleType.TANK) {
         return false;
      } else {
         if (data.vehicleWeaponIdentity != null) {
            String var5 = data.vehicleWeaponIdentity;
            int $i$a$_takeIf_VehicleEntity$isTankMountedHeavyMachineGun$identity$1 = 0;
            String var10000 = !StringsKt.isBlank(var5) ? var5 : null;
            if (var10000 != null) {
               String identity = var10000;
               List seats = this.computed().seats();
               int seatIndex = 0;

               for (int var8 = seats.size(); seatIndex < var8; seatIndex++) {
                  int weaponIndex = ((SeatInfo)seats.get(seatIndex)).weapons().indexOf(identity);
                  if (weaponIndex >= 0 && this.isTankMountedHeavyMachineGun(seatIndex, weaponIndex)) {
                     return true;
                  }
               }

               return false;
            }
         }

         return false;
      }
   }

   @Nullable
   public final Vec3 getPassengerWeaponStationPosition() {
      return this.computed().getPassengerWeaponStationPos();
   }

   @Nullable
   public final Vec3 getPassengerWeaponStationBarrelPosition() {
      return this.computed().getPassengerWeaponStationBarrelPos();
   }

   public final int getPassengerWeaponStationControllerIndex() {
      return this.computed().getPassengerWeaponStationControllerIndex();
   }

   public final float getPassengerWeaponYSpeed() {
      return this.computed().getPassengerWeaponStationTurnSpeed().y * 1.15F;
   }

   public final float getPassengerWeaponXSpeed() {
      return this.computed().getPassengerWeaponStationTurnSpeed().x * 1.15F;
   }

   public final float getPassengerWeaponMinPitch() {
      return this.computed().getPassengerWeaponStationPitchRange().x;
   }

   public final float getPassengerWeaponMaxPitch() {
      return this.computed().getPassengerWeaponStationPitchRange().y;
   }

   public final float getPassengerWeaponMinYaw() {
      return this.computed().getPassengerWeaponStationYawRange().x;
   }

   public final float getPassengerWeaponMaxYaw() {
      return this.computed().getPassengerWeaponStationYawRange().y;
   }

   public final float getTurretCustomPitch() {
      return this.computed().getTurretCustomPitch();
   }

   @NotNull
   public final Matrix4d getTurretTransform(float partialTicks) {
      return VehicleVecUtils.INSTANCE.getTurretTransform(this, partialTicks);
   }

   @NotNull
   public final Vec3 getTurretVector(float pPartialTicks) {
      return VehicleVecUtils.INSTANCE.getTurretVector(this, pPartialTicks);
   }

   @NotNull
   public final Matrix4d getBarrelTransform(float partialTicks) {
      return VehicleVecUtils.INSTANCE.getBarrelTransform(this, partialTicks);
   }

   @NotNull
   public final Matrix4d getGunTransform(float partialTicks) {
      return VehicleVecUtils.INSTANCE.getGunTransform(this, partialTicks);
   }

   @NotNull
   public final Matrix4d getPassengerWeaponStationBarrelTransform(float partialTicks) {
      return VehicleVecUtils.INSTANCE.getPassengerWeaponStationBarrelTransform(this, partialTicks);
   }

   @NotNull
   public final Vec3 getPassengerWeaponStationVector(float partialTicks) {
      return VehicleVecUtils.INSTANCE.getPassengerWeaponStationVector(this, partialTicks);
   }

   @NotNull
   public final Vector4d transformPosition(@NotNull Matrix4d transform, double x, double y, double z) {
      Intrinsics.checkNotNullParameter(transform, "transform");
      Vector4d var10000 = transform.transform(new Vector4d(x, y, z, 1.0));
      Intrinsics.checkNotNullExpressionValue(var10000, "transform(...)");
      return var10000;
   }

   private final void updateVehiclePoseLifecycle() {
      if (this.level().isClientSide) {
         this.consumeSyncedVehiclePose();
         if (!this.getFlightStrategyOwnsAttitudeThisTick() && this.resolveVehiclePoseProvider() != null && this.isControlledByLocalInstance()) {
            VehicleChassisPresentationTimeline var5 = this.getVehicleChassisPresentationTimeline();
            long var8 = this.level().getGameTime();
            Vec3 var10 = this.position();
            Intrinsics.checkNotNullExpressionValue(var10, "position(...)");
            var5.recordLocalPrediction(var8, var10, this.getYRot());
            this.getVehicleChassisPresentationTimeline().advanceLocal();
            this.invalidateChassisPresentationCache();
         }
      } else {
         VehiclePoseSnapshot var2;
         if (this.usesStampedFlightPresentation()) {
            VehiclePoseComposition var10000 = VehiclePoseComposition.INSTANCE;
            Vec3 var10001 = this.position();
            Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
            var2 = var10000.flightSample(var10001, this.getYRot(), this.getXRot(), this.roll);
         } else {
            VehiclePoseComposition var3 = VehiclePoseComposition.INSTANCE;
            VehiclePoseSnapshot var6 = this.getVehiclePoseCurrent();
            VehiclePoseProvider var10002 = this.resolveVehiclePoseProvider();
            boolean var10003 = this.getFlightStrategyOwnsAttitudeThisTick();
            float var10004 = this.getXRot();
            float var10005 = this.roll;
            Vec3 var10006 = this.position();
            Intrinsics.checkNotNullExpressionValue(var10006, "position(...)");
            var2 = var3.sample(var6, var10002, var10003, var10004, var10005, var10006, this.getYRot());
            if (var2 == null) {
               return;
            }
         }

         VehiclePoseSnapshot sampled = var2;
         this.setVehiclePoseSequence(this.getVehiclePoseSequence() + 1);
         this.setVehiclePosePrevious(this.getVehiclePoseCurrent());
         this.setVehiclePoseCurrent(sampled.withAuthority(this.getVehiclePoseSequence(), this.level().getGameTime()));
         this.setVehiclePosePayload(this.getVehiclePoseCurrent().encode());
         this.publishTextSnapshot(VEHICLE_POSE_SNAPSHOT, "vehicle_pose_snapshot", this.getVehiclePosePayload());
         NetworkTelemetry var4 = NetworkTelemetry.INSTANCE;
         int var7 = this.getId();
         long var9 = this.getVehiclePoseCurrent().getServerTick();
         int var11 = this.getVehiclePoseCurrent().getSequence();
         double var12 = this.getLastRequestedMovement().y;
         double var13 = this.getLastResolvedMovement().y;
         double var14 = this.getLastCollisionStepCandidateDeltaY();
         double var10007 = this.getLastCollisionStepAppliedDeltaY();
         Vec3 var10008 = this.position();
         Intrinsics.checkNotNullExpressionValue(var10008, "position(...)");
         Double var10013 = this.getVehiclePoseCurrent().resolvedChassisWorldY();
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
            var10013 != null ? var10013 : this.getY()
         );
         this.invalidateAttachmentSnapshot();
      }
   }

   private final void consumeSyncedVehiclePose() {
      if (this.level().isClientSide) {
         String payload = (String)super.entityData.get(VEHICLE_POSE_SNAPSHOT);
         if (!Intrinsics.areEqual(payload, this.getVehiclePosePayload())) {
            this.setVehiclePosePayload(payload);
            VehiclePoseSnapshot var10000 = VehiclePoseSnapshot.Companion.decode(payload);
            if (var10000 != null) {
               VehiclePoseSnapshot incoming = var10000;
               boolean recoveryBaseline = false;
               if (this.getVehiclePoseCurrent().getSequence() == 0 && this.getVehiclePosePrevious().getSequence() == 0) {
                  this.setVehiclePosePrevious(incoming);
                  this.setVehiclePoseCurrent(incoming);
                  this.setVehiclePoseAbsolutePending(null);
                  recoveryBaseline = true;
               } else {
                  boolean var7 = false;
                  if (!incoming.isNewerThan(this.getVehiclePoseCurrent())) {
                     return;
                  }

                  boolean followsAbsolute;
                  label48: {
                     PendingVehiclePoseAbsolute absolutePending = this.getVehiclePoseAbsolutePending();
                     followsAbsolute = absolutePending != null
                        && incoming.getSequence() != absolutePending.getAfterSequence()
                        && incoming.getSequence() - absolutePending.getAfterSequence() > 0;
                     if (followsAbsolute) {
                        Intrinsics.checkNotNull(absolutePending);
                        if (absolutePending.getHardDiscontinuity()
                           || VehicleChassisPresentationTimeline.Companion.isSpatialDiscontinuity(this.getVehiclePoseCurrent(), incoming)) {
                           var7 = true;
                           break label48;
                        }
                     }

                     var7 = false;
                  }

                  boolean genuineDiscontinuity = var7;
                  if (genuineDiscontinuity) {
                     this.getVehicleChassisPresentationTimeline().clear();
                     this.vehicleAimController.clearClientPresentation$superbwarfare();
                     this.setVehiclePosePrevious(incoming);
                     this.setVehiclePoseCurrent(incoming);
                     recoveryBaseline = true;
                  } else {
                     this.setVehiclePosePrevious(this.getVehiclePoseCurrent());
                     this.setVehiclePoseCurrent(incoming);
                  }

                  if (followsAbsolute) {
                     this.setVehiclePoseAbsolutePending(null);
                  }
               }

               this.setVehiclePoseClientUpdateTick(super.tickCount);
               if (this.usesStampedFlightPresentation()) {
                  this.getVehicleChassisPresentationTimeline().offerFlight(incoming, this.getDeltaMovement().length(), recoveryBaseline);
               } else {
                  this.getVehicleChassisPresentationTimeline().offer(incoming, recoveryBaseline);
               }
            }
         }
      }
   }

   private final void invalidateAttachmentSnapshot() {
      this.vehicleAttachmentResolver.invalidate();
   }

   private final void updateClientAimPresentationControllerEpoch() {
      Entity var10000 = this.getNthEntity(this.getTurretControllerIndex());
      UUID turretController = var10000 != null ? var10000.getUUID() : null;
      UUID var5;
      if (this.hasPassengerWeaponStation()) {
         var10000 = this.getNthEntity(this.getPassengerWeaponStationControllerIndex());
         var5 = var10000 != null ? var10000.getUUID() : null;
      } else {
         var5 = null;
      }

      UUID stationController = var5;
      if (this.getAimPresentationControllerEpochInitialized()) {
         EnumSet changedChannels = EnumSet.noneOf(VehicleAimChannel.class);
         if (!Intrinsics.areEqual(turretController, this.getAimPresentationTurretControllerUuid())) {
            changedChannels.add(VehicleAimChannel.TURRET);
         }

         if (!Intrinsics.areEqual(stationController, this.getAimPresentationStationControllerUuid())) {
            changedChannels.add(VehicleAimChannel.PASSENGER_WEAPON);
         }

         Intrinsics.checkNotNull(changedChannels);
         if (!changedChannels.isEmpty()) {
            this.vehicleAimController.beginClientControllerEpoch$superbwarfare(changedChannels);
            this.getAimPresentationCache().clear();
            this.setAimPresentationCacheTick(Integer.MIN_VALUE);
         }
      }

      this.setAimPresentationControllerEpochInitialized(true);
      this.setAimPresentationTurretControllerUuid(turretController);
      this.setAimPresentationStationControllerUuid(stationController);
   }

   public final void refreshClientAimPresentationFromSyncedData$superbwarfare(float receiptPartialTicks) {
      if (this.level().isClientSide) {
         this.vehicleAimController.consumeClient((String)super.entityData.get(VEHICLE_AIM_SNAPSHOT), RangesKt.coerceIn(receiptPartialTicks, 0.0F, 1.0F));
         this.updateClientAimPresentationControllerEpoch();
      }
   }

   // $VF: synthetic method
   public static void refreshClientAimPresentationFromSyncedData$superbwarfare$default(VehicleEntity var0, float var1, int var2, Object var3) {
      if (var3 != null) {
         throw new UnsupportedOperationException(
            "Super calls with default arguments not supported in this target, function: refreshClientAimPresentationFromSyncedData"
         );
      } else {
         if ((var2 & 1) != 0) {
            var1 = var0.clientAimPresentationPartialTicks();
         }

         var0.refreshClientAimPresentationFromSyncedData$superbwarfare(var1);
      }
   }

   private final float clientAimPresentationPartialTicks() {
      return this.level().isClientSide ? RangesKt.coerceIn(Minecraft.getInstance().getFrameTime(), 0.0F, 1.0F) : 0.0F;
   }

   public final boolean shouldApplyClientAimChannel$superbwarfare(@NotNull VehicleAimChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      return (this.resolveVehiclePoseProvider() == null || this.resolveVehicleFlightStrategy() != null)
         && !VehicleAimPresentationController.isPredicting(this, channel);
   }

   private final void invalidateChassisPresentationCache() {
      this.vehicleClientPresentationService.invalidateChassisCache();
      this.getAimPresentationCache().clear();
      this.getAimPresentationResolvedSequences().clear();
      this.getAimPresentationAdmissionReasons().clear();
      this.setAimPresentationCacheTick(Integer.MIN_VALUE);
      this.invalidateAttachmentSnapshot();
   }

   public final void handleClientSync() {
      if (this.level().isClientSide && this.usesStampedFlightPresentation()) {
         this.consumeSyncedVehiclePose();
         if (this.getVehicleChassisPresentationTimeline().beginRemote(super.tickCount)) {
            this.vehicleAimController.clearClientPresentation$superbwarfare();
         }

         this.getVehicleChassisPresentationTimeline().advanceRemote(super.tickCount);
         this.invalidateChassisPresentationCache();
      }

      if (this.level() instanceof ServerLevel && super.tickCount % 2 == 0) {
         this.setServerYaw(this.getYRot());
         this.setServerPitch(this.getXRot());
      }

      if (this.isControlledByLocalInstance()) {
         this.interpolationSteps = 0;
         this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ());
      }

      if (this.level().isClientSide && this.resolveVehicleFlightStrategy() == null && this.resolveVehiclePoseProvider() != null) {
         this.consumeSyncedVehiclePose();
         if (this.isControlledByLocalInstance()) {
            VehicleChassisPresentationTimeline var12 = this.getVehicleChassisPresentationTimeline();
            Vec3 var10001 = this.position();
            Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
            if (var12.beginLocal(var10001, this.getYRot())) {
               this.vehicleAimController.clearClientPresentation$superbwarfare();
               this.invalidateChassisPresentationCache();
            }
         } else {
            this.interpolationSteps = 0;
            if (this.getVehicleChassisPresentationTimeline().beginRemote(super.tickCount)) {
               this.vehicleAimController.clearClientPresentation$superbwarfare();
            }

            this.getVehicleChassisPresentationTimeline().advanceRemote(super.tickCount);
            VehicleChassisPresentation var10000 = this.getVehicleChassisPresentationTimeline().resolveRemote(0.0F);
            if (var10000 != null) {
               VehicleChassisPresentation presentation = var10000;
               this.setPos(presentation.getAnchor().x, presentation.getAnchor().y, presentation.getAnchor().z);
               this.setRot(presentation.getChassisYawDegrees(), this.getXRot());
               this.invalidateChassisPresentationCache();
            }
         }
      } else {
         if (this.level().isClientSide && !this.usesStampedFlightPresentation()) {
            this.setVehiclePoseAbsolutePending(null);
            if (this.getVehicleChassisPresentationTimeline().suspendClientOwnership()) {
               this.vehicleAimController.clearClientPresentation$superbwarfare();
               this.invalidateChassisPresentationCache();
            }
         }

         if (this.level().isClientSide
            && this.resolveVehicleFlightStrategy() == null
            && (this.engineInfo instanceof EngineInfo.Track || this.engineInfo instanceof EngineInfo.Wheel)) {
            boolean atRest = GroundRestPolicy.INSTANCE
                  .isAtRest(
                     this.onGround(),
                     this.isInFluidType(),
                     this.getDeltaMovement().horizontalDistanceSqr(),
                     this.forwardInputDown() || this.backInputDown() || this.leftInputDown() || this.rightInputDown()
                  )
               && java.lang.Math.abs(this.getDeltaRot()) <= 0.015F;
            this.setYRot(GroundRestPolicy.INSTANCE.reconcileYaw(this.getYRot(), this.getServerYaw(), atRest));
         }

         if (this.interpolationSteps > 0) {
            boolean flightSnapshotOwnsClientAttitude = this.level().isClientSide
               && this.resolveVehicleFlightStrategy() != null
               && this.vehicleFlightController.hasClientInstrumentSnapshot();
            double interpolatedX = this.getX() + (this.xO - this.getX()) / this.interpolationSteps;
            double interpolatedY = this.getY() + (this.yO - this.getY()) / this.interpolationSteps;
            double interpolatedZ = this.getZ() + (this.zO - this.getZ()) / this.interpolationSteps;
            if (!flightSnapshotOwnsClientAttitude) {
               float diffY = Mth.wrapDegrees(this.getServerYaw() - this.getYRot());
               float diffX = Mth.wrapDegrees(this.getServerPitch() - this.getXRot());
               this.setYRot(this.getYRot() + 0.1F * diffY);
               this.setXRot(this.getXRot() + 0.1F * diffX);
            }

            this.setPos(interpolatedX, interpolatedY, interpolatedZ);
            this.interpolationSteps += -1;
         }
      }
   }

   public void lerpTo(double x, double y, double z, float yaw, float pitch, int interpolationSteps, boolean teleport) {
      boolean clientFlight = this.level().isClientSide && this.resolveVehicleFlightStrategy() != null;
      boolean smoothFlightAbsolute = teleport
         && clientFlight
         && this.vehicleFlightController.hasClientInstrumentSnapshot()
         && !FlightPositionCorrection.INSTANCE.shouldSnap(this.position().distanceToSqr(new Vec3(x, y, z)), this.getDeltaMovement().length());
      if (smoothFlightAbsolute) {
         this.syncPacketPositionCodec(x, y, z);
      }

      if (teleport && !smoothFlightAbsolute) {
         Vec3 target = new Vec3(x, y, z);
         boolean usesProviderTimeline = this.level().isClientSide && this.resolveVehiclePoseProvider() != null && this.resolveVehicleFlightStrategy() == null;
         boolean poseAlreadyMatches = usesProviderTimeline && this.poseMatchesVanillaAbsolute(this.getVehiclePoseCurrent(), target, yaw);
         boolean hardDiscontinuity = usesProviderTimeline
            && !poseAlreadyMatches
            && VehicleChassisPresentationTimeline.Companion
               .isSpatialDiscontinuity(
                  this.getVehiclePoseCurrent(),
                  VehiclePoseSnapshot.copy$default(this.getVehiclePoseCurrent(), 0, 0L, yaw, 0.0F, 0.0F, 0.0F, 0.0F, 0.0, 0.0, 0.0, target, 1019, null)
               );
         this.syncPacketPositionCodec(x, y, z);
         this.interpolationSteps = 0;
         if (usesProviderTimeline && !hardDiscontinuity) {
            if (poseAlreadyMatches) {
               this.setVehiclePosePrevious(this.getVehiclePoseCurrent());
               this.setVehiclePoseClientUpdateTick(super.tickCount);
               this.setVehiclePoseAbsolutePending(null);
            } else {
               this.setVehiclePoseAbsolutePending(new PendingVehiclePoseAbsolute(target, yaw, this.getVehiclePoseCurrent().getSequence(), false));
            }

            this.invalidateChassisPresentationCache();
         } else {
            if (usesProviderTimeline) {
               this.getVehicleChassisPresentationTimeline().clear();
               this.vehicleAimController.clearClientPresentation$superbwarfare();
               this.setVehiclePoseAbsolutePending(new PendingVehiclePoseAbsolute(target, yaw, this.getVehiclePoseCurrent().getSequence(), true));
            } else {
               this.setVehiclePoseAbsolutePending(null);
            }

            boolean stationaryGroundRefresh = this.level().isClientSide
               && !clientFlight
               && !usesProviderTimeline
               && (this.engineInfo instanceof EngineInfo.Track || this.engineInfo instanceof EngineInfo.Wheel);
            if (stationaryGroundRefresh && !(this.engineInfo instanceof EngineInfo.WheelChair)) {
               Float refreshYaw = GroundRotationRefresh.INSTANCE.refreshAngle(this.getYRot(), yaw, this.getServerYaw());
               Float refreshPitch = GroundRotationRefresh.INSTANCE.refreshAngle(this.getXRot(), pitch, this.getServerPitch());
               this.xO = x;
               this.yO = y;
               this.zO = z;
               this.setPos(x, y, z);
               if (refreshYaw != null) {
                  this.setYRot(refreshYaw % 360.0F);
                  super.yRotO = refreshYaw;
               }

               if (refreshPitch != null) {
                  this.setXRot(refreshPitch % 360.0F);
                  super.xRotO = refreshPitch;
               }

               this.interpolationSteps = 10;
               this.invalidateChassisPresentationCache();
            } else {
               float refreshYawx = GroundRotationRefresh.INSTANCE.angle(yaw, this.getServerYaw(), stationaryGroundRefresh);
               float refreshPitchx = GroundRotationRefresh.INSTANCE.angle(pitch, this.getServerPitch(), stationaryGroundRefresh);
               this.xO = x;
               this.yO = y;
               this.zO = z;
               this.setPos(x, y, z);
               this.setRot(refreshYawx, refreshPitchx);
               super.yRotO = refreshYawx;
               super.xRotO = refreshPitchx;
               this.invalidateChassisPresentationCache();
            }
         }
      } else {
         this.xO = x;
         this.yO = y;
         this.zO = z;
         this.interpolationSteps = this.level().isClientSide && this.resolveVehiclePoseProvider() != null && !clientFlight
            ? 0
            : (clientFlight ? RangesKt.coerceAtLeast(interpolationSteps, 1) : 10);
         if (clientFlight) {
            this.vehicleFlightController.beginClientPositionInterpolation(this.interpolationSteps);
         }
      }
   }

   private final boolean poseMatchesVanillaAbsolute(VehiclePoseSnapshot pose, Vec3 target, float wireYaw) {
      byte encodedPoseYaw = (byte)(pose.getChassisYawDegrees() * 256.0F / 360.0F);
      float decodedPoseYaw = encodedPoseYaw * 360 / 256.0F;
      Vec3 var10000 = pose.getAnchor();
      boolean var9;
      if (var10000 != null) {
         double it = var10000.distanceToSqr(target);
         int $i$a$_let_VehicleEntity$poseMatchesVanillaAbsolute$1 = 0;
         var9 = it < 1.0E-6;
      } else {
         var9 = false;
      }

      return var9 && decodedPoseYaw == wireYaw;
   }

   @NotNull
   public Vec3 getDismountLocationForPassenger(@NotNull LivingEntity passenger) {
      Intrinsics.checkNotNullParameter(passenger, "passenger");
      int index = this.getTagSeatIndex((Entity)passenger);
      Vec3 var10000;
      if (index < 0) {
         Vec3 var3 = super.getDismountLocationForPassenger(passenger);
         Intrinsics.checkNotNull(var3);
         var10000 = var3;
      } else {
         var10000 = this.getDismountLocationForIndex(passenger, index);
      }

      return var10000;
   }

   @NotNull
   public final Vec3 getDismountLocationForIndex(@NotNull LivingEntity passenger, int index) {
      Intrinsics.checkNotNullParameter(passenger, "passenger");
      List seats = this.computed().seats();
      Vec3 var10000;
      if (0 <= index ? index < seats.size() : false) {
         DismountInfo dismountInfo = ((SeatInfo)seats.get(index)).getDismountInfo();
         Vec3 vec3 = dismountInfo != null ? dismountInfo.getPosition() : null;
         if (dismountInfo != null && vec3 != null) {
            Vector4d worldPosition = this.transformPosition(this.getTransformFromString(dismountInfo.getTransform()), vec3.x, vec3.y, vec3.z);
            var10000 = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
         } else {
            var10000 = null;
         }
      } else {
         var10000 = null;
      }

      Vec3 authoredCandidate = var10000;
      Vec3 fallbackCandidate = this.legacyDismountCandidate(passenger);
      if (!this.obb.isEmpty()) {
         this.updateOBB();
      }

      var10000 = this.position();
      Intrinsics.checkNotNullExpressionValue(var10000, "position(...)");
      float var10001 = this.getYRot();
      AABB var10002 = this.getBoundingBox();
      Intrinsics.checkNotNullExpressionValue(var10002, "getBoundingBox(...)");
      Vec3 solved = VehicleDismountSolver.solve(
         var10000,
         var10001,
         var10002,
         this.getOBBs(),
         this.onGround(),
         passenger.getBbWidth(),
         passenger.getBbHeight(),
         authoredCandidate,
         fallbackCandidate,
         _a0 -> VehicleEntity.getDismountLocationForIndex$lambda$178(this, passenger, _a0),
         _a0 -> VehicleEntity.getDismountLocationForIndex$lambda$180(this, _a0)
      );
      var10000 = solved;
      if (solved == null) {
         var10000 = super.getDismountLocationForPassenger(passenger);
         Intrinsics.checkNotNullExpressionValue(var10000, "getDismountLocationForPassenger(...)");
      }

      return var10000;
   }

   @NotNull
   public final Vec3 resolveStepOutLocation(@NotNull LivingEntity passenger, @NotNull Vec3 exitPoint) {
      Intrinsics.checkNotNullParameter(passenger, "passenger");
      Intrinsics.checkNotNullParameter(exitPoint, "exitPoint");
      if (!this.obb.isEmpty()) {
         this.updateOBB();
      }

      Vec3 var10000 = this.position();
      Intrinsics.checkNotNullExpressionValue(var10000, "position(...)");
      float var10001 = this.getYRot();
      AABB var10002 = this.getBoundingBox();
      Intrinsics.checkNotNullExpressionValue(var10002, "getBoundingBox(...)");
      return VehicleDismountSolver.solveStepOut(
         var10000,
         var10001,
         var10002,
         this.getOBBs(),
         this.onGround(),
         passenger.getBbWidth(),
         passenger.getBbHeight(),
         exitPoint,
         _a0 -> VehicleEntity.resolveStepOutLocation$lambda$181(this, passenger, _a0),
         _a0 -> VehicleEntity.resolveStepOutLocation$lambda$183(this, _a0)
      );
   }

   private final Vec3 legacyDismountCandidate(LivingEntity passenger) {
      Vec3 vec3d = VehicleMiscUtils.getDismountOffset(this, this.getBbWidth() * Mth.SQRT_OF_TWO, passenger.getBbWidth() * Mth.SQRT_OF_TWO);
      double ox = this.getX() - vec3d.x;
      double oz = this.getZ() + vec3d.z;
      BlockPos exitPos = new BlockPos(Mth.floor(ox), Mth.floor(this.getY()), Mth.floor(oz));
      BlockPos floorPos = exitPos.below();
      if (!this.level().isWaterAt(floorPos)) {
         List list = new ArrayList();
         double exitHeight = this.level().getBlockFloorHeight(exitPos);
         if (DismountHelper.isBlockFloorValid(exitHeight)) {
            list.add(new Vec3(ox, exitPos.getY() + exitHeight, oz));
         }

         double floorHeight = this.level().getBlockFloorHeight(floorPos);
         if (DismountHelper.isBlockFloorValid(floorHeight)) {
            list.add(new Vec3(ox, floorPos.getY() + floorHeight, oz));
         }

         UnmodifiableIterator var10000 = passenger.getDismountPoses().iterator();
         Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
         UnmodifiableIterator var14 = var10000;

         while (var14.hasNext()) {
            Pose entityPose = (Pose)var14.next();

            for (Vec3 vec3d2 : (java.util.List<Vec3>)(list)) {
               if (DismountHelper.canDismountTo((CollisionGetter)this.level(), vec3d2, passenger, entityPose)) {
                  passenger.setPose(entityPose);
                  return vec3d2;
               }
            }
         }
      }

      return null;
   }

   @NotNull
   public final Vec3 dismount(@NotNull LivingEntity passenger) {
      Intrinsics.checkNotNullParameter(passenger, "passenger");
      Vec3 fallback = this.legacyDismountCandidate(passenger);
      if (!this.obb.isEmpty()) {
         this.updateOBB();
      }

      Vec3 var10000 = this.position();
      Intrinsics.checkNotNullExpressionValue(var10000, "position(...)");
      float var10001 = this.getYRot();
      AABB var10002 = this.getBoundingBox();
      Intrinsics.checkNotNullExpressionValue(var10002, "getBoundingBox(...)");
      Vec3 solved = VehicleDismountSolver.solve(
         var10000,
         var10001,
         var10002,
         this.getOBBs(),
         this.onGround(),
         passenger.getBbWidth(),
         passenger.getBbHeight(),
         fallback,
         null,
         _a0 -> VehicleEntity.dismount$lambda$184(this, passenger, _a0),
         _a0 -> VehicleEntity.dismount$lambda$186(this, _a0)
      );
      var10000 = solved;
      if (solved == null) {
         var10000 = super.getDismountLocationForPassenger(passenger);
         Intrinsics.checkNotNullExpressionValue(var10000, "getDismountLocationForPassenger(...)");
      }

      return var10000;
   }

   @NotNull
   public final Vec3 getEjectionPosition(@NotNull LivingEntity passenger, int index) {
      Intrinsics.checkNotNullParameter(passenger, "passenger");
      List seats = this.computed().seats();
      if (index >= seats.size()) {
         Vec3 var9 = passenger.position();
         Intrinsics.checkNotNullExpressionValue(var9, "position(...)");
         return var9;
      } else {
         DismountInfo dismountInfo = ((SeatInfo)seats.get(index)).getDismountInfo();
         if (dismountInfo != null) {
            Vec3 var7 = dismountInfo.getEjectPosition();
            if (var7 == null) {
               var7 = passenger.position();
               Intrinsics.checkNotNullExpressionValue(var7, "position(...)");
               return var7;
            } else {
               Vec3 vec3 = var7;
               Vector4d worldPosition = this.transformPosition(this.getTransformFromString(dismountInfo.getTransform()), vec3.x, vec3.y, vec3.z);
               return new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
            }
         } else {
            Vec3 var10000 = passenger.position();
            Intrinsics.checkNotNullExpressionValue(var10000, "position(...)");
            return var10000;
         }
      }
   }

   public final boolean allowEjection(int seatIndex) {
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(this.computed().seats(), seatIndex);
      if (var10000 != null) {
         DismountInfo var2 = var10000.getDismountInfo();
         if (var2 != null) {
            return var2.getCanEject();
         }
      }

      return false;
   }

   public final void removeSeatIndexTag(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      entity.getPersistentData().remove("SBWSeatIndex");
   }

   @NotNull
   public final Vec3 getEjectionMovement(@Nullable LivingEntity entity, int index) {
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(this.computed().seats(), index);
      if (var10000 != null) {
         DismountInfo var12 = var10000.getDismountInfo();
         if (var12 != null) {
            DismountInfo dismountInfo = var12;
            double force = dismountInfo.getEjectForce();
            StringOrVec3 stringOrVec3 = dismountInfo.getEjectDirection();
            if (stringOrVec3 == null) {
               Vec3 var18 = this.getDeltaMovement().add(this.getUpVec(1.0F).scale(force));
               Intrinsics.checkNotNullExpressionValue(var18, "add(...)");
               return var18;
            }

            if (stringOrVec3.isString()) {
               Vec3 var16 = this.getDeltaMovement();
               String var10002 = stringOrVec3.getString();
               Intrinsics.checkNotNull(var10002);
               Vec3 var17 = var16.add(this.getVectorFromString(var10002, 1.0F, this.getSeatIndex((Entity)entity)).scale(force));
               Intrinsics.checkNotNullExpressionValue(var17, "add(...)");
               return var17;
            }

            Vec3 var14 = stringOrVec3.getVec3();
            Intrinsics.checkNotNull(var14);
            Vec3 vec3 = var14;
            Vector4d worldPosition = this.transformPosition(
               this.getTransformFromString(dismountInfo.getTransform()),
               vec3.x + stringOrVec3.getVec3().x,
               vec3.y + stringOrVec3.getVec3().y,
               vec3.z + stringOrVec3.getVec3().z
            );
            Vector4d worldPositionO = this.transformPosition(this.getTransformFromString(dismountInfo.getTransform()), vec3.x, vec3.y, vec3.z);
            Vec3 startPos = new Vec3(worldPositionO.x, worldPositionO.y, worldPositionO.z);
            Vec3 endPos = new Vec3(worldPosition.x, worldPosition.y, worldPosition.z);
            Vec3 var15 = this.getDeltaMovement().add(startPos.vectorTo(endPos).normalize().scale(force));
            Intrinsics.checkNotNullExpressionValue(var15, "add(...)");
            return var15;
         }
      }

      Vec3 var13 = this.getDeltaMovement();
      Intrinsics.checkNotNullExpressionValue(var13, "getDeltaMovement(...)");
      return var13;
   }

   @Nullable
   public final ResourceLocation getVehicleIcon() {
      return this.computed().getVehicleIcon();
   }

   public final boolean allowFreeCam() {
      return this.computed().getAllowFreeCam();
   }

   @NotNull
   public final Vec3 getUpVec(float ticks) {
      Matrix4d transform = this.getVehicleTransform(ticks);
      Vector4d force0 = this.transformPosition(transform, 0.0, 0.0, 0.0);
      Vector4d force1 = this.transformPosition(transform, 0.0, 1.0, 0.0);
      Vec3 var10000 = new Vec3(force0.x, force0.y, force0.z).vectorTo(new Vec3(force1.x, force1.y, force1.z));
      Intrinsics.checkNotNullExpressionValue(var10000, "vectorTo(...)");
      return var10000;
   }

   @NotNull
   public final Vec3 getRightVec(float ticks) {
      Matrix4d transform = this.getVehicleTransform(ticks);
      Vector4d force0 = this.transformPosition(transform, 0.0, 0.0, 0.0);
      Vector4d force1 = this.transformPosition(transform, -1.0, 0.0, 0.0);
      Vec3 var10000 = new Vec3(force0.x, force0.y, force0.z).vectorTo(new Vec3(force1.x, force1.y, force1.z));
      Intrinsics.checkNotNullExpressionValue(var10000, "vectorTo(...)");
      return var10000;
   }

   public void push(double pX, double pY, double pZ) {
   }

   @NotNull
   public final Vec3 getBarrelVector(float pPartialTicks) {
      Matrix4d transform = this.getBarrelTransform(pPartialTicks);
      Vector4d rootPosition = this.transformPosition(transform, 0.0, 0.0, 0.0);
      Vector4d targetPosition = this.transformPosition(transform, 0.0, 0.0, 1.0);
      Vec3 var10000 = new Vec3(rootPosition.x, rootPosition.y, rootPosition.z).vectorTo(new Vec3(targetPosition.x, targetPosition.y, targetPosition.z));
      Intrinsics.checkNotNullExpressionValue(var10000, "vectorTo(...)");
      return var10000;
   }

   public final float getBarrelXRot(float pPartialTicks) {
      return Mth.lerp(pPartialTicks, this.getTurretXRotO() - super.xRotO, this.getTurretXRot() - this.getXRot());
   }

   public final float getBarrelYRot(float pPartialTick) {
      return -Mth.wrapDegrees(Mth.rotLerp(pPartialTick, this.getTurretYRotO() - super.yRotO, this.getTurretYRot() - this.getYRot()));
   }

   public final float getGunXRot(float pPartialTicks) {
      return Mth.lerp(pPartialTicks, this.gunXRotO - super.xRotO, this.gunXRot - this.getXRot());
   }

   public final float getGunYRot(float pPartialTick) {
      return -Mth.wrapDegrees(Mth.rotLerp(pPartialTick, this.gunYRotO - super.yRotO, this.gunYRot - this.getYRot()));
   }

   public final float getTurretYaw(float pPartialTick) {
      return Mth.rotLerp(pPartialTick, this.getTurretYRotO(), this.getTurretYRot());
   }

   public final float getTurretPitch(float pPartialTick) {
      return Mth.lerp(pPartialTick, this.getTurretXRotO(), this.getTurretXRot());
   }

   @NotNull
   public final Vec3 getCameraPos(@NotNull Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      VehicleSeatPoseSnapshot var10000 = this.resolveVehicleSeatPose(entity, partialTicks, false);
      if (var10000 != null) {
         VehicleSeatPoseSnapshot it = var10000;
         int $i$a$_let_VehicleEntity$getCameraPos$1 = 0;
         return it.getEyePosition();
      } else {
         return VehicleVecUtils.INSTANCE.getCameraPos(this, entity, partialTicks);
      }
   }

   @NotNull
   public final Vec3 cameraDirection(@NotNull Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      VehicleSeatPoseSnapshot var10000 = this.resolveVehicleSeatPose(entity, partialTicks, false);
      if (var10000 != null) {
         Vec3 var5 = var10000.getDirection();
         if (var5 != null) {
            Vec3 it = var5;
            int $i$a$_let_VehicleEntity$cameraDirection$1 = 0;
            return it;
         }
      }

      return VehicleVecUtils.INSTANCE.getCameraDirection(this, entity, partialTicks);
   }

   @NotNull
   public final Vec3 getZoomPos(@NotNull Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      VehicleSeatPoseSnapshot var10000 = this.resolveVehicleSeatPose(entity, partialTicks, true);
      if (var10000 != null) {
         VehicleSeatPoseSnapshot it = var10000;
         int $i$a$_let_VehicleEntity$getZoomPos$1 = 0;
         return it.getEyePosition();
      } else {
         return VehicleVecUtils.INSTANCE.getZoomPos(this, entity, partialTicks);
      }
   }

   @NotNull
   public Vec3 getZoomDirection(@NotNull Entity entity, float partialTicks) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      VehicleSeatPoseSnapshot var10000 = this.resolveVehicleSeatPose(entity, partialTicks, true);
      if (var10000 != null) {
         Vec3 var5 = var10000.getDirection();
         if (var5 != null) {
            Vec3 it = var5;
            int $i$a$_let_VehicleEntity$getZoomDirection$1 = 0;
            return it;
         }
      }

      return VehicleVecUtils.INSTANCE.getZoomDirection(this, entity, partialTicks);
   }

   public double getMouseSensitivity() {
      return this.computed().getMouseSensitivity();
   }

   public final float getPassengerRenderScale() {
      return this.computed().getPassengerRenderScale();
   }

   public final float gearRot(float tickDelta) {
      FarVehiclePresentation var10000 = FarVehicleCopies.frame(this);
      if (var10000 != null) {
         FarVehicleSnapshot var2 = var10000.getSnapshot();
         if (var2 != null) {
            return var2.getGear();
         }
      }

      return Mth.lerp(tickDelta, this.gearRotO, this.gearRot);
   }

   public final float wingSweep(float partialTick) {
      FarVehiclePresentation var10000 = FarVehicleCopies.frame(this);
      if (var10000 != null) {
         FarFixedWingVisualState var2 = var10000.getFixedWingControls();
         if (var2 != null) {
            return var2.getWingSweep();
         }
      }

      return Mth.lerp(partialTick, this.wingSweepO, this.wingSweep);
   }

   public final float getMass() {
      return this.computed().getMass();
   }

   private final boolean hasFiniteFixedWingMotion(Vec3 motion) {
      double var2 = motion.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = motion.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = motion.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               var2 = motion.lengthSqr() * 400.0;
               if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public void setDeltaMovement(@NotNull Vec3 pDeltaMovement) {
      Intrinsics.checkNotNullParameter(pDeltaMovement, "pDeltaMovement");
      if (this.isFixedWingFlightVehicle()) {
         if (this.hasFiniteFixedWingMotion(pDeltaMovement)) {
            super.setDeltaMovement(pDeltaMovement);
         }
      } else {
         Vec3 currentMomentum = this.getDeltaMovement();
         double currentSpeedSq = currentMomentum.lengthSqr();
         double newSpeedSq = pDeltaMovement.lengthSqr();
         if (newSpeedSq > currentSpeedSq) {
            Vec3 acceleration = pDeltaMovement.subtract(currentMomentum);
            if (acceleration.lengthSqr() > 8.0) {
               Vec3 limitedAcceleration = acceleration.normalize().scale(0.125);
               Vec3 finalMomentum = currentMomentum.add(limitedAcceleration);
               Intrinsics.checkNotNull(finalMomentum);
               super.setDeltaMovement(this.limitGroundSpeed(finalMomentum));
               return;
            }
         }

         super.setDeltaMovement(this.limitGroundSpeed(pDeltaMovement));
      }
   }

   private final Vec3 limitGroundSpeed(Vec3 motion) {
      VehicleType var10000 = this.getVehicleType();
      switch (var10000 == null ? -1 : VehicleEntity.WhenMappings.$EnumSwitchMapping$8[var10000.ordinal()]) {
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
            double horizontalSq = motion.x * motion.x + motion.z * motion.z;
            double max = 3.0;
            if (horizontalSq <= max * max) {
               return motion;
            }

            double scale = max / java.lang.Math.sqrt(horizontalSq);
            return new Vec3(motion.x * scale, motion.y, motion.z * scale);
         default:
            return motion;
      }
   }

   public void addDeltaMovement(@NotNull Vec3 pAddend) {
      Intrinsics.checkNotNullParameter(pAddend, "pAddend");
      if (this.isFixedWingFlightVehicle()) {
         if (this.hasFiniteFixedWingMotion(pAddend)) {
            Vec3 motion = this.getDeltaMovement().add(pAddend);
            Intrinsics.checkNotNull(motion);
            if (this.hasFiniteFixedWingMotion(motion)) {
               super.setDeltaMovement(motion);
            }
         }
      } else {
         Vec3 pAddendx = pAddend;
         double length = pAddend.length();
         if (length > 0.1) {
            pAddendx = pAddend.scale(0.1 / length);
         }

         super.addDeltaMovement(pAddendx);
      }
   }

   public double getSensitivity(double original, boolean zoom, int seatIndex, boolean isOnGround) {
      SeatInfo seat = this.computed().seats().get(seatIndex);
      Vec3 sensitivity = seat.getSensitivity();
      return zoom
         ? sensitivity.x * original
         : (Minecraft.getInstance().options.getCameraType().isFirstPerson() ? sensitivity.y * original : sensitivity.z * original);
   }

   @Nullable
   public final ResourceLocation getVehicleItemIcon() {
      return this.computed().getContainerIcon();
   }

   public final boolean isEnclosed(int index) {
      List seats = this.computed().seats();
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(seats, index);
      if (var10000 == null) {
         return false;
      } else {
         SeatInfo seat = var10000;
         if (seat.isEnclosed() == null) {
            return seat.getHidePassenger();
         } else {
            Boolean var4 = seat.isEnclosed();
            Intrinsics.checkNotNull(var4);
            return var4;
         }
      }
   }

   public final boolean isEnclosed(@Nullable Entity passenger) {
      return this.isEnclosed(this.getSeatIndex(passenger));
   }

   public final boolean exposesPassengerToFire(@Nullable Entity passenger) {
      SeatInfo var10000 = this.getSeat(passenger);
      return (var10000 != null ? var10000.getExposedToFire() : false) && !this.isEnclosed(passenger);
   }

   public final boolean banHand(@Nullable LivingEntity entity) {
      int index = this.getSeatIndex((Entity)entity);
      GunData gunData = this.getGunData(index);
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(this.computed().seats(), index);
      if (var10000 == null) {
         return false;
      } else {
         SeatInfo seat = var10000;
         return gunData != null || seat.getBanHand();
      }
   }

   public final boolean hidePassenger(int index) {
      List seats = this.computed().seats();
      if (index >= 0 && index < seats.size()) {
         SeatInfo seat = (SeatInfo)seats.get(index);
         return seat.getHidePassenger();
      } else {
         return false;
      }
   }

   public final boolean hidePassenger(@Nullable Entity passenger) {
      return this.hidePassenger(this.getSeatIndex(passenger));
   }

   public final int getAmmoCount(@Nullable LivingEntity living) {
      GunData var10000 = this.getGunData(this.getSeatIndex((Entity)living));
      if (var10000 == null) {
         return 0;
      } else {
         GunData data = var10000;
         return this.getAmmo(data);
      }
   }

   public final int getAmmoCount(int seatIndex) {
      GunData var10000 = this.getGunData(seatIndex);
      if (var10000 == null) {
         return 0;
      } else {
         GunData data = var10000;
         return this.getAmmo(data);
      }
   }

   public final int getAmmoCount(@NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      GunData var10000 = this.getGunData(weaponName);
      if (var10000 == null) {
         return 0;
      } else {
         GunData data = var10000;
         return this.getAmmo(data);
      }
   }

   public final int getAmmo(@NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return data.useBackpackAmmo() ? data.backupAmmoCount.get() : data.ammo.get();
   }

   @NotNull
   public final CompoundTag createVehicleItemState() {
      ResourceLocation var10000 = ForgeRegistries.ENTITY_TYPES.getKey(this.getType());
      if (var10000 == null) {
         return new CompoundTag();
      } else {
         ResourceLocation typeId = var10000;
         CompoundTag full = new CompoundTag();
         this.addAdditionalSaveData(full);
         CompoundTag state = new CompoundTag();
         state.putInt("Schema", 1);
         state.putString("EntityType", typeId.toString());
         state.merge(VehicleItemDurableState.INSTANCE.project(full));
         CompoundTag var6 = this.armamentForVehicleItem();
         if (var6 != null) {
            CompoundTag it = var6;
            int $i$a$_let_VehicleEntity$createVehicleItemState$1 = 0;
            state.put("AircraftArmament", (Tag)it);
         }

         return state;
      }
   }

   private final CompoundTag armamentForVehicleItem() {
      Tag it = this.getPersistentData().get("BvpAircraftArmament");
      CompoundTag var10000 = it instanceof CompoundTag ? (CompoundTag)it : null;
      if ((it instanceof CompoundTag ? (CompoundTag)it : null) == null) {
         return null;
      } else {
         CompoundTag tag = var10000;
         CompoundTag var2 = tag.copy();
         int $i$a$_also_VehicleEntity$armamentForVehicleItem$1 = 0;
         var2.remove("LastFire");
         $i$a$_also_VehicleEntity$armamentForVehicleItem$1 = 0;
         return !var2.isEmpty() ? var2 : null;
      }
   }

   public final boolean restoreVehicleItemState(@NotNull CompoundTag state) {
      Intrinsics.checkNotNullParameter(state, "state");
      if (!this.level().isClientSide && !this.isRemoved() && !this.isWreck()) {
         ImmutableList var10000 = super.passengers;
         Intrinsics.checkNotNullExpressionValue(super.passengers, "passengers");
         if (((Collection)var10000).isEmpty()) {
            if (!this.isValidVehicleItemState(state)) {
               return false;
            }

            CompoundTag durable = VehicleItemDurableState.INSTANCE.forRestore(state, this.armsGunsOnFirstBoarding());

            boolean var3;
            try {
               boolean var10 = false;
               this.readAdditionalSaveData(durable);
               Tag var4 = state.get("AircraftArmament");
               CompoundTag var9 = var4 instanceof CompoundTag ? (CompoundTag)var4 : null;
               if ((var4 instanceof CompoundTag ? (CompoundTag)var4 : null) != null) {
                  CompoundTag it = var9;
                  int $i$a$_let_VehicleEntity$restoreVehicleItemState$1 = 0;
                  this.getPersistentData().put("BvpAircraftArmament", (Tag)it.copy());
               }

               label51: {
                  this.setWreck(false);
                  AircraftDamageSections.clearKillRoll(this);
                  this.setAircraftWreckStart(-1L);
                  this.setAircraftWreckMotionX(0.0F);
                  this.setAircraftWreckMotionY(0.0F);
                  this.setAircraftWreckMotionZ(0.0F);
                  this.setAircraftWreckWings(-1);
                  this.setAircraftWreckImpactTime(-1L);
                  this.aircraftWreckBounces = 0;
                  this.setSympatheticDetonated(false);
                  this.setTurretBurned(false);
                  this.setTurretBurnTimer(0);
                  Vec3 var10001 = Vec3.ZERO;
                  Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                  this.setDeltaMovement(var10001);
                  this.deltaMovementO = Vec3.ZERO;
                  this.setPower(0.0F);
                  this.setServerYaw(this.getYRot());
                  this.setServerPitch(this.getXRot());
                  this.getAcceptedHelicopterAtgmCameraRays().clear();
                  if (!this.isWreck() && super.passengers.isEmpty()) {
                     float var8 = this.getHealth();
                     if (!Float.isInfinite(var8) && !Float.isNaN(var8) && this.getHealth() >= 0.0F) {
                        var10 = true;
                        break label51;
                     }
                  }

                  var10 = false;
               }

               var3 = var10;
            } catch (RuntimeException var7) {
               var3 = false;
            }

            return var3;
         }
      }

      return false;
   }

   private final boolean isValidVehicleItemState(CompoundTag state) {
      ResourceLocation var10000 = ForgeRegistries.ENTITY_TYPES.getKey(this.getType());
      if (var10000 != null) {
         String var19 = var10000.toString();
         if (var19 != null) {
            String expectedType = var19;
            if (state.getInt("Schema") == 1 && Intrinsics.areEqual(state.getString("EntityType"), expectedType)) {
               Set var20 = state.getAllKeys();
               Intrinsics.checkNotNullExpressionValue(var20, "getAllKeys(...)");
               var $this$any$iv = var20;
               int $i$f$any = 0;
               boolean var21;
               if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                  var21 = false;
               } else {
                  Iterator var5 = $this$any$iv.iterator();

                  while (true) {
                     if (!var5.hasNext()) {
                        var21 = false;
                        break;
                     }

                     Object element$iv = var5.next();
                     String it = (String)element$iv;
                     int $i$a$_any_VehicleEntity$isValidVehicleItemState$1 = 0;
                     if (!Intrinsics.areEqual(it, "Schema")
                        && !Intrinsics.areEqual(it, "EntityType")
                        && !Intrinsics.areEqual(it, "AircraftArmament")
                        && !VehicleItemDurableState.INSTANCE.getKeys().contains(it)) {
                        var21 = true;
                        break;
                     }
                  }
               }

               if (!var21) {
                  Pair[] var12 = new Pair[]{
                     TuplesKt.to("Health", this.getMaxHealth()),
                     TuplesKt.to("TurretHealth", this.getTurretMaxHealth()),
                     TuplesKt.to("LeftWheelHealth", this.getWheelMaxHealth()),
                     TuplesKt.to("RightWheelHealth", this.getWheelMaxHealth()),
                     TuplesKt.to("MainEngineHealth", this.getEngineMaxHealth()),
                     TuplesKt.to("SubEngineHealth", this.getEngineMaxHealth())
                  };
                  Pair[] healthFields = var12;
                  $i$f$any = 0;

                  for (int var15 = var12.length; $i$f$any < var15; $i$f$any++) {
                     Pair var16 = healthFields[$i$f$any];
                     String key = (String)var16.component1();
                     float maximum = ((Number)var16.component2()).floatValue();
                     if (!state.contains(key, 5)) {
                        return false;
                     }

                     float value = state.getFloat(key);
                     if (Float.isInfinite(maximum)
                        || Float.isNaN(maximum)
                        || maximum < 0.0F
                        || Float.isInfinite(value)
                        || Float.isNaN(value)
                        || value < 0.0F
                        || value > maximum + 0.001F) {
                        return false;
                     }
                  }

                  if (!VehicleItemDurableState.INSTANCE.validBoardingMarker(state)) {
                     return false;
                  }

                  if (state.contains("Override") && !state.contains("Override", 8)) {
                     return false;
                  }

                  if (state.contains("WeaponState") && !(state.get("WeaponState") instanceof CompoundTag)) {
                     return false;
                  }

                  if (state.contains("Inventory") && !(state.get("Inventory") instanceof CompoundTag)) {
                     return false;
                  }

                  if (state.contains("Energy") && !(state.get("Energy") instanceof IntTag)) {
                     return false;
                  }

                  if (state.contains("SBWModuleStates") && !this.validVehicleItemModuleState(state.get("SBWModuleStates"))) {
                     return false;
                  }

                  if (state.contains("DogTagIcon") && !this.validVehicleItemDogTag(state.get("DogTagIcon"))) {
                     return false;
                  }

                  if (state.contains("BvpSpentEraBricks") && !(state.get("BvpSpentEraBricks") instanceof CompoundTag)) {
                     return false;
                  }

                  if (state.contains("AircraftArmament") && !(state.get("AircraftArmament") instanceof CompoundTag)) {
                     return false;
                  }

                  boolean weaponIndicesOptional = this.getMaxPassengers() == 0;
                  if (this.validVehicleItemWeaponIndices(state.get("SelectedWeapon"), weaponIndicesOptional)
                     && this.validVehicleItemWeaponIndices(state.get("SecondaryWeapon"), weaponIndicesOptional)) {
                     return true;
                  }

                  return false;
               }
            }

            return false;
         }
      }

      return false;
   }

   private final boolean validVehicleItemWeaponIndices(Tag tag, boolean allowMissing) {
      if (tag == null) {
         return allowMissing;
      } else if (tag instanceof IntArrayTag && ((IntArrayTag)tag).getAsIntArray().length == this.getMaxPassengers()) {
         int seatIndex = 0;

         for (int var4 = ((IntArrayTag)tag).getAsIntArray().length; seatIndex < var4; seatIndex++) {
            int weaponCount = this.getWeaponIds(seatIndex).size();
            int index = ((IntArrayTag)tag).getAsIntArray()[seatIndex];
            if (index < -1 || index >= weaponCount) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private final boolean validVehicleItemModuleState(Tag tag) {
      if (!(tag instanceof CompoundTag)) {
         return false;
      } else {
         for (String id : ((CompoundTag)tag).getAllKeys()) {
            if (ResourceLocation.tryParse(id) == null) {
               return false;
            }

            Tag health = ((CompoundTag)tag).get(id);
            CompoundTag var10000 = health instanceof CompoundTag ? (CompoundTag)health : null;
            if ((health instanceof CompoundTag ? (CompoundTag)health : null) == null) {
               return false;
            }

            CompoundTag state = var10000;
            float maximum = state.getFloat("MaxHealth");
            float healthx = state.getFloat("Health");
            if (Float.isInfinite(maximum)
               || Float.isNaN(maximum)
               || maximum <= 0.0F
               || Float.isInfinite(healthx)
               || Float.isNaN(healthx)
               || healthx < 0.0F
               || healthx > maximum) {
               return false;
            }
         }

         return true;
      }
   }

   private final boolean validVehicleItemDogTag(Tag tag) {
      if (!(tag instanceof ListTag)) {
         return false;
      } else {
         Iterable $this$all$iv = (Iterable)tag;
         int $i$f$all = 0;
         boolean var10000;
         if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
            var10000 = true;
         } else {
            Iterator var4 = $this$all$iv.iterator();

            while (true) {
               if (!var4.hasNext()) {
                  var10000 = true;
                  break;
               }

               Object element$iv = var4.next();
               Tag entry = (Tag)element$iv;
               int $i$a$_all_VehicleEntity$validVehicleItemDogTag$1 = 0;
               if (!(entry instanceof IntArrayTag) || ((IntArrayTag)entry).getAsIntArray().length > 16) {
                  var10000 = false;
                  break;
               }
            }
         }

         return var10000;
      }
   }

   @Nullable
   public ItemStack getPickResult() {
      ItemStack var1 = VehicleItemLifecycleProviders.createFromEntity(this);
      if (var1 != null) {
         int $i$a$_let_VehicleEntity$getPickResult$1 = 0;
         return var1;
      } else if (!this.getRetrieveItems().isEmpty()) {
         return (ItemStack)CollectionsKt.firstOrNull(this.getRetrieveItems());
      } else {
         ContainerBlockItem.Companion var10000 = ContainerBlockItem.Companion;
         EntityType var10001 = this.getType();
         Intrinsics.checkNotNullExpressionValue(var10001, "getType(...)");
         return var10000.createInstance(var10001);
      }
   }

   public boolean useAircraftCamera(int seatIndex) {
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(this.computed().seats(), seatIndex);
      if (var10000 != null) {
         CameraPos var2 = var10000.getCameraPos();
         if (var2 != null) {
            return var2.getUseAircraftCamera();
         }
      }

      return false;
   }

   @OnlyIn(Dist.CLIENT)
   @Nullable
   public Vec2 getCameraRotation(float partialTicks, @NotNull Player player, boolean zoom, boolean isFirstPerson) {
      Intrinsics.checkNotNullParameter(player, "player");
      return VehicleCameraResolver.INSTANCE.rotation(new VehicleCameraRequest(this, player, partialTicks, zoom, isFirstPerson));
   }

   @OnlyIn(Dist.CLIENT)
   @Nullable
   public Vec3 getCameraPosition(float partialTicks, @NotNull Player player, boolean zoom, boolean isFirstPerson) {
      Intrinsics.checkNotNullParameter(player, "player");
      return VehicleCameraResolver.INSTANCE.position(new VehicleCameraRequest(this, player, partialTicks, zoom, isFirstPerson));
   }

   @OnlyIn(Dist.CLIENT)
   public final boolean useFixedCameraPos(@Nullable Entity entity) {
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(this.computed().seats(), this.getSeatIndex(entity));
      if (var10000 != null) {
         CameraPos var2 = var10000.getCameraPos();
         if (var2 != null) {
            return var2.getUseFixedCameraPos();
         }
      }

      return false;
   }

   @NotNull
   public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
      Intrinsics.checkNotNullParameter(cap, "cap");
      if (cap == ForgeCapabilities.ENERGY && this.hasEnergyStorage()) {
         LazyOptional var4 = this.inventoryEnergyService.energyCapability().cast();
         Intrinsics.checkNotNullExpressionValue(var4, "cast(...)");
         return var4;
      } else if (cap == ForgeCapabilities.ITEM_HANDLER && this.hasContainer()) {
         LazyOptional var3 = this.inventoryEnergyService.itemCapability().cast();
         Intrinsics.checkNotNullExpressionValue(var3, "cast(...)");
         return var3;
      } else {
         LazyOptional var10000 = super.getCapability(cap, side);
         Intrinsics.checkNotNullExpressionValue(var10000, "getCapability(...)");
         return var10000;
      }
   }

   @NotNull
   public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap) {
      Intrinsics.checkNotNullParameter(cap, "cap");
      return this.getCapability(cap, null);
   }

   public void invalidateCaps() {
      super.invalidateCaps();
      if (this.hasContainer()) {
         this.inventoryEnergyService.invalidateItemCapability();
      }

      if (this.hasEnergyStorage()) {
         this.inventoryEnergyService.invalidateEnergyCapability();
      }
   }

   public void reviveCaps() {
      super.reviveCaps();
      if (this.hasContainer()) {
         this.inventoryEnergyService.reviveItemCapability();
      }

      if (this.hasEnergyStorage()) {
         this.inventoryEnergyService.reviveEnergyCapability();
      }
   }

   public final double getDefaultZoom(@Nullable Entity entity) {
      GunData gunData = this.getGunData(this.getSeatIndex(entity));
      return gunData != null ? gunData.get(GunProp.DEFAULT_ZOOM).doubleValue() : 1.0;
   }

   public boolean canCrushEntities() {
      return true;
   }

   public final void fixedEngine() {
      this.move(MoverType.SELF, new Vec3(0.0, this.getDeltaMovement().y, 0.0));
      if (this.onGround()) {
         Vec3 var10001 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         this.setDeltaMovement(var10001);
      } else {
         this.setDeltaMovement(new Vec3(0.0, this.getDeltaMovement().y, 0.0));
      }
   }

   public final void releaseSmokeDecoy(@NotNull Vec3 vec3) {
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      VehicleWeaponUtils.releaseSmokeDecoy(this, vec3);
   }

   public final void releaseDecoy() {
      if (AircraftCountermeasures.Companion.definition(this) == null) {
         VehicleWeaponUtils.releaseDecoy(this);
      }
   }

   public final double getLastAircraftGLoad$superbwarfare() {
      return this.lastAircraftGLoad;
   }

   public final void setLastAircraftGLoad$superbwarfare(double var1) {
      this.lastAircraftGLoad = var1;
   }

   public final int getFlareLevel() {
      return ((Number)super.entityData.get(AIRCRAFT_COUNTERMEASURE_LEVELS)).intValue() & 0xFF;
   }

   public final int getChaffLevel() {
      AircraftCountermeasureWire var10000 = AircraftCountermeasureWire.INSTANCE;
      Object var10001 = super.entityData.get(AIRCRAFT_COUNTERMEASURE_LEVELS);
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      return var10000.chaff(((Number)var10001).intValue());
   }

   public final int getAircraftThreatLevel() {
      AircraftCountermeasureWire var10000 = AircraftCountermeasureWire.INSTANCE;
      Object var10001 = super.entityData.get(AIRCRAFT_COUNTERMEASURE_LEVELS);
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      return var10000.threat(((Number)var10001).intValue());
   }

   public final boolean isChaffEmitting() {
      AircraftCountermeasureWire var10000 = AircraftCountermeasureWire.INSTANCE;
      Object var10001 = super.entityData.get(AIRCRAFT_COUNTERMEASURE_LEVELS);
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      return var10000.emitting(((Number)var10001).intValue());
   }

   public final boolean isRadarEmitting() {
      AircraftCountermeasureWire var10000 = AircraftCountermeasureWire.INSTANCE;
      Object var10001 = super.entityData.get(AIRCRAFT_COUNTERMEASURE_LEVELS);
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      return var10000.radarEmitting(((Number)var10001).intValue());
   }

   public final int getIncomingMissileWarning() {
      AircraftCountermeasureWire var10000 = AircraftCountermeasureWire.INSTANCE;
      Object var10001 = super.entityData.get(AIRCRAFT_COUNTERMEASURE_LEVELS);
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      return var10000.incoming(((Number)var10001).intValue());
   }

   public final int getFlareCooldownTicks() {
      AircraftCountermeasureWire var10000 = AircraftCountermeasureWire.INSTANCE;
      Object var10001 = super.entityData.get(AIRCRAFT_COUNTERMEASURE_TIMERS);
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      return var10000.flareCooldown(((Number)var10001).intValue());
   }

   public final int getChaffCooldownTicks() {
      AircraftCountermeasureWire var10000 = AircraftCountermeasureWire.INSTANCE;
      Object var10001 = super.entityData.get(AIRCRAFT_COUNTERMEASURE_TIMERS);
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      return var10000.chaffCooldown(((Number)var10001).intValue());
   }

   @NotNull
   public final AircraftCountermeasures.Program getCountermeasureProgram() {
      AircraftCountermeasures.Program.Companion var10000 = AircraftCountermeasures.Program.Companion;
      AircraftCountermeasureWire var10001 = AircraftCountermeasureWire.INSTANCE;
      Object var10002 = super.entityData.get(AIRCRAFT_COUNTERMEASURE_TIMERS);
      Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
      return var10000.fromCode(var10001.program(((Number)var10002).intValue()));
   }

   public final int getChaffBurstSeq() {
      AircraftCountermeasureWire var10000 = AircraftCountermeasureWire.INSTANCE;
      Object var10001 = super.entityData.get(AIRCRAFT_COUNTERMEASURE_TIMERS);
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      return var10000.chaffBurstSeq(((Number)var10001).intValue());
   }

   public final int getFlareBurstSeq() {
      AircraftCountermeasureWire var10000 = AircraftCountermeasureWire.INSTANCE;
      Object var10001 = super.entityData.get(AIRCRAFT_COUNTERMEASURE_TIMERS);
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      return var10000.flareBurstSeq(((Number)var10001).intValue());
   }

   public final void cycleCountermeasureProgram(@NotNull ServerPlayer player) {
      Intrinsics.checkNotNullParameter(player, "player");
      this.aircraftCountermeasures.cycleProgram(player);
   }

   public final void acceptCrewCountermeasureInput(@NotNull ServerPlayer player, short keys) {
      Intrinsics.checkNotNullParameter(player, "player");
      if (player.getVehicle() == this && !player.isSpectator() && player.isAlive()) {
         this.aircraftCountermeasures.acceptCrewInput(this.level().getGameTime(), (keys & 64) != 0, (keys & 512) != 0);
      }
   }

   @Nullable
   public final Pair<Integer, Integer> getCountermeasureCartridges() {
      Integer it = (Integer)super.entityData.get(AIRCRAFT_COUNTERMEASURE_TIMERS);
      int $i$a$_let_VehicleEntity$getCountermeasureCartridges$1 = 0;
      AircraftCountermeasureWire var10000 = AircraftCountermeasureWire.INSTANCE;
      Intrinsics.checkNotNull(it);
      return var10000.hasCounts(it)
         ? TuplesKt.to(AircraftCountermeasureWire.INSTANCE.flareCount(it), AircraftCountermeasureWire.INSTANCE.chaffCount(it))
         : null;
   }

   public final void publishAircraftCountermeasures$superbwarfare(int levels, int timers) {
      if (!this.level().isClientSide) {
         super.entityData.set(AIRCRAFT_COUNTERMEASURE_LEVELS, levels);
         super.entityData.set(AIRCRAFT_COUNTERMEASURE_TIMERS, timers);
      }
   }

   public final void terrainCompact(@NotNull List<Vec3> positions) {
      Intrinsics.checkNotNullParameter(positions, "positions");
      VehicleMotionUtils.INSTANCE.terrainCompact(this, positions);
   }

   @NotNull
   public final Matrix4d getWheelsTransform(float partialTicks) {
      return VehicleMotionUtils.INSTANCE.getWheelsTransform(this, partialTicks);
   }

   public final void moveOnDragonTeeth() {
      if (!this.usesAircraftTerrainContact()) {
         if (!(this instanceof DeckSurfaceEntity)) {
            VehicleMotionUtils.INSTANCE.handleVehicleMoveOnDragonTeeth(this);
         }
      }
   }

   public final void collideBlocks() {
      if (!this.usesAircraftTerrainContact()) {
         if (!(this instanceof DeckSurfaceEntity)) {
            if (super.tickCount % 4 == 0) {
               if (this.computed().getEngineType() != EngineType.FIXED) {
                  if (!(this.getDeltaMovement().lengthSqr() < 0.01)) {
                     VehicleMotionUtils.INSTANCE.collideBlocks(this);
                  }
               }
            }
         }
      }
   }

   @Nullable
   public final Entity getLastAttacker() {
      Level var10000 = this.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      return EntityFindUtil.findEntity(var10000, this.getLastAttackerUUID());
   }

   @NotNull
   public AABB fitEntityCollisionBounds(@NotNull AABB nativeBounds) {
      Intrinsics.checkNotNullParameter(nativeBounds, "nativeBounds");
      return nativeBounds;
   }

   @Override
   public boolean usesDetailedProjectileCollision() {
      return this.isInitialized && !this.computed().getAircraftSurfaceModules().isEmpty();
   }

   @Nullable
   @Override
   public ProjectileCollisionTarget.Hit clipProjectile(@NotNull Vec3 start, @NotNull Vec3 end) {
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      return AircraftSurfaceModules.clipProjectile(this, start, end);
   }

   public boolean usesAircraftHitMesh() {
      return false;
   }

   @NotNull
   public List<ResourceLocation> aircraftHitModules(@NotNull Vec3 start, @NotNull Vec3 end) {
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      return CollectionsKt.emptyList();
   }

   @Nullable
   public Map<ResourceLocation, float[]> aircraftHitMeshOutline() {
      return null;
   }

   public double detailedProjectileRadius() {
      return 0.0;
   }

   @NotNull
   protected AABB makeBoundingBox() {
      if (this.isInitialized && !this.level().isClientSide) {
         AircraftSurfaceProjectileIndex.INSTANCE.update(this);
      }

      if (this.level().isClientSide) {
         AABB physical = FarVehicleCopies.INSTANCE.visualBounds(this);
         if (physical != null) {
            int $i$a$_let_VehicleEntity$makeBoundingBox$1 = 0;
            return physical;
         }
      }

      AircraftCollisionSnapshot physical = this.getAircraftCollisionSnapshot(1.0F);
      if (physical != null) {
         AircraftCollisionIndex.INSTANCE.update(this, physical.getQueryBounds());
         return physical.getQueryBounds();
      } else {
         if (this.isInitialized) {
            AircraftCollisionIndex.INSTANCE.remove(this);
         }

         AABB var10001 = super.makeBoundingBox();
         Intrinsics.checkNotNullExpressionValue(var10001, "makeBoundingBox(...)");
         return this.fitEntityCollisionBounds(var10001);
      }
   }

   @Nullable
   public final AircraftCollisionSnapshot getAircraftCollisionSnapshot(float partialTicks) {
      if (this.isInitialized && this.usesAircraftTerrainContact()) {
         AircraftTerrainContact var10000 = this.computed().getAircraftTerrainContact();
         if (var10000 == null) {
            return null;
         } else {
            AircraftTerrainContact definition = var10000;
            int mask = AircraftWreckBreakup.mask(this);
            boolean impacted = this.getAircraftWreckImpactTime() >= 0L;
            if (this.sectionCollisionTick != super.tickCount) {
               this.sectionCollisionTick = super.tickCount;
               List gone = AircraftDamageSections.goneBoxes(this);
               if (gone.size() != this.goneSectionBoxes.size()) {
                  this.collisionMemo = null;
               }

               this.goneSectionBoxes = gone;
            }

            boolean memoable = partialTicks == 1.0F;
            if (memoable) {
               AircraftCollisionSnapshot memo = this.collisionMemo;
               if (memo != null
                  && this.collisionMemoTick == super.tickCount
                  && this.collisionMemoX == this.getX()
                  && this.collisionMemoY == this.getY()
                  && this.collisionMemoZ == this.getZ()
                  && this.collisionMemoYaw == this.getYRot()
                  && this.collisionMemoPitch == this.getXRot()
                  && this.collisionMemoRoll == this.roll
                  && this.collisionMemoGear == this.getSynchedGearRot()
                  && this.collisionMemoMask == mask
                  && this.collisionMemoImpact == impacted
                  && this.collisionMemoDefinition == definition) {
                  return memo;
               }
            }

            AircraftCollisionSnapshot.Companion var22 = AircraftCollisionSnapshot.Companion;
            Matrix4d var10002 = this.getVehicleTransform(partialTicks);
            float var10003 = this.getSynchedGearRot();
            var $this$any$iv = definition.bodyVolumes();
            float var16 = var10003;
            Matrix4d var15 = var10002;
            AircraftCollisionSnapshot.Companion var13 = var22;
            int $i$f$any = 0;
            boolean var23;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               var23 = false;
            } else {
               label144: {
                  for (Object element$iv : $this$any$iv) {
                     AircraftTerrainBox it = (AircraftTerrainBox)element$iv;
                     int $i$a$_any_VehicleEntity$getAircraftCollisionSnapshot$snapshot$1 = 0;
                     if (!Intrinsics.areEqual(it.getBone(), "hull")) {
                        var23 = true;
                        break label144;
                     }
                  }

                  var23 = false;
               }
            }

            boolean var19 = var23;
            AircraftCollisionSnapshot snapshot = var13.create(
               definition,
               var15,
               var16,
               mask,
               impacted,
               var19 ? AircraftSurfaceModules.INSTANCE.boneMatrices$superbwarfare(this, partialTicks) : null,
               this.goneSectionBoxes,
               AircraftDamageSections.surfaceBoxes(this)
            );
            if (memoable) {
               this.collisionMemo = snapshot;
               this.collisionMemoTick = super.tickCount;
               this.collisionMemoX = this.getX();
               this.collisionMemoY = this.getY();
               this.collisionMemoZ = this.getZ();
               this.collisionMemoYaw = this.getYRot();
               this.collisionMemoPitch = this.getXRot();
               this.collisionMemoRoll = this.roll;
               this.collisionMemoGear = this.getSynchedGearRot();
               this.collisionMemoMask = mask;
               this.collisionMemoImpact = impacted;
               this.collisionMemoDefinition = definition;
            }

            return snapshot;
         }
      } else {
         return null;
      }
   }

   public final void refreshSectionCollision$superbwarfare() {
      this.sectionCollisionTick = Integer.MIN_VALUE;
      this.collisionMemo = null;
   }

   @JvmOverloads
   @Nullable
   public final EntityHitResult clipPhysicalCollision(@NotNull Vec3 start, @NotNull Vec3 end, float partialTicks) {
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      AircraftCollisionSnapshot var10000 = this.getAircraftCollisionSnapshot(partialTicks);
      if (var10000 != null) {
         Vec3 var5 = var10000.clip(start, end);
         if (var5 != null) {
            Vec3 point = var5;
            return new EntityHitResult(this, point);
         }
      }

      return null;
   }

   // $VF: synthetic method
   public static EntityHitResult clipPhysicalCollision$default(VehicleEntity var0, Vec3 var1, Vec3 var2, float var3, int var4, Object var5) {
      if (var5 != null) {
         throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: clipPhysicalCollision");
      } else {
         if ((var4 & 4) != 0) {
            var3 = 1.0F;
         }

         return var0.clipPhysicalCollision(var1, var2, var3);
      }
   }

   @NotNull
   public final List<OBB> entityCollisionObbs$superbwarfare() {
      AircraftCollisionSnapshot var10000 = this.getAircraftCollisionSnapshot(1.0F);
      if (var10000 != null) {
         List var1 = var10000.activeObbs$superbwarfare();
         if (var1 != null) {
            return var1;
         }
      }

      return this.getOBBs();
   }

   public final boolean usesAircraftPhysicalCollision$superbwarfare() {
      return this.isInitialized && this.usesAircraftTerrainContact();
   }

   private final void withBoundsBatch(Function0<Unit> block) {
      int $i$f$withBoundsBatch = 0;
      int var3 = this.boundsBatch++;

      try {
         block.invoke();
      } finally {
         InlineMarker.finallyStart(1);
         this.boundsBatch += -1;
         if (this.boundsBatch == 0 && this.boundsPending) {
            this.boundsPending = false;
            this.refreshPhysicalCollisionBounds();
         }

         InlineMarker.finallyEnd(1);
      }
   }

   private final void refreshPhysicalCollisionBounds() {
      if (this.boundsBatch > 0) {
         this.boundsPending = true;
      } else if (this.isInitialized) {
         if (!this.usesAircraftTerrainContact()) {
            AircraftCollisionIndex.INSTANCE.remove(this);
         } else {
            this.setBoundingBox(this.makeBoundingBox());
         }
      }
   }

   public void setXRot(float value) {
      super.setXRot(value);
      this.refreshPhysicalCollisionBounds();
   }

   public void setYRot(float value) {
      super.setYRot(value);
      this.refreshPhysicalCollisionBounds();
   }

   public void onAddedToWorld() {
      super.onAddedToWorld();
      if (!this.level().isClientSide) {
         AircraftSurfaceProjectileIndex.INSTANCE.update(this);
      }

      this.refreshPhysicalCollisionBounds();
      this.updateOBB();
   }

   public void onRemovedFromWorld() {
      AircraftSurfaceProjectileIndex.INSTANCE.remove(this);
      AircraftCollisionIndex.INSTANCE.remove(this);
      super.onRemovedFromWorld();
   }

   @Override
   public boolean isInObb(@NotNull Entity entity, @NotNull Vec3 movement) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(movement, "movement");
      return this.usesAircraftPhysicalCollision$superbwarfare()
            || entity instanceof VehicleEntity && ((VehicleEntity)entity).usesAircraftPhysicalCollision$superbwarfare()
         ? VehicleEntityContacts.INSTANCE.find(this, entity, movement) != null
         : OBBEntity.DefaultImpls.isInObb(this, entity, movement);
   }

   @NotNull
   public AABB getMovementCollisionBounds() {
      return this.makeBoundingBox();
   }

   @NotNull
   public final Vec3 vCollide(@NotNull Vec3 pVec) {
      Intrinsics.checkNotNullParameter(pVec, "pVec");
      return VehicleCollisionEnvironmentService.collide$default(this.vehicleCollisionEnvironmentService, pVec, false, 2, null);
   }

   public final void vMove(@NotNull MoverType pType, @NotNull Vec3 pPos) {
      Intrinsics.checkNotNullParameter(pType, "pType");
      Intrinsics.checkNotNullParameter(pPos, "pPos");
      VehicleCollisionEnvironmentService.move$default(this.vehicleCollisionEnvironmentService, pType, pPos, false, null, 12, null);
   }

   @NotNull
   public final Vec3 resolveCollisionBoundingBox$superbwarfare(
      @NotNull Vec3 movement, @NotNull AABB bounds, @NotNull List<? extends VoxelShape> entityCollisions
   ) {
      Intrinsics.checkNotNullParameter(movement, "movement");
      Intrinsics.checkNotNullParameter(bounds, "bounds");
      Intrinsics.checkNotNullParameter(entityCollisions, "entityCollisions");
      Vec3 var10000 = Entity.collideBoundingBox(this, movement, bounds, this.level(), entityCollisions);
      Intrinsics.checkNotNullExpressionValue(var10000, "collideBoundingBox(...)");
      return var10000;
   }

   @NotNull
   public final Vec3 backOffFromEdgeForCollision$superbwarfare(@NotNull Vec3 movement, @NotNull MoverType movementType) {
      Intrinsics.checkNotNullParameter(movement, "movement");
      Intrinsics.checkNotNullParameter(movementType, "movementType");
      Vec3 var10000 = this.maybeBackOffFromEdge(movement, movementType);
      Intrinsics.checkNotNullExpressionValue(var10000, "maybeBackOffFromEdge(...)");
      return var10000;
   }

   public final boolean isHorizontalCollisionMinorForCollision$superbwarfare(@NotNull Vec3 resolvedMovement) {
      Intrinsics.checkNotNullParameter(resolvedMovement, "resolvedMovement");
      return this.isHorizontalCollisionMinor(resolvedMovement);
   }

   public final void setOnGroundForCollision$superbwarfare(boolean collidedBelow, @NotNull Vec3 resolvedMovement) {
      Intrinsics.checkNotNullParameter(resolvedMovement, "resolvedMovement");
      this.setOnGroundWithKnownMovement(collidedBelow, resolvedMovement);
   }

   protected void checkSupportingBlock(boolean onGround, @Nullable Vec3 movement) {
      if (onGround) {
         AABB bounds = this.getBoundingBox();
         AABB below = new AABB(bounds.minX, bounds.minY - 1.0E-6, bounds.minZ, bounds.maxX, bounds.minY, bounds.maxZ);
         VehicleSupportingBlockSearch var10000 = this.supportingBlockSearch;
         Level var10001 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10001, "level(...)");
         boolean found = var10000.find(var10001, this, below);
         if (found || super.onGroundNoBlocks) {
            super.mainSupportingBlockPos = this.supportingBlockOptional(found);
         } else if (movement != null) {
            var10000 = this.supportingBlockSearch;
            var10001 = this.level();
            Intrinsics.checkNotNullExpressionValue(var10001, "level(...)");
            Entity var10002 = this;
            AABB var10003 = below.move(-movement.x, 0.0, -movement.z);
            Intrinsics.checkNotNullExpressionValue(var10003, "move(...)");
            found = var10000.find(var10001, var10002, var10003);
            super.mainSupportingBlockPos = this.supportingBlockOptional(found);
         }

         super.onGroundNoBlocks = !found;
      } else {
         super.onGroundNoBlocks = false;
         if (super.mainSupportingBlockPos.isPresent()) {
            super.mainSupportingBlockPos = Optional.empty();
         }
      }
   }

   private final Optional<BlockPos> supportingBlockOptional(boolean found) {
      if (!found) {
         Optional var6 = Optional.empty();
         Intrinsics.checkNotNullExpressionValue(var6, "empty(...)");
         return var6;
      } else {
         VehicleSupportingBlockSearch search = this.supportingBlockSearch;
         Optional current = super.mainSupportingBlockPos;
         if (current.isPresent()) {
            Object var10000 = current.get();
            Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
            BlockPos p = (BlockPos)var10000;
            if (p.getX() == search.getX() && p.getY() == search.getY() && p.getZ() == search.getZ()) {
               Intrinsics.checkNotNull(current);
               return current;
            }
         }

         Optional var5 = Optional.of(new BlockPos(search.getX(), search.getY(), search.getZ()));
         Intrinsics.checkNotNullExpressionValue(var5, "of(...)");
         return var5;
      }
   }

   public final void acceptWheelSupportPitch$superbwarfare(float pitch) {
      this.applyVehicleFlightAttitude(this.getYRot(), pitch, this.roll);
      this.vehicleFlightController.acceptGroundContactPitch(pitch);
   }

   @NotNull
   public final BlockPos getOnPositionForCollision$superbwarfare(float offset) {
      BlockPos var10000 = this.getOnPos(offset);
      Intrinsics.checkNotNullExpressionValue(var10000, "getOnPos(...)");
      return var10000;
   }

   private final boolean usesAircraftTerrainContact() {
      if (this.getVehicleType() == VehicleType.AIRPLANE || this.getVehicleType() == VehicleType.HELICOPTER) {
         AircraftTerrainContact var10000 = this.computed().getAircraftTerrainContact();
         if (var10000 != null ? var10000.valid() : false) {
            return true;
         }
      }

      return false;
   }

   public void move(@NotNull MoverType movementType, @NotNull Vec3 movement) {
      Intrinsics.checkNotNullParameter(movementType, "movementType");
      Intrinsics.checkNotNullParameter(movement, "movement");
      AircraftTerrainContact aircraftTerrain = this.computed().getAircraftTerrainContact();
      if (this.level().isClientSide
         || aircraftTerrain == null
         || !aircraftTerrain.valid()
         || this.getVehicleType() != VehicleType.AIRPLANE && this.getVehicleType() != VehicleType.HELICOPTER) {
         boolean fixedWing = this.isFixedWingFlightVehicle();
         Vec3 previousPosition = this.position();
         Vec3 incomingVelocity = this.getDeltaMovement();
         if (fixedWing && !this.level().isClientSide) {
            this.fixedWingGroundContactService.beginMove(movement);
            this.vehicleCollisionEnvironmentService.move(movementType, movement, false, _a0 -> VehicleEntity.move$lambda$202(this, _a0));
         } else {
            VehicleCollisionEnvironmentService.move$default(
               this.vehicleCollisionEnvironmentService, movementType, movement, !fixedWing && !this.level().isClientSide, null, 8, null
            );
         }

         if (fixedWing) {
            FixedWingGroundContactService var10000 = this.fixedWingGroundContactService;
            Intrinsics.checkNotNull(incomingVelocity);
            Intrinsics.checkNotNull(previousPosition);
            var10000.afterMove(movement, incomingVelocity, previousPosition);
         } else if (!(this.lastTickSpeed < 0.2) && this.collisionCoolDown <= 0 && !(this instanceof DroneEntity)) {
            Entity driver = this.getLastDriver();
            if (super.verticalCollision) {
               if (this.getVehicleType() == VehicleType.AIRPLANE
                  && (this.getSynchedGearRot() > 0.15 && !(this instanceof Tom6Entity) || Mth.abs(this.roll) > 20.0F || Mth.abs(this.getXRot()) > 30.0F)) {
                  RegistryAccess var11 = this.level().registryAccess();
                  Intrinsics.checkNotNullExpressionValue(var11, "registryAccess(...)");
                  Entity var16 = this;
                  Entity var19 = driver;
                  if (driver == null) {
                     var19 = this;
                  }

                  this.hurt(
                     ModDamageTypes.causeVehicleStrikeDamage(var11, var16, var19),
                     this.isWreck() ? 0.0F : (float)((8 + Mth.abs(this.roll * 0.2F)) * (this.lastTickSpeed - 0.4) * (this.lastTickSpeed - 0.4))
                  );
                  Direction var12 = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite();
                  Intrinsics.checkNotNullExpressionValue(var12, "getOpposite(...)");
                  this.bounceVertical(var12);
               } else if (this.getVehicleType() == VehicleType.HELICOPTER) {
                  RegistryAccess var10001 = this.level().registryAccess();
                  Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
                  Entity var10002 = this;
                  Entity var10003 = driver;
                  if (driver == null) {
                     var10003 = this;
                  }

                  this.hurt(
                     ModDamageTypes.causeVehicleStrikeDamage(var10001, var10002, var10003),
                     this.isWreck() ? 0.0F : (float)(10 * ((this.lastTickSpeed - 0.4) * (this.lastTickSpeed - 0.4)))
                  );
                  Direction var8 = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite();
                  Intrinsics.checkNotNullExpressionValue(var8, "getOpposite(...)");
                  this.bounceVertical(var8);
               } else if (Mth.abs((float)this.lastTickVerticalSpeed) > 0.4) {
                  RegistryAccess var9 = this.level().registryAccess();
                  Intrinsics.checkNotNullExpressionValue(var9, "registryAccess(...)");
                  Entity var15 = this;
                  Entity var18 = driver;
                  if (driver == null) {
                     var18 = this;
                  }

                  this.hurt(
                     ModDamageTypes.causeVehicleStrikeDamage(var9, var15, var18),
                     this.isWreck()
                        ? 0.0F
                        : (float)(24 * ((Mth.abs((float)this.lastTickVerticalSpeed) - 0.4) * (this.lastTickSpeed - 0.4) * (this.lastTickSpeed - 0.4)))
                  );
                  if (!this.level().isClientSide) {
                     this.level().playSound(null, this, (SoundEvent)ModSounds.VEHICLE_STRIKE.get(), this.getSoundSource(), 1.0F, 1.0F);
                  }

                  Direction var10 = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite();
                  Intrinsics.checkNotNullExpressionValue(var10, "getOpposite(...)");
                  this.bounceVertical(var10);
               }
            }

            if (super.horizontalCollision && !this.collisionResponse.touchedVehicleThisTick()) {
               RegistryAccess var13 = this.level().registryAccess();
               Intrinsics.checkNotNullExpressionValue(var13, "registryAccess(...)");
               Entity var17 = this;
               Entity var20 = driver;
               if (driver == null) {
                  var20 = this;
               }

               this.hurt(ModDamageTypes.causeVehicleStrikeDamage(var13, var17, var20), (float)(18 * ((this.lastTickSpeed - 0.2) * (this.lastTickSpeed - 0.2))));
               Direction var14 = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite();
               Intrinsics.checkNotNullExpressionValue(var14, "getOpposite(...)");
               this.bounceHorizontal(var14);
               if (!this.level().isClientSide) {
                  this.level().playSound(null, this, (SoundEvent)ModSounds.VEHICLE_STRIKE.get(), this.getSoundSource(), 1.0F, 1.0F);
               }

               this.collisionCoolDown = 4;
               this.crash = true;
               this.setPower(this.getPower() * 0.8F);
            }
         }
      } else {
         this.aircraftTerrainCollisionService.move(movement);
      }
   }

   public void bounceHorizontal(@NotNull Direction direction) {
      Intrinsics.checkNotNullParameter(direction, "direction");
      VehicleMotionUtils.INSTANCE.bounceHorizontal(this, direction);
   }

   public final boolean hasRecentFixedWingWorldContact() {
      return this.isFixedWingFlightVehicle() && (this.aircraftTerrainCollisionService.recentContact() || this.fixedWingGroundContactService.recentContact());
   }

   public final void bounceVertical(@NotNull Direction direction) {
      Intrinsics.checkNotNullParameter(direction, "direction");
      VehicleMotionUtils.INSTANCE.bounceVertical(this, direction);
   }

   public final void pushNew(double pX, double pY, double pZ) {
      Vec3 var10001 = this.getDeltaMovement().add(pX, pY, pZ);
      Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
      this.setDeltaMovement(var10001);
   }

   public final void supportEntities() {
      VehicleMotionUtils.INSTANCE.supportEntities(this);
   }

   @NotNull
   public final RandomSource getRandom() {
      RandomSource var10000 = super.random;
      Intrinsics.checkNotNullExpressionValue(super.random, "random");
      return var10000;
   }

   public final void crushEntities() {
      VehicleMotionUtils.INSTANCE.crushEntities(this);
   }

   @NotNull
   public final Vector3f getForwardDirection() {
      Vector3f var10000 = new Vector3f(
            Mth.sin(-this.getYRot() * (float) (java.lang.Math.PI / 180.0)), 0.0F, Mth.cos(this.getYRot() * (float) (java.lang.Math.PI / 180.0))
         )
         .normalize();
      Intrinsics.checkNotNullExpressionValue(var10000, "normalize(...)");
      return var10000;
   }

   @NotNull
   public final Vector3f getRightDirection() {
      Vector3f var10000 = new Vector3f(
            Mth.cos(-this.getYRot() * (float) (java.lang.Math.PI / 180.0)), 0.0F, Mth.sin(this.getYRot() * (float) (java.lang.Math.PI / 180.0))
         )
         .normalize();
      Intrinsics.checkNotNullExpressionValue(var10000, "normalize(...)");
      return var10000;
   }

   @Nullable
   public final SoundEvent getEngineSound() {
      return this.computed().getEngineSound();
   }

   public final double getAcceleration() {
      return this.absoluteSpeed - this.absoluteSpeedO;
   }

   public int getTrackAnimationLength() {
      return 100;
   }

   public final boolean hasDecoy() {
      return this.computed().getHasDecoy();
   }

   public boolean engineRunning() {
      return this.isFixedWingFlightVehicle() ? !this.isWreck() && this.fixedWingEngineSoundPower() > 0.001F : Math.abs(this.getPower()) > 0.0F;
   }

   private final float fixedWingEngineSoundPower() {
      VehicleFlightStrategy var3 = this.resolveVehicleFlightStrategy();
      FixedWingFlightStrategy var10000 = var3 instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)var3 : null;
      if ((var3 instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)var3 : null) == null) {
         return 0.0F;
      } else {
         FixedWingFlightStrategy flight = var10000;
         double referenceThrust = flight.getProfile().getMassKg() * flight.getHandling().getDryAccelerationMps2();
         double thrust = this.getVehicleFlightInstrumentSnapshot(1.0F).getThrust();
         return !Double.isInfinite(thrust)
               && !Double.isNaN(thrust)
               && !Double.isInfinite(referenceThrust)
               && !Double.isNaN(referenceThrust)
               && !(referenceThrust <= 0.0)
            ? (float)RangesKt.coerceIn(thrust / referenceThrust, 0.0, 1.5)
            : 0.0F;
      }
   }

   @NotNull
   public List<ItemStack> getRetrieveItems() {
      return CollectionsKt.listOf(ContainerBlockItem.Companion.createInstance(this));
   }

   public final int getHudColor() {
      return this.computed().getHudColor().get();
   }

   public final float getPower() {
      return EntityUtilKt.getValue(POWER, this, $$delegatedProperties[11]).floatValue();
   }

   public final void setPower(float var1) {
      EntityUtilKt.setValue(POWER, this, $$delegatedProperties[11], var1);
   }

   private static Object getPower$delegate(VehicleEntity var0) {
      return POWER;
   }

   public final float getDeltaRot() {
      return EntityUtilKt.getValue(DELTA_ROT, this, $$delegatedProperties[12]).floatValue();
   }

   public final void setDeltaRot(float var1) {
      EntityUtilKt.setValue(DELTA_ROT, this, $$delegatedProperties[12], var1);
   }

   private static Object getDeltaRot$delegate(VehicleEntity var0) {
      return DELTA_ROT;
   }

   public final boolean getDecoyReady() {
      return EntityUtilKt.<Boolean>getValue(DECOY_READY, this, $$delegatedProperties[13]);
   }

   public final void setDecoyReady(boolean var1) {
      EntityUtilKt.setValue(DECOY_READY, this, $$delegatedProperties[13], var1);
   }

   private static Object getDecoyReady$delegate(VehicleEntity var0) {
      return DECOY_READY;
   }

   public final float getSynchedPropellerRot() {
      return EntityUtilKt.getValue(SYNCHED_PROPELLER_ROT, this, $$delegatedProperties[14]).floatValue();
   }

   public final void setSynchedPropellerRot(float var1) {
      EntityUtilKt.setValue(SYNCHED_PROPELLER_ROT, this, $$delegatedProperties[14], var1);
   }

   private static Object getSynchedPropellerRot$delegate(VehicleEntity var0) {
      return SYNCHED_PROPELLER_ROT;
   }

   public final float getPlaneBreak() {
      return EntityUtilKt.getValue(PLANE_BREAK, this, $$delegatedProperties[15]).floatValue();
   }

   public final void setPlaneBreak(float var1) {
      EntityUtilKt.setValue(PLANE_BREAK, this, $$delegatedProperties[15], var1);
   }

   private static Object getPlaneBreak$delegate(VehicleEntity var0) {
      return PLANE_BREAK;
   }

   public final float getSynchedGearRot() {
      return EntityUtilKt.getValue(SYNCHED_GEAR_ROT, this, $$delegatedProperties[16]).floatValue();
   }

   public final void setSynchedGearRot(float var1) {
      EntityUtilKt.setValue(SYNCHED_GEAR_ROT, this, $$delegatedProperties[16], var1);
   }

   private static Object getSynchedGearRot$delegate(VehicleEntity var0) {
      return SYNCHED_GEAR_ROT;
   }

   public final boolean getGearUp() {
      return EntityUtilKt.<Boolean>getValue(GEAR_UP, this, $$delegatedProperties[17]);
   }

   public final void setGearUp(boolean var1) {
      EntityUtilKt.setValue(GEAR_UP, this, $$delegatedProperties[17], var1);
   }

   private static Object getGearUp$delegate(VehicleEntity var0) {
      return GEAR_UP;
   }

   public final float getSynchedWingSweep() {
      return EntityUtilKt.getValue(SYNCHED_WING_SWEEP, this, $$delegatedProperties[18]).floatValue();
   }

   public final void setSynchedWingSweep(float var1) {
      EntityUtilKt.setValue(SYNCHED_WING_SWEEP, this, $$delegatedProperties[18], var1);
   }

   private static Object getSynchedWingSweep$delegate(VehicleEntity var0) {
      return SYNCHED_WING_SWEEP;
   }

   public final boolean getWingSweepSwept() {
      return EntityUtilKt.<Boolean>getValue(WING_SWEEP_SWEPT, this, $$delegatedProperties[19]);
   }

   public final void setWingSweepSwept(boolean var1) {
      EntityUtilKt.setValue(WING_SWEEP_SWEPT, this, $$delegatedProperties[19], var1);
   }

   private static Object getWingSweepSwept$delegate(VehicleEntity var0) {
      return WING_SWEEP_SWEPT;
   }

   public final boolean getSubEngineDamaged() {
      return EntityUtilKt.<Boolean>getValue(SUB_ENGINE_DAMAGED, this, $$delegatedProperties[20]);
   }

   public final void setSubEngineDamaged(boolean var1) {
      EntityUtilKt.setValue(SUB_ENGINE_DAMAGED, this, $$delegatedProperties[20], var1);
   }

   private static Object getSubEngineDamaged$delegate(VehicleEntity var0) {
      return SUB_ENGINE_DAMAGED;
   }

   public final float getSubEngineHealth() {
      return EntityUtilKt.getValue(SUB_ENGINE_HEALTH, this, $$delegatedProperties[21]).floatValue();
   }

   public final void setSubEngineHealth(float var1) {
      EntityUtilKt.setValue(SUB_ENGINE_HEALTH, this, $$delegatedProperties[21], var1);
   }

   private static Object getSubEngineHealth$delegate(VehicleEntity var0) {
      return SUB_ENGINE_HEALTH;
   }

   public final boolean getMainEngineDamaged() {
      return EntityUtilKt.<Boolean>getValue(MAIN_ENGINE_DAMAGED, this, $$delegatedProperties[22]);
   }

   public final void setMainEngineDamaged(boolean var1) {
      EntityUtilKt.setValue(MAIN_ENGINE_DAMAGED, this, $$delegatedProperties[22], var1);
   }

   private static Object getMainEngineDamaged$delegate(VehicleEntity var0) {
      return MAIN_ENGINE_DAMAGED;
   }

   public final float getMainEngineHealth() {
      return EntityUtilKt.getValue(MAIN_ENGINE_HEALTH, this, $$delegatedProperties[23]).floatValue();
   }

   public final void setMainEngineHealth(float var1) {
      EntityUtilKt.setValue(MAIN_ENGINE_HEALTH, this, $$delegatedProperties[23], var1);
   }

   private static Object getMainEngineHealth$delegate(VehicleEntity var0) {
      return MAIN_ENGINE_HEALTH;
   }

   public final boolean getLeftWheelDamaged() {
      return EntityUtilKt.<Boolean>getValue(L_WHEEL_DAMAGED, this, $$delegatedProperties[24]);
   }

   public final void setLeftWheelDamaged(boolean var1) {
      EntityUtilKt.setValue(L_WHEEL_DAMAGED, this, $$delegatedProperties[24], var1);
   }

   private static Object getLeftWheelDamaged$delegate(VehicleEntity var0) {
      return L_WHEEL_DAMAGED;
   }

   public final float getLeftWheelHealth() {
      return EntityUtilKt.getValue(L_WHEEL_HEALTH, this, $$delegatedProperties[25]).floatValue();
   }

   public final void setLeftWheelHealth(float var1) {
      EntityUtilKt.setValue(L_WHEEL_HEALTH, this, $$delegatedProperties[25], var1);
   }

   private static Object getLeftWheelHealth$delegate(VehicleEntity var0) {
      return L_WHEEL_HEALTH;
   }

   public final boolean getRightWheelDamaged() {
      return EntityUtilKt.<Boolean>getValue(R_WHEEL_DAMAGED, this, $$delegatedProperties[26]);
   }

   public final void setRightWheelDamaged(boolean var1) {
      EntityUtilKt.setValue(R_WHEEL_DAMAGED, this, $$delegatedProperties[26], var1);
   }

   private static Object getRightWheelDamaged$delegate(VehicleEntity var0) {
      return R_WHEEL_DAMAGED;
   }

   public final float getRightWheelHealth() {
      return EntityUtilKt.getValue(R_WHEEL_HEALTH, this, $$delegatedProperties[27]).floatValue();
   }

   public final void setRightWheelHealth(float var1) {
      EntityUtilKt.setValue(R_WHEEL_HEALTH, this, $$delegatedProperties[27], var1);
   }

   private static Object getRightWheelHealth$delegate(VehicleEntity var0) {
      return R_WHEEL_HEALTH;
   }

   public final boolean getTurretDamaged() {
      return EntityUtilKt.<Boolean>getValue(TURRET_DAMAGED, this, $$delegatedProperties[28]);
   }

   public final void setTurretDamaged(boolean var1) {
      EntityUtilKt.setValue(TURRET_DAMAGED, this, $$delegatedProperties[28], var1);
   }

   private static Object getTurretDamaged$delegate(VehicleEntity var0) {
      return TURRET_DAMAGED;
   }

   public final float getTurretHealth() {
      return EntityUtilKt.getValue(TURRET_HEALTH, this, $$delegatedProperties[29]).floatValue();
   }

   public final void setTurretHealth(float var1) {
      EntityUtilKt.setValue(TURRET_HEALTH, this, $$delegatedProperties[29], var1);
   }

   private static Object getTurretHealth$delegate(VehicleEntity var0) {
      return TURRET_HEALTH;
   }

   @NotNull
   public final List<Integer> getSelectedWeapon() {
      return EntityUtilKt.getValue(SELECTED_WEAPON, this, $$delegatedProperties[30]);
   }

   public final void setSelectedWeapon(@NotNull List<Integer> var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      EntityUtilKt.setValue(SELECTED_WEAPON, this, $$delegatedProperties[30], var1);
   }

   private static Object getSelectedWeapon$delegate(VehicleEntity var0) {
      return SELECTED_WEAPON;
   }

   @NotNull
   public final List<Integer> getSecondaryWeapon() {
      return EntityUtilKt.getValue(SECONDARY_WEAPON, this, $$delegatedProperties[31]);
   }

   public final void setSecondaryWeapon(@NotNull List<Integer> var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      EntityUtilKt.setValue(SECONDARY_WEAPON, this, $$delegatedProperties[31], var1);
   }

   private static Object getSecondaryWeapon$delegate(VehicleEntity var0) {
      return SECONDARY_WEAPON;
   }

   public final float getChargeProgress() {
      return EntityUtilKt.getValue(CHARGE_PROGRESS, this, $$delegatedProperties[32]).floatValue();
   }

   public final void setChargeProgress(float var1) {
      EntityUtilKt.setValue(CHARGE_PROGRESS, this, $$delegatedProperties[32], var1);
   }

   private static Object getChargeProgress$delegate(VehicleEntity var0) {
      return CHARGE_PROGRESS;
   }

   public final float getLaserScale() {
      return EntityUtilKt.getValue(LASER_SCALE, this, $$delegatedProperties[33]).floatValue();
   }

   public final void setLaserScale(float var1) {
      EntityUtilKt.setValue(LASER_SCALE, this, $$delegatedProperties[33], var1);
   }

   private static Object getLaserScale$delegate(VehicleEntity var0) {
      return LASER_SCALE;
   }

   public final float getLaserScaleO() {
      return EntityUtilKt.getValue(LASER_SCALE_O, this, $$delegatedProperties[34]).floatValue();
   }

   public final void setLaserScaleO(float var1) {
      EntityUtilKt.setValue(LASER_SCALE_O, this, $$delegatedProperties[34], var1);
   }

   private static Object getLaserScaleO$delegate(VehicleEntity var0) {
      return LASER_SCALE_O;
   }

   public final float getLaserLength() {
      return EntityUtilKt.getValue(LASER_LENGTH, this, $$delegatedProperties[35]).floatValue();
   }

   public final void setLaserLength(float var1) {
      EntityUtilKt.setValue(LASER_LENGTH, this, $$delegatedProperties[35], var1);
   }

   private static Object getLaserLength$delegate(VehicleEntity var0) {
      return LASER_LENGTH;
   }

   public final float getServerYaw() {
      return EntityUtilKt.getValue(SERVER_YAW, this, $$delegatedProperties[36]).floatValue();
   }

   public final void setServerYaw(float var1) {
      EntityUtilKt.setValue(SERVER_YAW, this, $$delegatedProperties[36], var1);
   }

   private static Object getServerYaw$delegate(VehicleEntity var0) {
      return SERVER_YAW;
   }

   public final float getServerPitch() {
      return EntityUtilKt.getValue(SERVER_PITCH, this, $$delegatedProperties[37]).floatValue();
   }

   public final void setServerPitch(float var1) {
      EntityUtilKt.setValue(SERVER_PITCH, this, $$delegatedProperties[37], var1);
   }

   private static Object getServerPitch$delegate(VehicleEntity var0) {
      return SERVER_PITCH;
   }

   public final int getCannonRecoilTime() {
      return EntityUtilKt.getValue(CANNON_RECOIL_TIME, this, $$delegatedProperties[38]).intValue();
   }

   public final void setCannonRecoilTime(int var1) {
      EntityUtilKt.setValue(CANNON_RECOIL_TIME, this, $$delegatedProperties[38], var1);
   }

   private static Object getCannonRecoilTime$delegate(VehicleEntity var0) {
      return CANNON_RECOIL_TIME;
   }

   public final float getCannonRecoilForce() {
      return EntityUtilKt.getValue(CANNON_RECOIL_FORCE, this, $$delegatedProperties[39]).floatValue();
   }

   public final void setCannonRecoilForce(float var1) {
      EntityUtilKt.setValue(CANNON_RECOIL_FORCE, this, $$delegatedProperties[39], var1);
   }

   private static Object getCannonRecoilForce$delegate(VehicleEntity var0) {
      return CANNON_RECOIL_FORCE;
   }

   @NotNull
   public final String getOverride() {
      return EntityUtilKt.getValue(OVERRIDE, this, $$delegatedProperties[40]);
   }

   public final void setOverride(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      EntityUtilKt.setValue(OVERRIDE, this, $$delegatedProperties[40], var1);
   }

   private static Object getOverride$delegate(VehicleEntity var0) {
      return OVERRIDE;
   }

   @NotNull
   public final String getLastAttackerUUID() {
      return EntityUtilKt.getValue(LAST_ATTACKER_UUID, this, $$delegatedProperties[41]);
   }

   public final void setLastAttackerUUID(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      EntityUtilKt.setValue(LAST_ATTACKER_UUID, this, $$delegatedProperties[41], var1);
   }

   private static Object getLastAttackerUUID$delegate(VehicleEntity var0) {
      return LAST_ATTACKER_UUID;
   }

   @NotNull
   public final String getLastDriverUUID() {
      return EntityUtilKt.getValue(LAST_DRIVER_UUID, this, $$delegatedProperties[42]);
   }

   public final void setLastDriverUUID(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      EntityUtilKt.setValue(LAST_DRIVER_UUID, this, $$delegatedProperties[42], var1);
   }

   private static Object getLastDriverUUID$delegate(VehicleEntity var0) {
      return LAST_DRIVER_UUID;
   }

   @NotNull
   public final List<List<Short>> getDogTagIcon() {
      return EntityUtilKt.getValue(DOG_TAG_ICON, this, $$delegatedProperties[43]);
   }

   public final void setDogTagIcon(@NotNull List<? extends List<Short>> var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      EntityUtilKt.setValue(DOG_TAG_ICON, this, $$delegatedProperties[43], var1);
   }

   private static Object getDogTagIcon$delegate(VehicleEntity var0) {
      return DOG_TAG_ICON;
   }

   @NotNull
   public final String getAiTurretTargetUUID() {
      return EntityUtilKt.getValue(AI_TURRET_TARGET_UUID, this, $$delegatedProperties[44]);
   }

   public final void setAiTurretTargetUUID(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      EntityUtilKt.setValue(AI_TURRET_TARGET_UUID, this, $$delegatedProperties[44], var1);
   }

   private static Object getAiTurretTargetUUID$delegate(VehicleEntity var0) {
      return AI_TURRET_TARGET_UUID;
   }

   @NotNull
   public final String getAiPassengerWeaponTargetUUID() {
      return EntityUtilKt.getValue(AI_PASSENGER_WEAPON_TARGET_UUID, this, $$delegatedProperties[45]);
   }

   public final void setAiPassengerWeaponTargetUUID(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(var1, "value");
      EntityUtilKt.setValue(AI_PASSENGER_WEAPON_TARGET_UUID, this, $$delegatedProperties[45], var1);
   }

   private static Object getAiPassengerWeaponTargetUUID$delegate(VehicleEntity var0) {
      return AI_PASSENGER_WEAPON_TARGET_UUID;
   }

   public final float getYawWhileShoot() {
      return EntityUtilKt.getValue(YAW_WHILE_SHOOT, this, $$delegatedProperties[46]).floatValue();
   }

   public final void setYawWhileShoot(float var1) {
      EntityUtilKt.setValue(YAW_WHILE_SHOOT, this, $$delegatedProperties[46], var1);
   }

   private static Object getYawWhileShoot$delegate(VehicleEntity var0) {
      return YAW_WHILE_SHOOT;
   }

   public final float getHornVolume() {
      return EntityUtilKt.getValue(HORN_VOLUME, this, $$delegatedProperties[47]).floatValue();
   }

   public final void setHornVolume(float var1) {
      EntityUtilKt.setValue(HORN_VOLUME, this, $$delegatedProperties[47], var1);
   }

   private static Object getHornVolume$delegate(VehicleEntity var0) {
      return HORN_VOLUME;
   }

   public final boolean isWreck() {
      return EntityUtilKt.<Boolean>getValue(IS_WRECK, this, $$delegatedProperties[48]);
   }

   public final void setWreck(boolean var1) {
      EntityUtilKt.setValue(IS_WRECK, this, $$delegatedProperties[48], var1);
   }

   private static Object isWreck$delegate(VehicleEntity var0) {
      return IS_WRECK;
   }

   public final long getAircraftWreckStart() {
      return EntityUtilKt.getValue(AIRCRAFT_WRECK_START, this, $$delegatedProperties[49]).longValue();
   }

   public final void setAircraftWreckStart(long var1) {
      EntityUtilKt.setValue(AIRCRAFT_WRECK_START, this, $$delegatedProperties[49], var1);
   }

   private static Object getAircraftWreckStart$delegate(VehicleEntity var0) {
      return AIRCRAFT_WRECK_START;
   }

   public final float getAircraftWreckMotionX() {
      return EntityUtilKt.getValue(AIRCRAFT_WRECK_MOTION_X, this, $$delegatedProperties[50]).floatValue();
   }

   public final void setAircraftWreckMotionX(float var1) {
      EntityUtilKt.setValue(AIRCRAFT_WRECK_MOTION_X, this, $$delegatedProperties[50], var1);
   }

   private static Object getAircraftWreckMotionX$delegate(VehicleEntity var0) {
      return AIRCRAFT_WRECK_MOTION_X;
   }

   public final float getAircraftWreckMotionY() {
      return EntityUtilKt.getValue(AIRCRAFT_WRECK_MOTION_Y, this, $$delegatedProperties[51]).floatValue();
   }

   public final void setAircraftWreckMotionY(float var1) {
      EntityUtilKt.setValue(AIRCRAFT_WRECK_MOTION_Y, this, $$delegatedProperties[51], var1);
   }

   private static Object getAircraftWreckMotionY$delegate(VehicleEntity var0) {
      return AIRCRAFT_WRECK_MOTION_Y;
   }

   public final float getAircraftWreckMotionZ() {
      return EntityUtilKt.getValue(AIRCRAFT_WRECK_MOTION_Z, this, $$delegatedProperties[52]).floatValue();
   }

   public final void setAircraftWreckMotionZ(float var1) {
      EntityUtilKt.setValue(AIRCRAFT_WRECK_MOTION_Z, this, $$delegatedProperties[52], var1);
   }

   private static Object getAircraftWreckMotionZ$delegate(VehicleEntity var0) {
      return AIRCRAFT_WRECK_MOTION_Z;
   }

   public final int getAircraftWreckWings() {
      return EntityUtilKt.getValue(AIRCRAFT_WRECK_WINGS, this, $$delegatedProperties[53]).intValue();
   }

   public final void setAircraftWreckWings(int var1) {
      EntityUtilKt.setValue(AIRCRAFT_WRECK_WINGS, this, $$delegatedProperties[53], var1);
   }

   private static Object getAircraftWreckWings$delegate(VehicleEntity var0) {
      return AIRCRAFT_WRECK_WINGS;
   }

   public final long getAircraftWreckImpactTime() {
      return EntityUtilKt.getValue(AIRCRAFT_WRECK_IMPACT_TIME, this, $$delegatedProperties[54]).longValue();
   }

   public final void setAircraftWreckImpactTime(long var1) {
      EntityUtilKt.setValue(AIRCRAFT_WRECK_IMPACT_TIME, this, $$delegatedProperties[54], var1);
   }

   private static Object getAircraftWreckImpactTime$delegate(VehicleEntity var0) {
      return AIRCRAFT_WRECK_IMPACT_TIME;
   }

   public final int getAircraftWreckBounces$superbwarfare() {
      return this.aircraftWreckBounces;
   }

   public final void setAircraftWreckBounces$superbwarfare(int var1) {
      this.aircraftWreckBounces = var1;
   }

   public final long getAircraftLastWreckBounce$superbwarfare() {
      return this.aircraftLastWreckBounce;
   }

   public final void setAircraftLastWreckBounce$superbwarfare(long var1) {
      this.aircraftLastWreckBounce = var1;
   }

   public final boolean getSympatheticDetonated() {
      return EntityUtilKt.<Boolean>getValue(SYMPATHETIC_DETONATED, this, $$delegatedProperties[55]);
   }

   public final void setSympatheticDetonated(boolean var1) {
      EntityUtilKt.setValue(SYMPATHETIC_DETONATED, this, $$delegatedProperties[55], var1);
   }

   private static Object getSympatheticDetonated$delegate(VehicleEntity var0) {
      return SYMPATHETIC_DETONATED;
   }

   public final boolean getTurretBurned() {
      return EntityUtilKt.<Boolean>getValue(TURRET_BURNED, this, $$delegatedProperties[56]);
   }

   public final void setTurretBurned(boolean var1) {
      EntityUtilKt.setValue(TURRET_BURNED, this, $$delegatedProperties[56], var1);
   }

   private static Object getTurretBurned$delegate(VehicleEntity var0) {
      return TURRET_BURNED;
   }

   public final int getTurretBurnTimer() {
      return EntityUtilKt.getValue(TURRET_BURN_TIMER, this, $$delegatedProperties[57]).intValue();
   }

   public final void setTurretBurnTimer(int var1) {
      EntityUtilKt.setValue(TURRET_BURN_TIMER, this, $$delegatedProperties[57], var1);
   }

   private static Object getTurretBurnTimer$delegate(VehicleEntity var0) {
      return TURRET_BURN_TIMER;
   }

   public final boolean getHoverMode() {
      return EntityUtilKt.<Boolean>getValue(HOVER_MODE, this, $$delegatedProperties[58]);
   }

   public final void setHoverMode(boolean var1) {
      EntityUtilKt.setValue(HOVER_MODE, this, $$delegatedProperties[58], var1);
   }

   private static Object getHoverMode$delegate(VehicleEntity var0) {
      return HOVER_MODE;
   }

   @NotNull
   public final SoundEvent getHornSound() {
      return this.computed().getHornSound();
   }

   public final void horn() {
      this.setHornVolume(this.getHornVolume() + 0.7F);
   }

   public final boolean hornWorking() {
      return Math.abs(this.getHornVolume()) > 0.05;
   }

   public final boolean stuka() {
      return this.getXRot() > 5.0F && this.getXRot() < 175.0F && this.getDeltaMovement().y < -0.4 && !this.onGround();
   }

   public final boolean heliCrash() {
      return this.getVehicleType() == VehicleType.HELICOPTER && this.getHealth() < this.getMaxHealth() * 0.1F && !this.onGround();
   }

   public final boolean vehicleSkip() {
      return this.engineInfo instanceof EngineInfo.Wheel
         && !(this.engineInfo instanceof EngineInfo.WheelChair)
         && (this.engineInfo instanceof EngineInfo.Track ? this.drift() : this.upInputDown())
         && this.onGround()
         && this.getDeltaMovement().horizontalDistanceSqr() > (this.engineInfo instanceof EngineInfo.Track ? 4.0E-4 : 0.01);
   }

   public final boolean drift() {
      return this.upInputDown() && (this.rightInputDown() || this.leftInputDown());
   }

   @Nullable
   public final VehicleType getVehicleType() {
      return this.computed().getType();
   }

   public final void support(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      VehicleMotionUtils.INSTANCE.support(this, entity);
   }

   public final boolean isAmphibious() {
      return VehicleMiscUtils.isAmphibious(this);
   }

   @OnlyIn(Dist.CLIENT)
   @NotNull
   public Component firstPersonAmmoComponent(@NotNull GunData data, @Nullable Player player) {
      Intrinsics.checkNotNullParameter(data, "data");
      String name = data.get(GunProp.NAME);
      CharSequence ammoCount = name;
      if (ammoCount == null || StringsKt.isBlank(ammoCount)) {
         MutableComponent var7 = Component.empty();
         Intrinsics.checkNotNullExpressionValue(var7, "empty(...)");
         return (Component)var7;
      } else {
         int ammoCountx = HighRateAmmoHud.INSTANCE.selected(this, player);
         Object[] var5 = new Object[]{ammoCountx == Integer.MAX_VALUE ? "∞" : ammoCountx};
         MutableComponent var10000 = Component.translatable(name, var5);
         Intrinsics.checkNotNullExpressionValue(var10000, "translatable(...)");
         return (Component)var10000;
      }
   }

   @OnlyIn(Dist.CLIENT)
   @NotNull
   public final Component thirdPersonAmmoComponent(@NotNull GunData data, @Nullable Player player) {
      Intrinsics.checkNotNullParameter(data, "data");
      return this.firstPersonAmmoComponent(data, player);
   }

   @NotNull
   @Override
   public List<OBB> getOBBs() {
      return this.combatStateOwner
         .getCollisionBoxes()
         .select(this.obb, this.hasFixedWingLandingGear(), this.getSynchedGearRot(), this.omitsRunningGearHitboxes());
   }

   public boolean omitsRunningGearHitboxes() {
      return this.computed().getEngineType() == EngineType.TRACK;
   }

   @NotNull
   public final EntityDataAccessor<Integer> getEnergyDataAccessor() {
      return ENERGY;
   }

   public final void generateWreckageLoot() {
      WreckageLootDataManager var10000 = WreckageLootDataManager.INSTANCE;
      EntityType var10001 = this.getType();
      Intrinsics.checkNotNullExpressionValue(var10001, "getType(...)");
      WreckageLootData var34 = var10000.getLootData(var10001);
      if (var34 != null) {
         WreckageLootData data = var34;
         List pools = data.getPools();
         if (!pools.isEmpty()) {
            boolean cosmeticTurret = VehicleDestructionContexts.cosmeticTurret(ForgeRegistries.ENTITY_TYPES.getKey(this.getType()));
            boolean turretEjected = this.hasTurret() && this.getSympatheticDetonated() && cosmeticTurret;
            Iterable $this$forEach$iv = pools;
            int $i$f$forEach = 0;

            label112:
            for (Object element$iv : $this$forEach$iv) {
               WreckageLootData.Pool pool = (WreckageLootData.Pool)element$iv;
               int $i$a$_forEach_VehicleEntity$generateWreckageLoot$1 = 0;
               WreckageLootData.Pool.Type type = pool.getType();
               if (type != WreckageLootData.Pool.Type.TURRET_ONLY || turretEjected) {
                  List entries = pool.getEntries();
                  if (!entries.isEmpty()) {
                     String source = pool.getSource();
                     if (!Intrinsics.areEqual(source, "@Default")) {
                        DamageSource var35 = this.getLastDamageSource();
                        if (var35 == null) {
                           continue;
                        }

                        DamageSource lastSource = var35;
                        ResourceLocation var36 = ResourceLocation.tryParse(source);
                        if (var36 == null) {
                           continue;
                        }

                        ResourceLocation parsedLoc = var36;
                        ResourceKey damageType = ResourceKey.create(Registries.DAMAGE_TYPE, parsedLoc);
                        if (!lastSource.is(damageType)) {
                           continue;
                        }
                     } else {
                        DamageSource var37 = this.getLastDamageSource();
                        if (var37 != null ? var37.is(ModDamageTypes.REPAIR_TOOL) : false) {
                           continue;
                        }
                     }

                     int var32 = pool.getRolls();

                     for (int var33 = 0; var33 < var32; var33++) {
                        int $i$a$_repeat_VehicleEntity$generateWreckageLoot$1$1 = 0;
                        Iterable $this$forEach$ivx = entries;
                        int $i$f$forEachx = 0;

                        for (Object element$ivx : $this$forEach$ivx) {
                           WreckageLootData.Entry entry = (WreckageLootData.Entry)element$ivx;
                           int $i$a$_forEach_VehicleEntity$generateWreckageLoot$1$1$1 = 0;
                           double random = Random.Default.nextDouble();
                           double var38;
                           if (type == WreckageLootData.Pool.Type.VEHICLE_ONLY) {
                              if (!this.hasTurret() || !this.getSympatheticDetonated()) {
                                 continue label112;
                              }

                              var38 = entry.getChance();
                           } else if (type == WreckageLootData.Pool.Type.COMPLETE) {
                              if (this.hasTurret()) {
                                 if (this.getSympatheticDetonated()) {
                                    continue label112;
                                 }

                                 var38 = entry.getChance();
                              } else {
                                 var38 = entry.getChance();
                              }
                           } else {
                              double var39 = entry.getChance();
                              double var41;
                              if (this.hasTurret() && this.getSympatheticDetonated() && !cosmeticTurret) {
                                 Object var10002 = VehicleConfig.TURRET_WRECKAGE_LOOT_RATE.get();
                                 Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
                                 var41 = 1.0 - ((Number)var10002).doubleValue();
                              } else {
                                 var41 = 1.0;
                              }

                              var38 = var39 * var41;
                           }

                           double chance = var38;
                           if (!(random > chance)) {
                              String name = entry.getName();
                              Item var40 = (Item)ForgeRegistries.ITEMS.getValue(new ResourceLocation(name));
                              if (var40 != null) {
                                 Item item = var40;
                                 int count = entry.getCount();
                                 ItemEntity entity = new ItemEntity(
                                    this.level(), this.getX(), this.getY() + 1, this.getZ(), new ItemStack((ItemLike)item, count)
                                 );
                                 entity.setPickUpDelay(10);
                                 this.level().addFreshEntity((Entity)entity);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public DefaultVehicleData computeProperties(VehicleData data, DefaultVehicleData rawData) {
      return com.atsuishio.superbwarfare.data.vehicle.VehiclePropertyModifier.DefaultImpls.computeProperties(this, data, rawData);
   }

   @Override
   public boolean enableAABB() {
      return OBBEntity.DefaultImpls.enableAABB(this);
   }

   @Override
   public boolean isInObb(@NotNull BlockPos pos, @NotNull Vec3 vec3) {
      return OBBEntity.DefaultImpls.isInObb(this, pos, vec3);
   }

   @JvmOverloads
   public final boolean acceptFixedWingPilotIntent(
      @NotNull Player controller,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      int manualMask,
      boolean centerAim,
      @Nullable Float screenRollInput,
      boolean firstPerson
   ) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      return acceptFixedWingPilotIntent$default(
         this, controller, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, screenRollInput, firstPerson, false, 1024, null
      );
   }

   @JvmOverloads
   public final boolean acceptFixedWingPilotIntent(
      @NotNull Player controller,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      int manualMask,
      boolean centerAim,
      @Nullable Float screenRollInput
   ) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      return acceptFixedWingPilotIntent$default(
         this, controller, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, screenRollInput, false, false, 1536, null
      );
   }

   @JvmOverloads
   public final boolean acceptFixedWingPilotIntent(
      @NotNull Player controller, long controlEpoch, long sequence, double worldX, double worldY, double worldZ, int manualMask, boolean centerAim
   ) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      return acceptFixedWingPilotIntent$default(
         this, controller, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, null, false, false, 1792, null
      );
   }

   @JvmOverloads
   @Nullable
   public final EntityHitResult clipPhysicalCollision(@NotNull Vec3 start, @NotNull Vec3 end) {
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      return clipPhysicalCollision$default(this, start, end, 0.0F, 4, null);
   }

   private static final boolean vehicleWeaponRuntime$lambda$0(VehicleEntity this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      return this$0.weaponScheduler.shouldEmitNativeSound();
   }

   private static final Integer vehicleWeaponRuntime$lambda$1(VehicleEntity this$0, String it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(it, "it");
      return this$0.weaponScheduler.executingEventRpm(it);
   }

   private static final Unit vehicleEngineRuntime$lambda$3(VehicleEntity this$0, Exception error) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(error, "error");
      Mod.LOGGER.error("Failed to parse engine info for vehicle {}", this$0, error);
      return Unit.INSTANCE;
   }

   private static final AbstractContainerMenu openMenu$lambda$6(VehicleEntity this$0, int containerId, Inventory inv, Player player) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNull(inv);
      Intrinsics.checkNotNull(player);
      return this$0.createMenu(containerId, inv, player);
   }

   private static final void openMenu$lambda$7(VehicleEntity this$0, FriendlyByteBuf buf) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      buf.writeInt(this$0.getId());
   }

   private static final Unit initSeatData$lambda$9(VehicleEntity this$0, Entity passenger) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(passenger, "passenger");
      if (passenger.getVehicle() == this$0) {
         passenger.stopRiding();
      } else {
         this$0.seatingStateOwner.remove(passenger);
      }

      return Unit.INSTANCE;
   }

   private static final boolean addPassenger$lambda$11(Entity obj) {
      return Objects.nonNull(obj);
   }

   private static final boolean addPassenger$lambda$12(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final void applyInitialPassengerReloadProgress$lambda$13(GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      int magazine = data.get(GunProp.MAGAZINE).intValue();
      if (!data.useBackpackAmmo() && !data.meleeOnly() && data.ammo.get() < magazine) {
         data.resetStatus();
         data.ammo.set(magazine);
      }
   }

   private static final void applyInitialPassengerReloadProgress$lambda$14(int $progressPercent, VehicleEntity this$0, GunData data) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(data, "data");
      boolean hadStartRequest = data.reload.reloadStarter.shouldStart() || data.reload.singleReloadStarter.shouldStart();
      data.reload.setPendingProgressPercent(RangesKt.coerceIn($progressPercent, 0, 99));
      GunEventHandler.INSTANCE.tryStartReload(this$0.getAmmoSupplier(), data);
      boolean hasStartRequest = data.reload.reloadStarter.shouldStart() || data.reload.singleReloadStarter.shouldStart();
      if (!data.reloading() && !hasStartRequest && !hadStartRequest) {
         data.reload.clearPendingProgress();
      }
   }

   private static final boolean removePassenger$lambda$16(int $index, Entity $pPassenger, Entry it) {
      Intrinsics.checkNotNullParameter($pPassenger, "$pPassenger");
      Intrinsics.checkNotNullParameter(it, "it");
      return ((HelicopterAtgmCameraRayKey)it.getKey()).getSeatIndex() == $index
         && Intrinsics.areEqual(((HelicopterAtgmCameraRayKey)it.getKey()).getControllerUuid(), $pPassenger.getUUID());
   }

   private static final boolean removePassenger$lambda$17(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean removePassenger$lambda$18(Entity obj) {
      return Objects.nonNull(obj);
   }

   private static final boolean removePassenger$lambda$19(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean changeSeat$lambda$20(Entity $entity, int $previousIndex, Entry it) {
      Intrinsics.checkNotNullParameter($entity, "$entity");
      Intrinsics.checkNotNullParameter(it, "it");
      return Intrinsics.areEqual(((HelicopterAtgmCameraRayKey)it.getKey()).getControllerUuid(), $entity.getUUID())
         && ((HelicopterAtgmCameraRayKey)it.getKey()).getSeatIndex() == $previousIndex;
   }

   private static final boolean changeSeat$lambda$21(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean changeSeat$lambda$22(ServerPlayer it) {
      return true;
   }

   private static final boolean changeSeat$lambda$23(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean vehicleShootResult$lambda$32() {
      return true;
   }

   private static final boolean vehicleShootResult$lambda$33() {
      return true;
   }

   private static final boolean vehicleShootResult$lambda$34(VehicleEntity this$0, LivingEntity $living) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      return this$0.permitsVehicleShotAttempt($living);
   }

   private static final boolean hasWeapon$lambda$35(SeatInfo seat) {
      Intrinsics.checkNotNull(seat);
      return !seat.weapons().isEmpty();
   }

   private static final boolean hasWeapon$lambda$36(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final Stream hasWeapon$lambda$37(SeatInfo seat) {
      Intrinsics.checkNotNull(seat);
      return seat.weapons().stream();
   }

   private static final Stream hasWeapon$lambda$38(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Stream<? extends Object>)$tmp0.invoke(p0);
   }

   private static final boolean hasWeapon$lambda$39(String name) {
      CharSequence var1 = name;
      return var1 != null && var1.length() != 0;
   }

   private static final boolean hasWeapon$lambda$40(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean hasWeapon$lambda$41(VehicleEntity this$0, String name) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNull(name);
      return this$0.getGunData(name) != null;
   }

   private static final boolean hasWeapon$lambda$42(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final void withdrawWeaponOnSelectionChange$lambda$44(VehicleEntity this$0, GunData gunData) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(gunData, "gunData");
      if (gunData.get(GunProp.WITHDRAW_AMMO_WHEN_CHANGE_SLOT)) {
         gunData.withdrawAmmo(this$0.getAmmoSupplier());
      }
   }

   private static final void sendHitFeedback$collect(LinkedHashSet<ServerPlayer> players, Entity entity, int depth) {
      if (entity != null && depth <= 4) {
         if (entity instanceof ServerPlayer) {
            players.add(entity);
         } else if (entity instanceof VehicleEntity) {
            ImmutableList var10000 = ((VehicleEntity)entity).passengers;
            Intrinsics.checkNotNullExpressionValue(((VehicleEntity)entity).passengers, "passengers");
            Iterable $this$forEach$iv = (Iterable)var10000;
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               Entity it = (Entity)element$iv;
               int $i$a$_forEach_VehicleEntity$sendHitFeedback$collect$1 = 0;
               sendHitFeedback$collect(players, it, depth + 1);
            }
         } else if (entity instanceof Projectile) {
            sendHitFeedback$collect(players, ((Projectile)entity).getOwner(), depth + 1);
         }
      }
   }

   private static final EntitySyncMessage.SyncedEntity vehicleRadar$lambda$62(
      IntRef $candidates,
      VehicleEntity this$0,
      double $seekRange,
      double $minTargetHeight,
      double $maxTargetHeight,
      Player $player,
      IntRef $losChecks,
      Entity it
   ) {
      boolean var14;
      label30: {
         label29: {
            Intrinsics.checkNotNullParameter($candidates, "$candidates");
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter($player, "$player");
            Intrinsics.checkNotNullParameter($losChecks, "$losChecks");
            int preLosMatch = $candidates.element++;
            if (!(it instanceof VehicleEntity)) {
               VehicleConfig var10000 = VehicleConfig.INSTANCE;
               EntityType var10001 = it.getType();
               Intrinsics.checkNotNullExpressionValue(var10001, "getType(...)");
               if (!var10000.inScanList(var10001)) {
                  break label29;
               }
            }

            if (SeekTool.NOT_IN_SMOKE.test(it)
               && it.distanceToSqr(this$0) <= $seekRange * $seekRange
               && SeekTool.IN_HEIGHT_RANGE.test(it, $minTargetHeight, $maxTargetHeight)
               && !SeekTool.IS_FRIENDLY.test($player, it)) {
               var14 = true;
               break label30;
            }
         }

         var14 = false;
      }

      boolean preLosMatchx = var14;
      if (!preLosMatchx) {
         return null;
      } else {
         int var12 = $losChecks.element++;
         Vec3 var15 = this$0.getEyePosition();
         Intrinsics.checkNotNullExpressionValue(var15, "getEyePosition(...)");
         Vec3 var16 = it.getEyePosition();
         Intrinsics.checkNotNullExpressionValue(var16, "getEyePosition(...)");
         Level var10002 = this$0.level();
         Intrinsics.checkNotNullExpressionValue(var10002, "level(...)");
         if (!VectorTool.checkNoClip(var15, var16, var10002)) {
            return null;
         } else {
            int var17 = it.getId();
            ResourceLocation var10003 = ForgeRegistries.ENTITY_TYPES.getKey(it.getType());
            Intrinsics.checkNotNull(var10003);
            Vec3 var10004 = it.position();
            Intrinsics.checkNotNullExpressionValue(var10004, "position(...)");
            Vec3 var10005 = it.getDeltaMovement();
            Intrinsics.checkNotNullExpressionValue(var10005, "getDeltaMovement(...)");
            CompoundTag var10006 = it.serializeNBT();
            Intrinsics.checkNotNullExpressionValue(var10006, "serializeNBT(...)");
            return new EntitySyncMessage.SyncedEntity(var17, var10003, var10004, var10005, (Tag)var10006);
         }
      }
   }

   private static final void updateBackupAmmoCount$lambda$65(int $count, GunData it) {
      Intrinsics.checkNotNullParameter(it, "it");
      it.backupAmmoCount.set($count);
   }

   private static final boolean clearArrow$lambda$68(Entity e) {
      return e instanceof AbstractArrow;
   }

   private static final boolean clearArrow$lambda$69(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final CharSequence secondaryWeaponContextToken$lambda$79(VehicleEntity this$0, int $seatIndex, int it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      String var10000 = this$0.getGunName($seatIndex, it);
      if (var10000 == null) {
         var10000 = "";
      }

      return var10000;
   }

   private static final Vec3 serverSharedSightEye$lambda$87(VehicleEntity this$0, float $partialTicks, String name, Vec3 local) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(local, "local");
      Vector4d world = this$0.transformPosition(this$0.getTransformFromString(name, $partialTicks), local.x, local.y, local.z);
      return new Vec3(world.x, world.y, world.z);
   }

   private static final Matrix4d registerTransforms$lambda$94(VehicleEntity this$0, Float partialTicks) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(partialTicks, "partialTicks");
      return this$0.getVehicleFlatTransform(partialTicks);
   }

   private static final Matrix4d registerTransforms$lambda$95(VehicleEntity this$0, Float partialTicks) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(partialTicks, "partialTicks");
      return this$0.getTurretTransform(partialTicks);
   }

   private static final Matrix4d registerTransforms$lambda$96(VehicleEntity this$0, Float partialTicks) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(partialTicks, "partialTicks");
      return this$0.getBarrelTransform(partialTicks);
   }

   private static final Matrix4d registerTransforms$lambda$97(VehicleEntity this$0, Float partialTicks) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(partialTicks, "partialTicks");
      return this$0.getGunTransform(partialTicks);
   }

   private static final Matrix4d registerTransforms$lambda$98(VehicleEntity this$0, Float partialTicks) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(partialTicks, "partialTicks");
      return this$0.getPassengerWeaponStationBarrelTransform(partialTicks);
   }

   private static final Matrix4d registerTransforms$lambda$99(VehicleEntity this$0, Float ticks) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(ticks, "ticks");
      return this$0.getVehicleTransform(ticks);
   }

   private static final Vec3 registerTransforms$lambda$100(VehicleEntity this$0, Float pPartialTicks) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(pPartialTicks, "pPartialTicks");
      return this$0.getTurretVector(pPartialTicks);
   }

   private static final Vec3 registerTransforms$lambda$101(VehicleEntity this$0, Float pPartialTicks) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(pPartialTicks, "pPartialTicks");
      return this$0.getBarrelVector(pPartialTicks);
   }

   private static final Vec3 registerTransforms$lambda$102(VehicleEntity this$0, Float partialTicks) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(partialTicks, "partialTicks");
      return this$0.getPassengerWeaponStationVector(partialTicks);
   }

   private static final Vec3 registerTransforms$lambda$103(VehicleEntity this$0, Float var1) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(var1, "<unused var>");
      return this$0.getDeltaMovement().normalize();
   }

   private static final Vec3 registerTransforms$lambda$104(VehicleEntity this$0, Float ticks) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(ticks, "ticks");
      return this$0.getUpVec(ticks);
   }

   private static final Vec3 registerTransforms$lambda$105(VehicleEntity this$0, Float partialTicks) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(partialTicks, "partialTicks");
      return this$0.getViewVector(partialTicks);
   }

   private static final Quaterniond registerTransforms$lambda$106(VehicleEntity this$0, Float tick) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(tick, "tick");
      return VectorTool.combineRotationsPassengerWeaponStation(tick, this$0);
   }

   private static final Quaterniond registerTransforms$lambda$107(VehicleEntity this$0, Float tick) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(tick, "tick");
      return VectorTool.combineRotationsPassengerWeaponStationBarrel(tick, this$0);
   }

   private static final Quaterniond registerTransforms$lambda$108(VehicleEntity this$0, Float tick) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(tick, "tick");
      return VectorTool.combineRotationsTurret(tick, this$0);
   }

   private static final Quaterniond registerTransforms$lambda$109(VehicleEntity this$0, Float tick) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(tick, "tick");
      return VectorTool.combineRotationsBarrel(tick, this$0);
   }

   private static final Quaterniond registerTransforms$lambda$110(VehicleEntity this$0, Float tick) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(tick, "tick");
      return VectorTool.combineRotationsYaw(tick, this$0);
   }

   private static final Quaterniond registerTransforms$lambda$111(VehicleEntity this$0, Float tick) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(tick, "tick");
      return VectorTool.combineRotations(tick, this$0);
   }

   private static final boolean getPlayerLookAtEntityOnVehicle$lambda$129(Entity $shooter, Entity p) {
      Intrinsics.checkNotNullParameter($shooter, "$shooter");
      Intrinsics.checkNotNull(p);
      return !p.isSpectator()
         && p.isAlive()
         && SeekTool.BASIC_FILTER.test(p)
         && !p.getType().is(ModTags.EntityTypes.DECOY)
         && SeekTool.NOT_IN_SMOKE.test(p)
         && p != $shooter
         && !Intrinsics.areEqual(p.getVehicle(), $shooter.getVehicle())
         && !(p instanceof Projectile);
   }

   private static final VehicleAimPresentationFrame buildAimPresentationFrame$reject(
      VehicleEntity this$0, AimPresentationCacheKey $key, AimPresentationAdmissionReason reason
   ) {
      this$0.recordAimPresentationAdmission$superbwarfare($key, reason);
      return null;
   }

   private static final boolean prepareClientAimPresentationContext$lambda$164(VehicleEntity this$0, int $seatIndex, int $weaponIndex, int previousWeaponIndex) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      return this$0.sharesClientPhysicalAimSemantics$superbwarfare($seatIndex, previousWeaponIndex, $weaponIndex);
   }

   private static final boolean getDismountLocationForIndex$lambda$178(VehicleEntity this$0, LivingEntity $passenger, AABB box) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($passenger, "$passenger");
      Intrinsics.checkNotNullParameter(box, "box");
      return this$0.level().noCollision((Entity)$passenger, box);
   }

   private static final Vec3 getDismountLocationForIndex$lambda$180(VehicleEntity this$0, Vec3 pos) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Vec3 var4;
      if (pos != null) {
         int $i$a$_let_VehicleEntity$getDismountLocationForIndex$solved$2$1 = 0;
         Level var10000 = this$0.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         var4 = VehicleDismountSolver.snapToNearbyFloor$default((CollisionGetter)var10000, pos, 0.0, 4, null);
      } else {
         var4 = null;
      }

      return var4;
   }

   private static final boolean resolveStepOutLocation$lambda$181(VehicleEntity this$0, LivingEntity $passenger, AABB box) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($passenger, "$passenger");
      Intrinsics.checkNotNullParameter(box, "box");
      return this$0.level().noCollision((Entity)$passenger, box);
   }

   private static final Vec3 resolveStepOutLocation$lambda$183(VehicleEntity this$0, Vec3 pos) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Vec3 var4;
      if (pos != null) {
         int $i$a$_let_VehicleEntity$resolveStepOutLocation$2$1 = 0;
         Level var10000 = this$0.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         var4 = VehicleDismountSolver.snapToNearbyFloor$default((CollisionGetter)var10000, pos, 0.0, 4, null);
      } else {
         var4 = null;
      }

      return var4;
   }

   private static final boolean dismount$lambda$184(VehicleEntity this$0, LivingEntity $passenger, AABB box) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($passenger, "$passenger");
      Intrinsics.checkNotNullParameter(box, "box");
      return this$0.level().noCollision((Entity)$passenger, box);
   }

   private static final Vec3 dismount$lambda$186(VehicleEntity this$0, Vec3 pos) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Vec3 var4;
      if (pos != null) {
         int $i$a$_let_VehicleEntity$dismount$solved$2$1 = 0;
         Level var10000 = this$0.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         var4 = VehicleDismountSolver.snapToNearbyFloor$default((CollisionGetter)var10000, pos, 0.0, 4, null);
      } else {
         var4 = null;
      }

      return var4;
   }

   private static final Vec3 move$lambda$202$lambda$201(VehicleEntity this$0, Vec3 supported) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(supported, "supported");
      return this$0.vehicleCollisionEnvironmentService.collide(supported, false);
   }

   private static final Vec3 move$lambda$202(VehicleEntity this$0, Vec3 nativeResolved) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(nativeResolved, "nativeResolved");
      return this$0.fixedWingGroundContactService.constrainMovement(nativeResolved, _a0 -> VehicleEntity.move$lambda$202$lambda$201(this, _a0));
   }

   private static final void playTrackSound$lambda$206(VehicleEntity it) {
   }

   private static final void playEngineSound$lambda$207(VehicleEntity it) {
   }

   private static final boolean authoredEngineAudio$lambda$208(VehicleEntity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return false;
   }

   private static final boolean authoredTurretAudio$lambda$209(VehicleEntity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return false;
   }

   private static final void tickCustomLoopSound$lambda$210(VehicleEntity var0, VehicleLoopSoundChannel var1) {
      Intrinsics.checkNotNullParameter(var1, "<unused var>");
   }

   private static final void playSwimSound$lambda$211(VehicleEntity it) {
   }

   private static final void playHornSound$lambda$212(VehicleEntity it) {
   }

   private static final void playStukaSound$lambda$213(VehicleEntity it) {
   }

   private static final void playHeliCrashSound$lambda$214(VehicleEntity it) {
   }

   private static final void playVehicleSkipSound$lambda$215(VehicleEntity it) {
   }

   private static final void playFireSound$lambda$216(VehicleEntity it) {
      Intrinsics.checkNotNullParameter(it, "it");
   }

   // $VF: synthetic method
   // $VF: bridge method
   static {
      KProperty[] var0 = new KProperty[]{
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "forwardInputDown", "forwardInputDown()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "backInputDown", "backInputDown()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "leftInputDown", "leftInputDown()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "rightInputDown", "rightInputDown()Z", 0))
         ),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "upInputDown", "upInputDown()Z", 0))),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "downInputDown", "downInputDown()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "fireInputDown", "fireInputDown()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "decoyInputDown", "decoyInputDown()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "sprintInputDown", "sprintInputDown()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "mouseMoveSpeedX", "getMouseMoveSpeedX()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "mouseMoveSpeedY", "getMouseMoveSpeedY()F", 0))
         ),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "power", "getPower()F", 0))),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "deltaRot", "getDeltaRot()F", 0))),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "decoyReady", "getDecoyReady()Z", 0))),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "synchedPropellerRot", "getSynchedPropellerRot()F", 0))
         ),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "planeBreak", "getPlaneBreak()F", 0))),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "synchedGearRot", "getSynchedGearRot()F", 0))
         ),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "gearUp", "getGearUp()Z", 0))),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "synchedWingSweep", "getSynchedWingSweep()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "wingSweepSwept", "getWingSweepSwept()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "subEngineDamaged", "getSubEngineDamaged()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "subEngineHealth", "getSubEngineHealth()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "mainEngineDamaged", "getMainEngineDamaged()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "mainEngineHealth", "getMainEngineHealth()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "leftWheelDamaged", "getLeftWheelDamaged()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "leftWheelHealth", "getLeftWheelHealth()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "rightWheelDamaged", "getRightWheelDamaged()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "rightWheelHealth", "getRightWheelHealth()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "turretDamaged", "getTurretDamaged()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "turretHealth", "getTurretHealth()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "selectedWeapon", "getSelectedWeapon()Ljava/util/List;", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "secondaryWeapon", "getSecondaryWeapon()Ljava/util/List;", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "chargeProgress", "getChargeProgress()F", 0))
         ),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "laserScale", "getLaserScale()F", 0))),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "laserScaleO", "getLaserScaleO()F", 0))),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "laserLength", "getLaserLength()F", 0))),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "serverYaw", "getServerYaw()F", 0))),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "serverPitch", "getServerPitch()F", 0))),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "cannonRecoilTime", "getCannonRecoilTime()I", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "cannonRecoilForce", "getCannonRecoilForce()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "override", "getOverride()Ljava/lang/String;", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(
               new MutablePropertyReference1Impl(VehicleEntity.class, "lastAttackerUUID", "getLastAttackerUUID()Ljava/lang/String;", 0)
            )
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "lastDriverUUID", "getLastDriverUUID()Ljava/lang/String;", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "dogTagIcon", "getDogTagIcon()Ljava/util/List;", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(
               new MutablePropertyReference1Impl(VehicleEntity.class, "aiTurretTargetUUID", "getAiTurretTargetUUID()Ljava/lang/String;", 0)
            )
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(
               new MutablePropertyReference1Impl(VehicleEntity.class, "aiPassengerWeaponTargetUUID", "getAiPassengerWeaponTargetUUID()Ljava/lang/String;", 0)
            )
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "yawWhileShoot", "getYawWhileShoot()F", 0))
         ),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "hornVolume", "getHornVolume()F", 0))),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "isWreck", "isWreck()Z", 0))),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "aircraftWreckStart", "getAircraftWreckStart()J", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "aircraftWreckMotionX", "getAircraftWreckMotionX()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "aircraftWreckMotionY", "getAircraftWreckMotionY()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "aircraftWreckMotionZ", "getAircraftWreckMotionZ()F", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "aircraftWreckWings", "getAircraftWreckWings()I", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "aircraftWreckImpactTime", "getAircraftWreckImpactTime()J", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "sympatheticDetonated", "getSympatheticDetonated()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "turretBurned", "getTurretBurned()Z", 0))
         ),
         Reflection.mutableProperty1(
            (MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "turretBurnTimer", "getTurretBurnTimer()I", 0))
         ),
         Reflection.mutableProperty1((MutablePropertyReference1)(new MutablePropertyReference1Impl(VehicleEntity.class, "hoverMode", "getHoverMode()Z", 0)))
      };
      $$delegatedProperties = var0;
      EntityDataAccessor var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      HEALTH = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      OVERRIDE = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      LAST_ATTACKER_UUID = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      LAST_DRIVER_UUID = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, (EntityDataSerializer)ModSerializers.SHORT_LIST_LIST_SERIALIZER.get());
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      DOG_TAG_ICON = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      AI_TURRET_TARGET_UUID = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      AI_PASSENGER_WEAPON_TARGET_UUID = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      DELTA_ROT = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      MOUSE_SPEED_X = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      MOUSE_SPEED_Y = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, (EntityDataSerializer)ModSerializers.INT_LIST_SERIALIZER.get());
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      SELECTED_WEAPON = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, (EntityDataSerializer)ModSerializers.INT_LIST_SERIALIZER.get());
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      SECONDARY_WEAPON = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      TURRET_HEALTH = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      L_WHEEL_HEALTH = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      R_WHEEL_HEALTH = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      MAIN_ENGINE_HEALTH = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      SUB_ENGINE_HEALTH = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      TURRET_DAMAGED = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      L_WHEEL_DAMAGED = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      R_WHEEL_DAMAGED = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      MAIN_ENGINE_DAMAGED = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      SUB_ENGINE_DAMAGED = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      HORN_VOLUME = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      SERVER_YAW = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      SERVER_PITCH = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      VEHICLE_POSE_SNAPSHOT = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      VEHICLE_FLIGHT_INSTRUMENT_SNAPSHOT = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      WEAPON_SCHEDULER_SNAPSHOT = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      VEHICLE_AIM_SNAPSHOT = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      VEHICLE_ACTION_SNAPSHOT = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      MODULE_STATE_SNAPSHOT = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      CANNON_RECOIL_TIME = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      CANNON_RECOIL_FORCE = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      POWER = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      YAW_WHILE_SHOOT = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      DECOY_READY = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      SYNCHED_PROPELLER_ROT = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      SYNCHED_GEAR_ROT = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      GEAR_UP = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      FORWARD_INPUT_DOWN = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      BACK_INPUT_DOWN = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      LEFT_INPUT_DOWN = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      RIGHT_INPUT_DOWN = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      UP_INPUT_DOWN = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      DOWN_INPUT_DOWN = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      DECOY_INPUT_DOWN = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      FIRE_INPUT_DOWN = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      SPRINT_INPUT_DOWN = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      PLANE_BREAK = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      ENERGY = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      LASER_LENGTH = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      LASER_SCALE = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      LASER_SCALE_O = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      CHARGE_PROGRESS = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      IS_WRECK = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      SYMPATHETIC_DETONATED = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      TURRET_BURNED = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      TURRET_BURN_TIMER = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      HOVER_MODE = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, (EntityDataSerializer)ModSerializers.VEHICLE_GUN_DATA_MAP_SERIALIZER.get());
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      GUN_DATA_MAP = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      AIRCRAFT_COUNTERMEASURE_LEVELS = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      AIRCRAFT_COUNTERMEASURE_TIMERS = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.LONG);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      AIRCRAFT_WRECK_START = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      AIRCRAFT_WRECK_MOTION_X = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      AIRCRAFT_WRECK_MOTION_Y = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      AIRCRAFT_WRECK_MOTION_Z = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.INT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      AIRCRAFT_WRECK_WINGS = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.LONG);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      AIRCRAFT_WRECK_IMPACT_TIME = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      SYNCHED_WING_SWEEP = var10000;
      var10000 = SynchedEntityData.defineId(VehicleEntity.class, EntityDataSerializers.BOOLEAN);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      WING_SWEEP_SWEPT = var10000;
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      protected final EntityDataAccessor<Map<String, GunData>> getGUN_DATA_MAP() {
         return VehicleEntity.GUN_DATA_MAP;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$2;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$3;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$4;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$5;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$6;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$7;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$8;

      static {
         int[] var0 = new int[VehicleContainerType.values().length];

         try {
            var0[VehicleContainerType.MINI.ordinal()] = 1;
         } catch (NoSuchFieldError var33) {
         }

         try {
            var0[VehicleContainerType.SMALL.ordinal()] = 2;
         } catch (NoSuchFieldError var32) {
         }

         try {
            var0[VehicleContainerType.MEDIUM.ordinal()] = 3;
         } catch (NoSuchFieldError var31) {
         }

         try {
            var0[VehicleContainerType.LARGE.ordinal()] = 4;
         } catch (NoSuchFieldError var30) {
         }

         try {
            var0[VehicleContainerType.HUGE.ordinal()] = 5;
         } catch (NoSuchFieldError var29) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[ShotRejectionReason.values().length];

         try {
            var0[ShotRejectionReason.NO_WEAPON.ordinal()] = 1;
         } catch (NoSuchFieldError var28) {
         }

         try {
            var0[ShotRejectionReason.NOT_SERVER_AUTHORITY.ordinal()] = 2;
         } catch (NoSuchFieldError var27) {
         }

         try {
            var0[ShotRejectionReason.ACTION_BLOCKED.ordinal()] = 3;
         } catch (NoSuchFieldError var26) {
         }

         $EnumSwitchMapping$1 = var0;
         var0 = new int[VehicleLoopSoundMode.values().length];

         try {
            var0[VehicleLoopSoundMode.NATIVE.ordinal()] = 1;
         } catch (NoSuchFieldError var25) {
         }

         try {
            var0[VehicleLoopSoundMode.CUSTOM.ordinal()] = 2;
         } catch (NoSuchFieldError var24) {
         }

         try {
            var0[VehicleLoopSoundMode.OFF.ordinal()] = 3;
         } catch (NoSuchFieldError var23) {
         }

         $EnumSwitchMapping$2 = var0;
         var0 = new int[OBB.Part.values().length];

         try {
            var0[OBB.Part.TURRET.ordinal()] = 1;
         } catch (NoSuchFieldError var22) {
         }

         try {
            var0[OBB.Part.WHEEL_LEFT.ordinal()] = 2;
         } catch (NoSuchFieldError var21) {
         }

         try {
            var0[OBB.Part.WHEEL_RIGHT.ordinal()] = 3;
         } catch (NoSuchFieldError var20) {
         }

         try {
            var0[OBB.Part.MAIN_ENGINE.ordinal()] = 4;
         } catch (NoSuchFieldError var19) {
         }

         try {
            var0[OBB.Part.SUB_ENGINE.ordinal()] = 5;
         } catch (NoSuchFieldError var18) {
         }

         $EnumSwitchMapping$3 = var0;
         var0 = new int[VehicleCriticalPartFailureMode.values().length];

         try {
            var0[VehicleCriticalPartFailureMode.LEGACY_VEHICLE_TYPE.ordinal()] = 1;
         } catch (NoSuchFieldError var17) {
         }

         try {
            var0[VehicleCriticalPartFailureMode.TURRET_AND_ENGINES.ordinal()] = 2;
         } catch (NoSuchFieldError var16) {
         }

         try {
            var0[VehicleCriticalPartFailureMode.NONE.ordinal()] = 3;
         } catch (NoSuchFieldError var15) {
         }

         $EnumSwitchMapping$4 = var0;
         var0 = new int[VehicleAimOpticalCameraPolicy.values().length];

         try {
            var0[VehicleAimOpticalCameraPolicy.FOV_ONLY.ordinal()] = 1;
         } catch (NoSuchFieldError var14) {
         }

         try {
            var0[VehicleAimOpticalCameraPolicy.WEAPON_ATTACHMENT.ordinal()] = 2;
         } catch (NoSuchFieldError var13) {
         }

         try {
            var0[VehicleAimOpticalCameraPolicy.SEAT_AUTHORED.ordinal()] = 3;
         } catch (NoSuchFieldError var12) {
         }

         $EnumSwitchMapping$5 = var0;
         var0 = new int[EngineType.values().length];

         try {
            var0[EngineType.TRACK.ordinal()] = 1;
         } catch (NoSuchFieldError var11) {
         }

         try {
            var0[EngineType.HELICOPTER.ordinal()] = 2;
         } catch (NoSuchFieldError var10) {
         }

         $EnumSwitchMapping$6 = var0;
         var0 = new int[VehicleAimChannel.values().length];

         try {
            var0[VehicleAimChannel.TURRET.ordinal()] = 1;
         } catch (NoSuchFieldError var9) {
         }

         try {
            var0[VehicleAimChannel.PASSENGER_WEAPON.ordinal()] = 2;
         } catch (NoSuchFieldError var8) {
         }

         $EnumSwitchMapping$7 = var0;
         var0 = new int[VehicleType.values().length];

         try {
            var0[VehicleType.TANK.ordinal()] = 1;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[VehicleType.APC.ordinal()] = 2;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[VehicleType.AA.ordinal()] = 3;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[VehicleType.CAR.ordinal()] = 4;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleType.ARTILLERY.ordinal()] = 5;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleType.DEFENSE.ordinal()] = 6;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$8 = var0;
      }
   }
}
