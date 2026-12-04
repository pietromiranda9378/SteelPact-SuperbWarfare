package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager
import com.atsuishio.superbwarfare.api.aircraft.AircraftContactFuze
import com.atsuishio.superbwarfare.api.aircraft.AircraftDesignationData
import com.atsuishio.superbwarfare.api.aircraft.AircraftManualCommand
import com.atsuishio.superbwarfare.api.aircraft.AircraftProximityIndex
import com.atsuishio.superbwarfare.api.aircraft.AircraftTvGuidance
import com.atsuishio.superbwarfare.api.projectile.GuidedManeuverPolicy
import com.atsuishio.superbwarfare.api.projectile.GuidedMissileGuidance
import com.atsuishio.superbwarfare.api.projectile.GuidedPhysicalRocketFlight
import com.atsuishio.superbwarfare.api.projectile.GuidedPropulsionPhase
import com.atsuishio.superbwarfare.api.projectile.GuidedPropulsionProfile
import com.atsuishio.superbwarfare.api.projectile.GuidedPropulsionState
import com.atsuishio.superbwarfare.api.projectile.LoadedProjectileFlight
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.TvPhysicalRocketFlight
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidanceContext
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.resource.BedrockModelLoader
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.Item
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import java.util.UUID
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

open class WireGuideMissileEntity(type: EntityType<out WireGuideMissileEntity>, level: Level) :
    MissileProjectile(type, level), BasicGeoProjectileEntity {

    var launcherVehicleUUID: UUID? = null
    private var launcherWeaponGuidanceContext: VehicleWeaponGuidanceContext? = null
    private var physicalLaserFlight: GuidedPhysicalRocketFlight? = null
    private var physicalTvFlight: TvPhysicalRocketFlight? = null
    private var propulsionState: GuidedPropulsionState? = null
    private var propulsionInitialized = false
    private var inheritedPlatformMotion: Vec3 = Vec3.ZERO
    private var guidedPropulsionEnabled = false
    private var latchedTopAttack: Boolean? = null

    var actualGuidanceTargetUUID: UUID? = null
        private set

    private var previousFlightWobble: Vec3 = Vec3.ZERO
    private var laserLosBlocked = false

    init {
        this.noCulling = true
    }

    fun launcherGuidanceContext(): VehicleWeaponGuidanceContext? = launcherWeaponGuidanceContext

    fun hasPhysicalTvFlight(): Boolean = physicalTvFlight != null

    override fun farProjectileLifetimeTicks(): Int {
        return life.coerceIn(0, farProjectileMaximumLifetimeTicks() - 1) + 1
    }

    override fun farProjectileMaximumLifetimeTicks(): Int {
        val authored = life + 1
        val flight = physicalTvFlight
            ?: return max(super.farProjectileMaximumLifetimeTicks(), authored).coerceAtMost(40000)
        val seconds = flight.configuration.guided.flight.motor.burnDurationSeconds +
            flight.configuration.ejectionTicks / 20.0 +
            180.0
        return max(ceil(seconds * 20.0).toInt(), authored).coerceAtMost(40000)
    }

    fun tvFuelRemainingKg(): Double {
        return if (level().isClientSide) {
            entityData.get(TV_FUEL_REMAINING_KG).toDouble()
        } else {
            physicalTvFlight?.fuelRemainingKg ?: 0.0
        }
    }

    fun initializePhysicalTvFlight(configuration: TvPhysicalRocketFlight.Configuration, sampledAxis: Vec3) {
        require(!level().isClientSide && physicalTvFlight == null && physicalLaserFlight == null && !hasPhysicalRocketMotor())
        disableGuidedPropulsion()
        physicalTvFlight = TvPhysicalRocketFlight.start(configuration, sampledAxis)
        publishPhysicalTvPhase()
    }

    private fun publishPhysicalTvPhase() {
        val state = physicalTvFlight ?: return
        entityData.set(GUIDED_PROPULSION_ENABLED, true)
        entityData.set(
            GUIDED_PROPULSION_PHASE,
            when {
                state.ejecting -> GuidedPropulsionPhase.EJECTION.code
                state.burning -> GuidedPropulsionPhase.THRUST.code
                else -> GuidedPropulsionPhase.FUEL_OUT.code
            }
        )
        entityData.set(GUIDED_PROPULSION_SPEED, deltaMovement.length().toFloat())
        entityData.set(GUIDED_PROPULSION_TRAIL_ACTIVE, state.thrustAppliedLastStep && state.burning)
        entityData.set(TV_FUEL_REMAINING_KG, state.fuelRemainingKg.toFloat())
    }

    fun initializePhysicalLaserFlight(
        configuration: GuidedPhysicalRocketFlight.Configuration,
        sampledAxis: Vec3
    ) {
        require(!level().isClientSide && physicalLaserFlight == null && physicalTvFlight == null && !hasPhysicalRocketMotor())
        require(persistentData.hasUUID("BvpLaserAircraft") && !persistentData.contains("BvpCommandMode")) {
            "Physical LASER motor requires the aircraft laser launch path"
        }
        disableGuidedPropulsion()
        physicalLaserFlight = GuidedPhysicalRocketFlight.start(configuration, sampledAxis)
        publishPhysicalLaserPhase()
    }

    private fun publishPhysicalLaserPhase() {
        val state = physicalLaserFlight ?: return
        entityData.set(GUIDED_PROPULSION_ENABLED, true)
        entityData.set(
            GUIDED_PROPULSION_PHASE,
            if (state.burning) GuidedPropulsionPhase.THRUST.code else GuidedPropulsionPhase.FUEL_OUT.code
        )
        entityData.set(GUIDED_PROPULSION_SPEED, deltaMovement.length().toFloat())
        entityData.set(GUIDED_PROPULSION_TRAIL_ACTIVE, state.burning)
    }

    private fun usesLatchedTopAttack(): Boolean {
        return latchedTopAttack ?: (
            GuidedMissileGuidance.GuidedTargetMode.fromProfile(ProjectileProfiles.resolve(this))
                == GuidedMissileGuidance.GuidedTargetMode.TOP_ATTACK
            ).also { latchedTopAttack = it }
    }

    override fun defineSynchedData() {
        super.defineSynchedData()
        entityData.define(TV_FUEL_REMAINING_KG, 0f)
        entityData.define(GUIDED_PROPULSION_ENABLED, false)
        entityData.define(GUIDED_PROPULSION_PHASE, GuidedPropulsionPhase.FUEL_OUT.code)
        entityData.define(GUIDED_PROPULSION_SPEED, 0f)
        entityData.define(GUIDED_PROPULSION_INHERITED_X, 0f)
        entityData.define(GUIDED_PROPULSION_INHERITED_Y, 0f)
        entityData.define(GUIDED_PROPULSION_INHERITED_Z, 0f)
        entityData.define(GUIDED_PROPULSION_TRAIL_ACTIVE, false)
    }

    fun hasGuidedPropulsion(): Boolean {
        return physicalTvFlight != null ||
            physicalLaserFlight != null ||
            guidedPropulsionEnabled ||
            entityData.get(GUIDED_PROPULSION_ENABLED)
    }

    fun guidedPropulsionPhase(): GuidedPropulsionPhase {
        return GuidedPropulsionPhase.fromCode(entityData.get(GUIDED_PROPULSION_PHASE))
    }

    fun isGuidedPropulsionThrusting(): Boolean {
        return hasGuidedPropulsion() && guidedPropulsionPhase() == GuidedPropulsionPhase.THRUST
    }

    fun suppressesGuidedPropulsionTrail(): Boolean {
        return hasGuidedPropulsion() && (
            guidedPropulsionPhase() == GuidedPropulsionPhase.EJECTION ||
                (isGuidedPropulsionThrusting() && !entityData.get(GUIDED_PROPULSION_TRAIL_ACTIVE))
            )
    }

    fun guidedPropulsionSpeed(): Double {
        if (physicalLaserFlight != null || physicalTvFlight != null) {
            return deltaMovement.length()
        }
        val synchronized = entityData.get(GUIDED_PROPULSION_SPEED).toDouble()
        return if (level().isClientSide && synchronized.isFinite() && synchronized > 0.0) {
            synchronized
        } else {
            propulsionState?.speed ?: 0.0
        }
    }

    fun initializeGuidedPropulsion(
        profile: GuidedPropulsionProfile,
        initialRelativeMotion: Vec3,
        inheritedMotion: Vec3
    ): Boolean {
        if (!profile.isValid() || !finite(initialRelativeMotion) || !finite(inheritedMotion)) {
            disableGuidedPropulsion()
            return false
        }
        propulsionInitialized = true
        propulsionState = GuidedPropulsionState.launch(profile)
        inheritedPlatformMotion = Vec3.ZERO
        guidedPropulsionEnabled = true
        entityData.set(GUIDED_PROPULSION_ENABLED, true)
        val state = requireNotNull(propulsionState)
        entityData.set(GUIDED_PROPULSION_PHASE, state.phase.code)
        val direction = initialRelativeMotion.takeIf { it.lengthSqr() > 1.0E-12 }?.normalize()
            ?: lookAngle.takeIf { finite(it) && it.lengthSqr() > 1.0E-12 }?.normalize()
            ?: Vec3(0.0, 0.0, 1.0)
        val initialVelocity = direction.scale(profile.launchSpeed()).add(inheritedMotion)
        deltaMovement = initialVelocity
        entityData.set(GUIDED_PROPULSION_SPEED, initialVelocity.length().toFloat())
        entityData.set(GUIDED_PROPULSION_TRAIL_ACTIVE, false)
        entityData.set(GUIDED_PROPULSION_INHERITED_X, 0f)
        entityData.set(GUIDED_PROPULSION_INHERITED_Y, 0f)
        entityData.set(GUIDED_PROPULSION_INHERITED_Z, 0f)
        return true
    }

    private fun disableGuidedPropulsion() {
        propulsionInitialized = true
        propulsionState = null
        inheritedPlatformMotion = Vec3.ZERO
        guidedPropulsionEnabled = false
        entityData.set(GUIDED_PROPULSION_ENABLED, false)
        entityData.set(GUIDED_PROPULSION_PHASE, GuidedPropulsionPhase.FUEL_OUT.code)
        entityData.set(GUIDED_PROPULSION_SPEED, 0f)
        entityData.set(GUIDED_PROPULSION_INHERITED_X, 0f)
        entityData.set(GUIDED_PROPULSION_INHERITED_Y, 0f)
        entityData.set(GUIDED_PROPULSION_INHERITED_Z, 0f)
        entityData.set(GUIDED_PROPULSION_TRAIL_ACTIVE, false)
    }

    override fun getDefaultItem(): Item {
        return ModItems.MEDIUM_ANTI_GROUND_MISSILE.get()
    }

    override fun tick() {
        actualGuidanceTargetUUID = null
        val physical = physicalLaserFlight
        val tvPhysical = physicalTvFlight
        val maneuver = (
            tvPhysical?.configuration?.guided?.maneuver
                ?: physical?.configuration?.maneuver
            )?.oneToOneScale()
            ?: GuidedManeuverPolicy.from(ProjectileProfiles.resolve(this))
        val guided = propulsionState?.profile
            ?: ProjectileProfiles.guidedPropulsion(this)
            ?: GuidedPropulsionProfile.DEFAULT
        val turnRate = tvPhysical?.configuration?.guided?.turnDegreesPerSecond
            ?: physical?.configuration?.turnDegreesPerSecond
            ?: guided.maxTurnRateDegreesPerSecond

        if (!level().isClientSide && !propulsionInitialized && physical == null && tvPhysical == null) {
            initializeGuidedPropulsion(guided, deltaMovement, Vec3.ZERO)
        }

        val movementPhase = guidedPropulsionPhase()
        super.tick()
        if (isRemoved) return

        if (!finite(deltaMovement)) {
            discard()
            return
        }

        val laserPointMode = persistentData.hasUUID("BvpLaserAircraft")
        val tvMode = persistentData.getString("BvpCommandMode") == "TV"
        val topAttackMode = !laserPointMode && usesLatchedTopAttack()

        if (!level().isClientSide && tickCount > 1 && (tvMode || laserPointMode || topAttackMode || launcherVehicleUUID != null)) {
            AircraftContactFuze.strike(
                this,
                Vec3(xo, yo, zo),
                position(),
                0.5 * max(bbWidth.toDouble(), bbHeight.toDouble())
            ) { canHitEntity(it) }?.let {
                impactFromCarrier(it)
                if (isRemoved) return
            }
        }

        var guidedInheritedMotion = effectiveInheritedMotion()
        if (!level().isClientSide) {
            deltaMovement = GuidedMissileGuidance.removeSpinPerturbation(
                deltaMovement,
                guidedInheritedMotion,
                previousFlightWobble
            )
            previousFlightWobble = Vec3.ZERO

            physical?.let {
                deltaMovement = it.advance(deltaMovement)
                publishPhysicalLaserPhase()
            }

            tvPhysical?.let {
                deltaMovement = it.advance(deltaMovement)
                publishPhysicalTvPhase()
            }

            propulsionState?.let { state ->
                val relativeSpeed = deltaMovement.subtract(guidedInheritedMotion).length()
                if (!relativeSpeed.isFinite()) {
                    discard()
                    return
                }
                state.completeMovement(relativeSpeed)?.let { powered ->
                    applyGuidedPropulsionMagnitude(powered)
                }
                entityData.set(GUIDED_PROPULSION_PHASE, state.phase.code)
                entityData.set(GUIDED_PROPULSION_SPEED, state.speed.toFloat())
                entityData.set(
                    GUIDED_PROPULSION_TRAIL_ACTIVE,
                    movementPhase == GuidedPropulsionPhase.THRUST && state.phase == GuidedPropulsionPhase.THRUST
                )
            }

            guidedInheritedMotion = effectiveInheritedMotion()
        } else if (physical == null && tvPhysical == null && isGuidedPropulsionThrusting()) {
            applyGuidedPropulsionMagnitude(guidedPropulsionSpeed())
        }

        mediumTrail()

        val owner = this.owner
        val vehicle = owner?.vehicle
        if (!level().isClientSide &&
            hasGuidedPropulsion() &&
            movementPhase != GuidedPropulsionPhase.EJECTION &&
            tickCount > 0 &&
            (if (physical != null) laserPointMode else laserPointMode || tvMode || topAttackMode || (owner != null && vehicle is VehicleEntity))
        ) {
            var acceptedPhysicalGuidance = false
            var toVec = deltaMovement.subtract(guidedInheritedMotion)
            val relativeSpeed = toVec.length()

            val topAttackTarget = if (topAttackMode) {
                val tracked = if (targetUUID != "none") {
                    EntityFindUtil.findEntity(level(), targetUUID)
                } else {
                    null
                }
                if (tracked != null && tracked.isAlive) {
                    tracked.boundingBox.center.takeIf { finite(it) }?.let {
                        this.targetPos = it
                    }
                }
                this.targetPos?.takeIf { finite(it) }
            } else {
                null
            }

            if (tvMode) {
                AircraftTvGuidance.steeringDirection(this)?.let {
                    toVec = it
                    acceptedPhysicalGuidance = true
                    actualGuidanceTargetUUID = AircraftTvGuidance.trackedVehicle(this)
                }
            } else if (persistentData.getString("BvpCommandMode") == "MCLOS") {
                val context = launcherWeaponGuidanceContext
                if (vehicle is VehicleEntity &&
                    owner is ServerPlayer &&
                    launcherVehicleUUID == vehicle.uuid &&
                    context?.launcherControllerUUID == owner.uuid &&
                    vehicle.getSeatIndex(owner) == context.seatIndex &&
                    vehicle.getGunName(context.seatIndex, context.weaponIndex) == context.weaponName
                ) {
                    val up = Vec3(
                        persistentData.getDouble("BvpCommandUpX"),
                        persistentData.getDouble("BvpCommandUpY"),
                        persistentData.getDouble("BvpCommandUpZ")
                    )
                    toVec = AircraftManualCommand.direction(
                        vehicle,
                        owner,
                        toVec,
                        up,
                        guided.maxTurnRateDegreesPerSecond
                    )
                }
            } else if (laserPointMode) {
                val designation = AircraftArmamentManager.laserDesignation(this)
                val point = designation?.point
                val serverLevel = level() as? ServerLevel
                if (point != null && serverLevel != null && tickCount % 10 == 0) {
                    val designator = designation.designator
                    laserLosBlocked = if (designator == null) {
                        false
                    } else {
                        val origin = designator.boundingBox.center
                        val unloaded = LoadedProjectileFlight.crossesGap(origin, point) { x, z ->
                            ProjectileCollisionQueries.isLoaded(serverLevel, x, z)
                        }
                        if (!unloaded) {
                            val clip = serverLevel.clip(
                                ClipContext(
                                    origin,
                                    point,
                                    ClipContext.Block.COLLIDER,
                                    ClipContext.Fluid.NONE,
                                    designator
                                )
                            )
                            clip.type == HitResult.Type.BLOCK && clip.location.distanceToSqr(point) > 4.0
                        } else {
                            false
                        }
                    }
                }

                val activePoint = if (laserLosBlocked) null else point
                val paintedTarget = designation?.paintedTarget
                val aimedPoint = if (activePoint != null && paintedTarget != null) {
                    leadInterceptPoint(
                        position(),
                        deltaMovement,
                        activePoint,
                        entityVelocity(paintedTarget),
                        relativeSpeed
                    )
                } else {
                    activePoint
                }

                val loftSpec = GuidedMissileGuidance.TopAttackLoftSpec.fromProfile(ProjectileProfiles.resolve(this))
                val loftAimPoint = if (aimedPoint != null && loftSpec != null && loftSpec.enabled) {
                    val loft = GuidedMissileGuidance.topAttackLoftBlocks(position(), aimedPoint, loftSpec)
                    aimedPoint.add(0.0, loft, 0.0)
                } else {
                    aimedPoint
                }

                val seekerCone = maneuver?.seekerConeDegrees ?: 45.0
                val desired = if (loftAimPoint != null && aimedPoint != null && loftAimPoint !== aimedPoint) {
                    if (GuidedMissileGuidance.laserSeekerDirection(
                            position(),
                            lookAngle,
                            aimedPoint,
                            relativeSpeed,
                            guidedInheritedMotion,
                            seekerCone
                        ) != null
                    ) {
                        GuidedMissileGuidance.laserInterceptDirection(
                            position(),
                            loftAimPoint,
                            relativeSpeed,
                            guidedInheritedMotion
                        )
                    } else {
                        null
                    }
                } else {
                    GuidedMissileGuidance.laserSeekerDirection(
                        position(),
                        lookAngle,
                        aimedPoint,
                        relativeSpeed,
                        guidedInheritedMotion,
                        seekerCone
                    )
                }

                if (desired != null) {
                    toVec = desired
                    acceptedPhysicalGuidance = true
                    if (paintedTarget != null) {
                        actualGuidanceTargetUUID = paintedTarget.uuid
                    } else if (activePoint != null) {
                        actualGuidanceTargetUUID = level().getEntitiesOfClass(
                            VehicleEntity::class.java,
                            AABB(activePoint, activePoint).inflate(0.001)
                        ) { it.isAlive && !it.isWreck && it.boundingBox.contains(activePoint) }
                            .minByOrNull { it.id }
                            ?.uuid
                    }
                }
            } else if (topAttackTarget != null) {
                val resolvedProfile = ProjectileProfiles.resolve(this)
                val loftSpec = GuidedMissileGuidance.TopAttackLoftSpec.fromProfile(resolvedProfile)
                    ?: throw IllegalStateException(
                        "[SBW Top Attack] ${resolvedProfile?.id}: TOP_ATTACK requires superbwarfare:top_attack_loft_v1"
                    )
                GuidedMissileGuidance.topAttackDirection(position(), topAttackTarget, loftSpec)?.let {
                    toVec = it
                    if (!lost && !lostTarget && !distracted) {
                        actualGuidanceTargetUUID = runCatching { UUID.fromString(targetUUID) }.getOrNull()
                    }
                }
            } else if (vehicle is VehicleEntity && launcherVehicleUUID == vehicle.uuid) {
                if (!persistentData.getBoolean(SIGHT_CHECKED)) {
                    persistentData.putBoolean(SIGHT_CHECKED, true)
                    val serverLevel = level() as? ServerLevel
                    val hasDesignation = serverLevel != null &&
                        AircraftDesignationData.get(serverLevel).get(vehicle.uuid) != null
                    if ((owner is ServerPlayer && AircraftArmamentManager.sightActive(vehicle, vehicle.getSeatIndex(owner))) ||
                        hasDesignation
                    ) {
                        AircraftArmamentManager.tagDesignatedGuidance(persistentData, vehicle)
                    }
                }

                val designated = AircraftArmamentManager.designatedTarget(this)
                val launchContext = launcherWeaponGuidanceContext
                val guidanceRay = if (launchContext != null) {
                    (owner as? LivingEntity)?.let { vehicle.resolveLaunchedWeaponGuidanceRay(it, launchContext) }
                } else {
                    null
                }
                val saclosAirLead = if (designated == null && guidanceRay != null) {
                    (level() as? ServerLevel)?.let { serverLevel ->
                        saclosAirLeadDirection(
                            serverLevel,
                            vehicle,
                            position(),
                            deltaMovement,
                            guidanceRay.origin,
                            guidanceRay.direction,
                            relativeSpeed
                        )
                    }
                } else {
                    null
                }

                if (saclosAirLead != null) {
                    toVec = saclosAirLead.first
                    actualGuidanceTargetUUID = saclosAirLead.second
                } else {
                    GuidedMissileGuidance.designatedOrRay(
                        position(),
                        designated,
                        guidanceRay?.origin,
                        guidanceRay?.direction,
                        relativeSpeed,
                        guided.guidanceLookAheadTicks
                    )?.let {
                        toVec = it
                    }
                }
            }

            deltaMovement = when {
                tvPhysical != null -> if (acceptedPhysicalGuidance) tvPhysical.steer(deltaMovement, toVec) else deltaMovement
                physical != null -> if (acceptedPhysicalGuidance) physical.steer(deltaMovement, toVec) else deltaMovement
                maneuver == null -> GuidedMissileGuidance.steer(deltaMovement, guidedInheritedMotion, toVec, turnRate)
                else -> GuidedMissileGuidance.steerManeuver(deltaMovement, guidedInheritedMotion, toVec, turnRate, maneuver)
            }

            val relative = deltaMovement.subtract(guidedInheritedMotion)
            if (relative.lengthSqr() > 1.0E-12) {
                yRot = Math.toDegrees(atan2(-relative.x, relative.z)).toFloat()
                xRot = Math.toDegrees(atan2(-relative.y, relative.horizontalDistance())).toFloat()
            }
        }

        if (!level().isClientSide && hasGuidedPropulsion() && movementPhase != GuidedPropulsionPhase.EJECTION && maneuver == null) {
            val clean = deltaMovement
            deltaMovement = GuidedMissileGuidance.spinPerturbation(
                clean,
                guidedInheritedMotion,
                tickCount,
                guided.maxSpeed
            )
            previousFlightWobble = deltaMovement.subtract(clean)
            val relative = deltaMovement.subtract(guidedInheritedMotion)
            yRot = Math.toDegrees(atan2(-relative.x, relative.z)).toFloat()
            xRot = Math.toDegrees(atan2(-relative.y, relative.horizontalDistance())).toFloat()
        }

        commitTickSynchronization()
    }

    override fun deferTickSynchronization(): Boolean = true

    private fun gliding(): Boolean {
        if (guidedPropulsionPhase() == GuidedPropulsionPhase.FUEL_OUT && hasGuidedPropulsion()) {
            val profile = propulsionState?.profile ?: ProjectileProfiles.guidedPropulsion(this)
            if (profile?.hasGlide == true || propulsionState?.burnMode == GuidedPropulsionState.BurnMode.FIXED) {
                return true
            }
        }
        return false
    }

    override fun isNoGravity(): Boolean {
        return physicalTvFlight == null &&
            physicalLaserFlight == null &&
            guidedPropulsionPhase() != GuidedPropulsionPhase.EJECTION &&
            !gliding()
    }

    override fun getGravity(): Float {
        return when {
            physicalTvFlight != null -> 0.008005141f
            physicalLaserFlight != null -> gravityValue
            gliding() -> GLIDE_GRAVITY_PER_TICK
            guidedPropulsionPhase() == GuidedPropulsionPhase.EJECTION -> {
                val profile = propulsionState?.profile
                    ?: ProjectileProfiles.guidedPropulsion(this)
                    ?: GuidedPropulsionProfile.DEFAULT
                profile.ejectionGravityPerTick.toFloat()
            }
            else -> 0f
        }
    }

    private fun applyGuidedPropulsionMagnitude(speed: Double) {
        if (!speed.isFinite() || speed <= 0.0) return
        val inherited = effectiveInheritedMotion()
        val relative = deltaMovement.subtract(inherited)
        val relativeLengthSquared = relative.lengthSqr()
        val fallback = lookAngle
        val direction = if (relativeLengthSquared.isFinite() && relativeLengthSquared > 1.0E-10) {
            relative.normalize()
        } else if (finite(fallback) && fallback.lengthSqr() > 1.0E-10) {
            fallback.normalize()
        } else {
            Vec3(0.0, 0.0, 1.0)
        }
        deltaMovement = direction.scale(speed).add(inherited)
    }

    private fun effectiveInheritedMotion(): Vec3 {
        if (physicalLaserFlight != null || physicalTvFlight != null) {
            return Vec3.ZERO
        }
        if (!level().isClientSide) {
            return inheritedPlatformMotion
        }
        val synchronized = Vec3(
            entityData.get(GUIDED_PROPULSION_INHERITED_X).toDouble(),
            entityData.get(GUIDED_PROPULSION_INHERITED_Y).toDouble(),
            entityData.get(GUIDED_PROPULSION_INHERITED_Z).toDouble()
        )
        return if (finite(synchronized)) synchronized else Vec3.ZERO
    }

    override fun lerpMotion(x: Double, y: Double, z: Double) {
        if (!level().isClientSide || (physicalLaserFlight == null && physicalTvFlight == null)) {
            super.lerpMotion(x, y, z)
        }
    }

    override fun lerpTo(x: Double, y: Double, z: Double, yRot: Float, xRot: Float, steps: Int, teleport: Boolean) {
        if (!level().isClientSide || (physicalLaserFlight == null && physicalTvFlight == null)) {
            super.lerpTo(x, y, z, yRot, xRot, steps, teleport)
        }
    }

    override fun writeSpawnData(buffer: FriendlyByteBuf) {
        super.writeSpawnData(buffer)
        GuidedPhysicalRocketFlight.writeSpawn(physicalLaserFlight, buffer)
        TvPhysicalRocketFlight.writeSpawn(physicalTvFlight, buffer)
    }

    override fun readSpawnData(buffer: FriendlyByteBuf) {
        super.readSpawnData(buffer)
        physicalLaserFlight = GuidedPhysicalRocketFlight.readSpawn(buffer)
        physicalTvFlight = TvPhysicalRocketFlight.readSpawn(buffer)
        require(physicalLaserFlight == null || physicalTvFlight == null)
        if (physicalLaserFlight != null || physicalTvFlight != null) {
            require(!hasPhysicalRocketMotor())
            propulsionInitialized = true
            FlightRoundVisuals.useNativeClientPresentation(uuid)
        }
    }

    override fun isMotorProjectile(): Boolean = true

    override fun isMotorBurning(): Boolean = isGuidedPropulsionThrusting()

    override fun getSound(): SoundEvent {
        return ModSounds.ROCKET_FLY.get()
    }

    override fun getVolume(): Float {
        return 0.4f
    }

    fun setLauncherVehicle(uuid: UUID?) {
        this.launcherVehicleUUID = uuid
    }

    fun setLauncherWeaponGuidanceContext(context: VehicleWeaponGuidanceContext?) {
        this.launcherWeaponGuidanceContext = context
    }

    override fun addAdditionalSaveData(compound: CompoundTag) {
        super.addAdditionalSaveData(compound)
        physicalLaserFlight?.let { compound.put("SbwPhysicalLaserFlight", it.toTag()) }
        physicalTvFlight?.let { compound.put("SbwPhysicalTvFlight", it.toTag()) }
        targetPos?.takeIf { finite(it) }?.let {
            compound.putDouble("LatchedTargetX", it.x)
            compound.putDouble("LatchedTargetY", it.y)
            compound.putDouble("LatchedTargetZ", it.z)
        }
        if (guidedPropulsionEnabled && finite(inheritedPlatformMotion)) {
            propulsionState?.writeTo(compound)
            compound.putDouble("GuidedPropulsionInheritedX", inheritedPlatformMotion.x)
            compound.putDouble("GuidedPropulsionInheritedY", inheritedPlatformMotion.y)
            compound.putDouble("GuidedPropulsionInheritedZ", inheritedPlatformMotion.z)
        }
        launcherVehicleUUID?.let { compound.putUUID("LauncherVehicleUUID", it) }
        launcherWeaponGuidanceContext?.let { context ->
            compound.putUUID("LauncherContextVehicleUUID", context.launcherVehicleUUID)
            context.launcherControllerUUID?.let { compound.putUUID("LauncherControllerUUID", it) }
            compound.putInt("LauncherSeatIndex", context.seatIndex)
            compound.putInt("LauncherWeaponIndex", context.weaponIndex)
            compound.putString("LauncherWeaponName", context.weaponName)
            compound.putBoolean("LauncherHelicopterAtgm", context.helicopterAtgm)
            context.roundId?.let { compound.putString("LauncherRoundId", it.toString()) }
        }
    }

    override fun readAdditionalSaveData(compound: CompoundTag) {
        super.readAdditionalSaveData(compound)
        latchedTopAttack = null
        targetPos = if (listOf("LatchedTargetX", "LatchedTargetY", "LatchedTargetZ").all { compound.contains(it, 6) }) {
            Vec3(
                compound.getDouble("LatchedTargetX"),
                compound.getDouble("LatchedTargetY"),
                compound.getDouble("LatchedTargetZ")
            ).takeIf { finite(it) }
        } else {
            null
        }

        disableGuidedPropulsion()
        if (compound.getBoolean("GuidedPropulsionEnabled") &&
            compound.contains("GuidedPropulsionPhase", 1) &&
            compound.contains("GuidedPropulsionSpeed", 6) &&
            compound.contains("GuidedPropulsionElapsed", 3) &&
            compound.contains("GuidedPropulsionInheritedX", 6) &&
            compound.contains("GuidedPropulsionInheritedY", 6) &&
            compound.contains("GuidedPropulsionInheritedZ", 6)
        ) {
            val state = GuidedPropulsionState.restore(
                compound,
                ProjectileProfiles.guidedPropulsion(this) ?: GuidedPropulsionProfile.DEFAULT
            )
            val inherited = Vec3(
                compound.getDouble("GuidedPropulsionInheritedX"),
                compound.getDouble("GuidedPropulsionInheritedY"),
                compound.getDouble("GuidedPropulsionInheritedZ")
            )
            if (state != null && finite(inherited) && finite(deltaMovement)) {
                propulsionState = state
                inheritedPlatformMotion = inherited
                guidedPropulsionEnabled = true
                entityData.set(GUIDED_PROPULSION_ENABLED, true)
                entityData.set(GUIDED_PROPULSION_PHASE, state.phase.code)
                entityData.set(GUIDED_PROPULSION_SPEED, state.speed.toFloat())
                entityData.set(
                    GUIDED_PROPULSION_TRAIL_ACTIVE,
                    state.phase == GuidedPropulsionPhase.THRUST && state.motorTicks > 0
                )
                entityData.set(GUIDED_PROPULSION_INHERITED_X, inherited.x.toFloat())
                entityData.set(GUIDED_PROPULSION_INHERITED_Y, inherited.y.toFloat())
                entityData.set(GUIDED_PROPULSION_INHERITED_Z, inherited.z.toFloat())
            } else {
                disableGuidedPropulsion()
            }
        }

        physicalLaserFlight = if (compound.contains("SbwPhysicalLaserFlight")) {
            require(
                compound.contains("SbwPhysicalLaserFlight", 10) &&
                    !compound.getBoolean("GuidedPropulsionEnabled") &&
                    !hasPhysicalRocketMotor()
            )
            GuidedPhysicalRocketFlight.fromTag(compound.getCompound("SbwPhysicalLaserFlight"))
        } else {
            null
        }
        if (physicalLaserFlight != null) {
            disableGuidedPropulsion()
            publishPhysicalLaserPhase()
        }

        physicalTvFlight = if (compound.contains("SbwPhysicalTvFlight")) {
            require(
                compound.contains("SbwPhysicalTvFlight", 10) &&
                    physicalLaserFlight == null &&
                    !compound.getBoolean("GuidedPropulsionEnabled") &&
                    !hasPhysicalRocketMotor()
            )
            TvPhysicalRocketFlight.fromTag(compound.getCompound("SbwPhysicalTvFlight"))
        } else {
            null
        }
        if (physicalTvFlight != null) {
            disableGuidedPropulsion()
            publishPhysicalTvPhase()
        }

        launcherVehicleUUID = if (compound.hasUUID("LauncherVehicleUUID")) {
            compound.getUUID("LauncherVehicleUUID")
        } else {
            null
        }

        launcherWeaponGuidanceContext = if (
            compound.contains("LauncherSeatIndex") &&
            compound.contains("LauncherWeaponIndex") &&
            compound.contains("LauncherWeaponName") &&
            compound.contains("LauncherHelicopterAtgm")
        ) {
            runCatching {
                val contextVehicleUuid = if (compound.hasUUID("LauncherContextVehicleUUID")) {
                    compound.getUUID("LauncherContextVehicleUUID")
                } else {
                    launcherVehicleUUID ?: return@runCatching null
                }
                val contextControllerUuid = if (compound.hasUUID("LauncherControllerUUID")) {
                    compound.getUUID("LauncherControllerUUID")
                } else {
                    null
                }
                val helicopterAtgm = compound.getBoolean("LauncherHelicopterAtgm")
                val roundId = compound.getString("LauncherRoundId")
                    .takeIf { it.isNotBlank() && it.length <= 128 }
                    ?.let(ResourceLocation::tryParse)
                if (helicopterAtgm && roundId == null) {
                    return@runCatching null
                }
                val seatIndex = compound.getInt("LauncherSeatIndex")
                val weaponIndex = compound.getInt("LauncherWeaponIndex")
                val weaponName = compound.getString("LauncherWeaponName")
                    .takeIf { it.length <= 128 }
                    ?: return@runCatching null
                VehicleWeaponGuidanceContext(
                    contextVehicleUuid,
                    contextControllerUuid,
                    seatIndex,
                    weaponIndex,
                    weaponName,
                    helicopterAtgm,
                    roundId
                )
            }.getOrNull()
        } else {
            null
        }
    }

    override val maxHealth: Float
        get() = 20f

    override fun getModel() = BedrockModelLoader.WIRE_GUIDE_MISSILE_MODEL

    companion object {
        private const val GLIDE_GRAVITY_PER_TICK = 0.008f
        private const val SIGHT_CHECKED = "SbwSightChecked"
        private val TOP_ATTACK_LOFT_EXT = ResourceLocation("superbwarfare", "top_attack_loft_v1")

        @JvmField
        val TV_FUEL_REMAINING_KG: EntityDataAccessor<Float> = SynchedEntityData.defineId(
            WireGuideMissileEntity::class.java,
            EntityDataSerializers.FLOAT
        )

        @JvmField
        val GUIDED_PROPULSION_ENABLED: EntityDataAccessor<Boolean> = SynchedEntityData.defineId(
            WireGuideMissileEntity::class.java,
            EntityDataSerializers.BOOLEAN
        )

        @JvmField
        val GUIDED_PROPULSION_PHASE: EntityDataAccessor<Byte> = SynchedEntityData.defineId(
            WireGuideMissileEntity::class.java,
            EntityDataSerializers.BYTE
        )

        @JvmField
        val GUIDED_PROPULSION_SPEED: EntityDataAccessor<Float> = SynchedEntityData.defineId(
            WireGuideMissileEntity::class.java,
            EntityDataSerializers.FLOAT
        )

        @JvmField
        val GUIDED_PROPULSION_INHERITED_X: EntityDataAccessor<Float> = SynchedEntityData.defineId(
            WireGuideMissileEntity::class.java,
            EntityDataSerializers.FLOAT
        )

        @JvmField
        val GUIDED_PROPULSION_INHERITED_Y: EntityDataAccessor<Float> = SynchedEntityData.defineId(
            WireGuideMissileEntity::class.java,
            EntityDataSerializers.FLOAT
        )

        @JvmField
        val GUIDED_PROPULSION_INHERITED_Z: EntityDataAccessor<Float> = SynchedEntityData.defineId(
            WireGuideMissileEntity::class.java,
            EntityDataSerializers.FLOAT
        )

        @JvmField
        val GUIDED_PROPULSION_TRAIL_ACTIVE: EntityDataAccessor<Boolean> = SynchedEntityData.defineId(
            WireGuideMissileEntity::class.java,
            EntityDataSerializers.BOOLEAN
        )

        const val MIN_INTERCEPTION_RADIUS = 0.05
        const val INTERCEPTION_RADIUS_FRACTION = 0.25
        const val MAX_INTERCEPTION_RADIUS = 0.2

        @JvmStatic
        fun interceptionRadius(missile: WireGuideMissileEntity): Double {
            val diameter = min(missile.bbWidth.toDouble(), missile.bbHeight.toDouble())
            return if (diameter.isFinite() && diameter > 0.0) {
                max(MIN_INTERCEPTION_RADIUS, min(MAX_INTERCEPTION_RADIUS, diameter * INTERCEPTION_RADIUS_FRACTION))
            } else {
                Double.NaN
            }
        }

        @JvmStatic
        fun preciseInterceptionHitPoint(missile: WireGuideMissileEntity, start: Vec3, end: Vec3): Vec3? {
            if (missile.isRemoved || !finite(start) || !finite(end)) return null
            val radius = interceptionRadius(missile)
            if (!radius.isFinite() || radius <= 0.0) return null

            val box = missile.boundingBox
            val center = Vec3(
                (box.minX + box.maxX) * 0.5,
                (box.minY + box.maxY) * 0.5,
                (box.minZ + box.maxZ) * 0.5
            )
            if (!finite(center)) return null

            val rawShift = if (missile.tickCount > 0) {
                Vec3(missile.x - missile.xo, missile.y - missile.yo, missile.z - missile.zo)
            } else {
                missile.deltaMovement
            }
            val missileShift = if (finite(rawShift) && rawShift.lengthSqr() <= 400.0) rawShift else Vec3.ZERO
            val relStart = start.add(missileShift)

            val dx = end.x - relStart.x
            val dy = end.y - relStart.y
            val dz = end.z - relStart.z
            val a = dx * dx + dy * dy + dz * dz
            val radiusSquared = radius * radius
            if (!a.isFinite() || !radiusSquared.isFinite()) return null
            if (a <= 1.0E-12) {
                return if (relStart.distanceToSqr(center) <= radiusSquared) start else null
            }

            val fx = relStart.x - center.x
            val fy = relStart.y - center.y
            val fz = relStart.z - center.z
            val b = 2.0 * (fx * dx + fy * dy + fz * dz)
            val c = fx * fx + fy * fy + fz * fz - radiusSquared
            val startDistanceSquared = fx * fx + fy * fy + fz * fz
            if (!startDistanceSquared.isFinite()) return null
            if (startDistanceSquared <= radiusSquared) return start

            val discriminant = b * b - 4.0 * a * c
            if (!b.isFinite() || !c.isFinite() || !discriminant.isFinite() || discriminant < 0.0) {
                return null
            }

            val root = sqrt(discriminant.coerceAtLeast(0.0))
            val denominator = 2.0 * a
            var t = (-b - root) / denominator
            if (t < 0.0) {
                t = (-b + root) / denominator
            }
            if (!t.isFinite() || t < -1.0E-9 || t > 1.000000001) return null
            t = t.coerceIn(0.0, 1.0)
            return Vec3(
                start.x + (end.x - start.x) * t,
                start.y + (end.y - start.y) * t,
                start.z + (end.z - start.z) * t
            )
        }

        @JvmStatic
        fun preciseInterceptionHit(missile: WireGuideMissileEntity, start: Vec3, end: Vec3): Boolean {
            return preciseInterceptionHitPoint(missile, start, end) != null
        }

        private fun entityVelocity(entity: VehicleEntity): Vec3 {
            val step = Vec3(entity.x - entity.xo, entity.y - entity.yo, entity.z - entity.zo)
            if (finite(step) && step.lengthSqr() in 1.0E-8..400.0) {
                return step
            }
            val motion = entity.deltaMovement
            return if (finite(motion)) motion else Vec3.ZERO
        }

        internal fun leadInterceptPoint(
            missilePos: Vec3,
            missileVel: Vec3,
            targetPos: Vec3,
            targetVel: Vec3,
            missileSpeed: Double
        ): Vec3 {
            if (!finite(targetVel) || targetVel.lengthSqr() < 1.0E-6) return targetPos
            val rel = targetPos.subtract(missilePos)
            val dist = rel.length()
            if (!dist.isFinite() || dist < 1.0) return targetPos
            val los = rel.scale(1.0 / dist)
            val closing = max(missileVel.subtract(targetVel).dot(los), max(missileSpeed * 0.5, 0.5))
            val tgo = (dist / closing).coerceIn(0.0, 40.0)
            val lead = targetPos.add(targetVel.scale(tgo))
            return if (finite(lead)) lead else targetPos
        }

        private fun saclosAirLeadDirection(
            level: ServerLevel,
            launcher: VehicleEntity,
            missilePos: Vec3,
            missileVel: Vec3,
            rayOrigin: Vec3,
            rayDirection: Vec3,
            missileSpeed: Double
        ): Pair<Vec3, UUID>? {
            if (!finite(rayDirection) || rayDirection.lengthSqr() < 1.0E-12) return null
            val dir = rayDirection.normalize()
            val minCos = cos(Math.toRadians(6.0))
            var bestAircraft: VehicleEntity? = null
            var bestScore = Double.POSITIVE_INFINITY

            AircraftProximityIndex.forEachAirborne(level) { aircraft ->
                if (aircraft === launcher) return@forEachAirborne
                val center = aircraft.boundingBox.center
                val toTarget = center.subtract(rayOrigin)
                val along = toTarget.dot(dir)
                if (along <= 4.0) return@forEachAirborne
                val distSqr = toTarget.lengthSqr()
                if (distSqr <= 1.0E-6) return@forEachAirborne
                if (along / sqrt(distSqr) < minCos) return@forEachAirborne
                val perpSqr = (distSqr - along * along).coerceAtLeast(0.0)
                if (perpSqr > 144.0) return@forEachAirborne
                if (perpSqr < bestScore) {
                    bestScore = perpSqr
                    bestAircraft = aircraft
                }
            }

            val target = bestAircraft ?: return null
            val targetVel = entityVelocity(target)
            if (targetVel.lengthSqr() < 0.0025) return null
            val lead = leadInterceptPoint(
                missilePos,
                missileVel,
                target.boundingBox.center,
                targetVel,
                missileSpeed
            )
            val steering = lead.subtract(missilePos)
            return if (finite(steering) && steering.lengthSqr() >= 1.0E-12) {
                steering to target.uuid
            } else {
                null
            }
        }

        private fun finite(vector: Vec3): Boolean {
            return vector.x.isFinite() &&
                vector.y.isFinite() &&
                vector.z.isFinite() &&
                vector.lengthSqr().isFinite()
        }
    }
}
