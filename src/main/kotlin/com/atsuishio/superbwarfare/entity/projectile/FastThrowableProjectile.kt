package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.Mod.Companion.queueServerWork
import com.atsuishio.superbwarfare.api.aircraft.AircraftProjectileDamage
import com.atsuishio.superbwarfare.api.event.ProjectileHitEvent.HitBlock
import com.atsuishio.superbwarfare.api.event.ProjectileHitEvent.HitEntity
import com.atsuishio.superbwarfare.api.projectile.ActiveProjectileReduction
import com.atsuishio.superbwarfare.api.projectile.BallisticArrival
import com.atsuishio.superbwarfare.api.projectile.BallisticPass
import com.atsuishio.superbwarfare.api.projectile.BallisticSync
import com.atsuishio.superbwarfare.api.projectile.ClientFlightPresentation
import com.atsuishio.superbwarfare.api.projectile.ClientFlownImpact
import com.atsuishio.superbwarfare.api.projectile.ClientImpactClip
import com.atsuishio.superbwarfare.api.projectile.ClientImpactRemoval
import com.atsuishio.superbwarfare.api.projectile.ClientImpactState
import com.atsuishio.superbwarfare.api.projectile.ClientServerClock
import com.atsuishio.superbwarfare.api.projectile.ContactEase
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess
import com.atsuishio.superbwarfare.api.projectile.FarProjectileSimulation
import com.atsuishio.superbwarfare.api.projectile.PairedGunImpact
import com.atsuishio.superbwarfare.api.projectile.PassVelocityReport
import com.atsuishio.superbwarfare.api.projectile.PassedBody
import com.atsuishio.superbwarfare.api.projectile.PhysicalRocketFlight
import com.atsuishio.superbwarfare.api.projectile.PresentationClock
import com.atsuishio.superbwarfare.api.projectile.PresentationIdCodec
import com.atsuishio.superbwarfare.api.projectile.PresentationReport
import com.atsuishio.superbwarfare.api.projectile.PresentedImpact
import com.atsuishio.superbwarfare.api.projectile.PresentedProjectile
import com.atsuishio.superbwarfare.api.projectile.PresentedRound
import com.atsuishio.superbwarfare.api.projectile.ProfiledProjectile
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.ProjectileTerrainPayload
import com.atsuishio.superbwarfare.api.projectile.ProjectileTrailKind
import com.atsuishio.superbwarfare.api.projectile.ProjectileTrailProviders
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile
import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight
import com.atsuishio.superbwarfare.api.projectile.SequencedProjectile
import com.atsuishio.superbwarfare.api.projectile.ServerImpactLookahead
import com.atsuishio.superbwarfare.api.projectile.ServerTickClock
import com.atsuishio.superbwarfare.api.projectile.ServerTimeEstimate
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile
import com.atsuishio.superbwarfare.api.projectile.StallHold
import com.atsuishio.superbwarfare.api.projectile.StallHoldReport
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactContext
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactDamagePolicy
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactPresentationOutcome
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResolver
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResult
import com.atsuishio.superbwarfare.api.projectile.impact.VehicleImpactOutcomes
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals
import com.atsuishio.superbwarfare.client.ClientRenderHandler
import com.atsuishio.superbwarfare.client.MunitionFlightClient
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.diagnostics.EliteVehicleDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.network.NetworkTelemetry
import com.atsuishio.superbwarfare.network.message.receive.ClientMotionSyncMessage
import com.atsuishio.superbwarfare.network.message.receive.ProjectileContactWithdrawnMessage
import com.atsuishio.superbwarfare.network.message.receive.ProjectileImpactPointMessage
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.blast.TntBlast
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents
import com.atsuishio.superbwarfare.tools.MinecraftUtil.postEvent
import com.atsuishio.superbwarfare.tools.sendPacketToTrackingThis
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraftforge.entity.IEntityAdditionalSpawnData
import net.minecraftforge.event.ForgeEventFactory
import net.minecraftforge.network.NetworkHooks
import org.joml.Matrix4d
import org.joml.Vector3d
import java.util.function.Consumer
import kotlin.math.max
import kotlin.math.min

abstract class FastThrowableProjectile : ThrowableItemProjectile,
    CustomSyncMotionEntity,
    IEntityAdditionalSpawnData,
    ExplosiveProjectile,
    ProfiledProjectile,
    SequencedProjectile,
    ProjectileImpactDamagePolicy,
    FarProjectileAccess,
    SmoothedBallisticProjectile,
    PresentedProjectile,
    ClientFlownImpact {

    private var farTntRadius: Double = Double.NaN
    private var farTntRadiusTick: Int = 0
    private var _projectileProfileId: ResourceLocation? = null
    private var _resolvedProjectileProfile: ResolvedProjectileProfile? = null
    private var _projectileShotSequence: Long = 0
    private var _presentationId: ResourceLocation? = null
    private var _projectileDimensions: EntityDimensions? = null
    private var activeImpactResult: ProjectileImpactResult? = null
    private var motionSyncPending: Boolean = false
    private var pendingMotionSyncTick: Int = 0
    private var ballisticStartPosition: Vec3? = null
    private var ballisticStartVelocity: Vec3 = Vec3.ZERO
    private val ballisticCorrection = BallisticSync.Correction()
    private var ballisticSpawned: Boolean = false
    private var physicalRocketFlight: PhysicalRocketFlight? = null
    private var rocketMotorFlight: RocketMotorFlight? = null

    var damageValue: Float = 0f
    var explosionDamageValue: Float = 0f
    var explosionRadiusValue: Float = 0f
    internal var clientTerrainPayload: ProjectileTerrainPayload = ProjectileTerrainPayload.EMPTY
        private set
    var gravityValue: Float = 0.05f
    var lifeValue: Int = 400
    var durability: Int = 50
    var firstHit: Boolean = true

    private var isFastMoving: Boolean = false
    private var motorSoundStarted: Boolean = false
    private var coastSoundStarted: Boolean = false

    var exploded: Boolean = false

    private var stampedPresentationImpact: Vec3? = null
    private val clientImpact = ClientImpactState()
    private var clipShooterId: Int = -1
    private var clipShooterRootId: Int = -1
    private var contactThisStep: Boolean = false
    private var sentPrediction: ServerImpactLookahead.Prediction? = null
    private var passedPrediction: ServerImpactLookahead.Prediction? = null
    private val stallHold = StallHold()
    private var presentation: ClientFlightPresentation? = null
    private var spawnStep: Int = Int.MIN_VALUE
    private var spawnPosition: Vec3? = null
    private var resumePending: Boolean = false

    private val presentedRound = object : PresentedRound {
        override fun position(): Vec3 = this@FastThrowableProjectile.position()

        override fun setPosition(position: Vec3) {
            this@FastThrowableProjectile.setPos(position)
        }

        override var steps: Int
            get() = this@FastThrowableProjectile.tickCount
            set(value) {
                this@FastThrowableProjectile.tickCount = value
            }

        override val removed: Boolean
            get() = this@FastThrowableProjectile.isRemoved

        override fun step() {
            this@FastThrowableProjectile.stepOnce()
        }
    }

    private val passedBody = PassedBody()
    private var passDetail: String? = null
    private var hitPath: String? = null
    private var lastStepGameTime: Long = Long.MIN_VALUE

    constructor(pEntityType: EntityType<out ThrowableItemProjectile>, pLevel: Level) : super(pEntityType, pLevel)

    constructor(
        pEntityType: EntityType<out ThrowableItemProjectile>,
        pX: Double,
        pY: Double,
        pZ: Double,
        pLevel: Level
    ) : super(pEntityType, pX, pY, pZ, pLevel)

    constructor(pEntityType: EntityType<out ThrowableItemProjectile>, pShooter: Entity?, pLevel: Level) : super(
        pEntityType,
        pLevel
    ) {
        this.owner = pShooter
        if (pShooter != null) {
            this.setPos(pShooter.x, pShooter.eyeY - 0.1, pShooter.z)
        }
    }

    internal fun farQueryRadiusChanged() {
        this.farTntRadius = Double.NaN
    }

    override fun farProjectileExplosionRadius(): Double {
        if (farTntRadius.isNaN() || tickCount - farTntRadiusTick >= 200) {
            farTntRadius = TntBlast.farQueryRadius(this)
            farTntRadiusTick = tickCount
        }
        return max(explosionRadiusValue.toDouble(), farTntRadius)
    }

    override fun farProjectileLifetimeTicks(): Int {
        return getLife().coerceIn(0, 2399) + 1
    }

    override fun farProjectileTerminatesNextTick(currentAge: Int): Boolean {
        return currentAge >= getLife()
    }

    fun hasPhysicalRocketMotor(): Boolean {
        return physicalRocketFlight != null
    }

    fun initializePhysicalRocketFlight(
        configuration: PhysicalRocketFlight.Configuration,
        sampledRelativeAxis: Vec3
    ) {
        require(!level().isClientSide && (this is SmallRocketEntity || this is MediumRocketEntity))
        require(physicalRocketFlight == null) { "Physical rocket motor already initialized" }
        physicalRocketFlight = PhysicalRocketFlight.start(configuration, sampledRelativeAxis)
    }

    fun rocketMotorFlight(): RocketMotorFlight? {
        return rocketMotorFlight
    }

    fun initializeRocketMotorFlight(flight: RocketMotorFlight) {
        require(!level().isClientSide && (this is SmallRocketEntity || this is MediumRocketEntity))
        require(rocketMotorFlight == null && physicalRocketFlight == null) { "Rocket motor already initialized" }
        rocketMotorFlight = flight
        gravityValue = 0f
    }

    fun rocketFlightSeconds(partialTick: Float): Double {
        val steps = if (presentedOnClient()) presentedSteps(partialTick) else tickCount.toDouble() + partialTick
        return steps * 0.05
    }

    private fun presentedOnClient(): Boolean {
        return level().isClientSide && ballisticSpawned && smoothsBallisticFlight()
    }

    private fun presentedSteps(partialTick: Float): Double {
        val presented = clientPresentedSteps(partialTick)
        check(!presented.isNaN()) { "Client-flown round $stringUUID has no presentation" }
        return presented
    }

    private fun drawnSteps(): Double {
        return if (presentedOnClient()) presentedSteps(1.0f) else tickCount.toDouble()
    }

    fun setSyncedTick(value: Int) {
        this.tickCount = value
    }

    override fun readAdditionalSaveData(compound: CompoundTag) {
        super.readAdditionalSaveData(compound)
        if (compound.contains("Damage")) {
            this.damageValue = compound.getFloat("Damage")
        }
        if (compound.contains("ExplosionDamage")) {
            this.explosionDamageValue = compound.getFloat("ExplosionDamage")
        }
        if (compound.contains("Radius")) {
            this.explosionRadiusValue = compound.getFloat("Radius")
        }
        if (compound.contains("Durability")) {
            this.durability = compound.getInt("Durability")
        }
        if (compound.contains("Life")) {
            this.lifeValue = compound.getInt("Life")
        }
        if (compound.contains("Gravity")) {
            this.gravityValue = compound.getFloat("Gravity")
        }
        if (compound.contains("FirstHit")) {
            this.firstHit = compound.getBoolean("FirstHit")
        }
        if (compound.contains("Exploded")) {
            this.exploded = compound.getBoolean("Exploded")
        }
        if (compound.contains("SbwProjectileAge")) {
            this.tickCount = compound.getInt("SbwProjectileAge").coerceAtLeast(0)
        }

        ProjectileProfiles.readAdditionalSaveData(this, compound)
        this._presentationId = PresentationIdCodec.read(compound)
        this.physicalRocketFlight = if (compound.contains("SbwPhysicalRocketFlight")) {
            require(this is SmallRocketEntity || this is MediumRocketEntity)
            require(compound.contains("SbwPhysicalRocketFlight", 10))
            PhysicalRocketFlight.fromTag(compound.getCompound("SbwPhysicalRocketFlight"))
        } else {
            null
        }
        this.rocketMotorFlight = if (compound.contains("SbwRocketMotorFlight", 10)) {
            require(this is SmallRocketEntity || this is MediumRocketEntity)
            RocketMotorFlight.fromTag(compound.getCompound("SbwRocketMotorFlight"))
        } else {
            null
        }
    }

    override fun addAdditionalSaveData(compound: CompoundTag) {
        super.addAdditionalSaveData(compound)

        if (this.damageValue > 0) {
            compound.putFloat("Damage", this.damageValue)
        }
        if (this.explosionDamageValue > 0) {
            compound.putFloat("ExplosionDamage", this.explosionDamageValue)
        }
        if (this.explosionRadiusValue > 0) {
            compound.putFloat("Radius", this.explosionRadiusValue)
        }
        if (this.durability > 0) {
            compound.putInt("Durability", this.durability)
        }
        if (this.lifeValue > 0) {
            compound.putInt("Life", this.lifeValue)
        }
        compound.putFloat("Gravity", this.gravityValue)
        compound.putBoolean("FirstHit", this.firstHit)
        compound.putBoolean("Exploded", this.exploded)
        compound.putInt("SbwProjectileAge", this.tickCount.coerceAtLeast(0))
        ProjectileProfiles.writeAdditionalSaveData(this, compound)
        PresentationIdCodec.write(this._presentationId, compound)
        physicalRocketFlight?.let { compound.put("SbwPhysicalRocketFlight", it.toTag()) }
        rocketMotorFlight?.let { compound.put("SbwRocketMotorFlight", it.toTag()) }
    }

    override fun getPresentationId(): ResourceLocation? = _presentationId

    override fun setPresentationId(id: ResourceLocation?) {
        _presentationId = id
    }

    override fun getProjectileProfileId(): ResourceLocation? = _projectileProfileId

    override fun getResolvedProjectileProfile(): ResolvedProjectileProfile? = _resolvedProjectileProfile

    override fun getProjectileShotSequence(): Long = _projectileShotSequence

    override fun setProjectileShotSequence(sequence: Long) {
        _projectileShotSequence = sequence.coerceAtLeast(0L)
    }

    override fun setProjectileProfileId(id: ResourceLocation?) {
        applyProjectileProfile(id, ProjectileProfiles.resolve(id))
    }

    override fun copyProjectileProfileFrom(source: ProfiledProjectile) {
        applyProjectileProfile(source.getProjectileProfileId(), source.getResolvedProjectileProfile())
        setProjectileShotSequence((source as? SequencedProjectile)?.getProjectileShotSequence() ?: 0L)
    }

    private fun applyProjectileProfile(id: ResourceLocation?, profile: ResolvedProjectileProfile?) {
        _projectileProfileId = id
        _resolvedProjectileProfile = profile
        _projectileDimensions = profile?.collision?.let { EntityDimensions.fixed(it.width, it.height) }
        refreshDimensions()
    }

    override fun getDimensions(pPose: Pose): EntityDimensions {
        return _projectileDimensions ?: super.getDimensions(pPose)
    }

    private fun clientPresentation(): ClientFlightPresentation? {
        presentation?.let { return it }
        if (!level().isClientSide || !ballisticSpawned || !smoothsBallisticFlight()) {
            return null
        }
        val pos = checkNotNull(spawnPosition) {
            "Client-flown round $stringUUID has spawn data but no spawn position"
        }
        return ClientFlightPresentation(spawnStep, pos).also { presentation = it }
    }

    private fun requirePresentation(what: String): ClientFlightPresentation {
        return checkNotNull(clientPresentation()) {
            "$what for ${EntityType.getKey(type)} $stringUUID, which this client does not fly"
        }
    }

    private fun presentationLabel(): String {
        return "${EntityType.getKey(type)} $stringUUID (client step $tickCount)"
    }

    override fun remove(reason: RemovalReason) {
        if (PairedGunImpact.deferRemoval(this, reason)) return

        if (level().isClientSide &&
            smoothsBallisticFlight() &&
            !FarProjectileSimulation.isBelowBedrock(this) &&
            (reason == RemovalReason.DISCARDED || reason == RemovalReason.KILLED)
        ) {
            clientImpact.noteLinger(ClientServerClock.getLatest())
            return
        }

        if (!level().isClientSide && !PairedGunImpact.isAdditional(this)) {
            FlightRoundVisuals.end(this, stampedPresentationImpact)
            val impact = stampedPresentationImpact
            if (impact != null && !isRemoved && smoothsBallisticFlight()) {
                sendPacketToTrackingThis(
                    ProjectileImpactPointMessage(id, impact.x, impact.y, impact.z, tickCount, true)
                )
            }
        }
        super.remove(reason)
    }

    private fun clientContact(from: Vec3, to: Vec3): ClientImpactClip.Contact? {
        val level = level()
        val shooterId = clipShooterId
        val shooterRootId = clipShooterRootId
        val bodiesPass = bodiesPassOnStep(tickCount)
        val passed = passedBody.excludedOn(tickCount)
        return ClientImpactClip.clipStep(
            level,
            this,
            from,
            to,
            { it -> it.id == shooterId || (shooterRootId >= 0 && it.rootVehicle.id == shooterRootId) || it.id == passed },
            { context -> level.clip(context) },
            ClientImpactClip.BodyTest.SHELL,
            null,
            { entity, point, direction -> bodiesPass || contactPasses(entity, point, direction) },
            0
        )
    }

    protected open fun passVelocityFactor(entity: Entity, stepStart: Vec3, velocity: Vec3): Double {
        return 1.0
    }

    override fun passedBodyExcludedOn(step: Int): Int {
        return passedBody.excludedOn(step)
    }

    override fun canHitEntity(target: Entity): Boolean {
        return target.id != passedBody.excludedOn(tickCount) && super.canHitEntity(target)
    }

    override fun contactPassVelocityFactor(body: Entity, point: Vec3, stepStart: Vec3, velocity: Vec3): Double {
        if (endsFlightAt(body)) return 1.0
        if (body.rootVehicle is VehicleEntity && VehicleImpactOutcomes.predict(this, body, point, velocity) != null) {
            return 1.0
        }
        val factor = passVelocityFactor(body, stepStart, velocity)
        require(!factor.isInfinite() && !factor.isNaN() && factor > 0.0) {
            "${EntityType.getKey(type)} pass velocity factor $factor on ${EntityType.getKey(body.type)}"
        }
        return factor
    }

    open fun endsFlightAt(entity: Entity): Boolean = true

    private fun contactPasses(entity: Entity, point: Vec3, direction: Vec3): Boolean {
        if (!endsFlightAt(entity)) return true
        if (entity.rootVehicle !is VehicleEntity) return false

        val answer = VehicleImpactOutcomes.predict(this, entity, point, direction)
        if (answer != null) {
            return !answer
        }
        if (!level().isClientSide && VehicleImpactOutcomes.externallyResolved(owner, this, entity, point)) {
            VehicleImpactOutcomes.reportMissingPredictor(entity, this)
        }
        return false
    }

    override fun acceptPredictedContact(step: Int, point: Vec3) {
        check(level().isClientSide) { "Predicted contacts are presented on the client" }
        if (isRemoved || clientImpact.stopped || clientImpact.pending) return

        if (tickCount >= step) {
            clientImpact.stop(point, false, step, true)
            clientImpact.noteLinger(ClientServerClock.getLatest())
            ballisticCorrection.clear()
            clientPresentation()?.stopOnTakenStep(presentedRound, step, point)
        } else {
            clientImpact.predict(step, point)
        }
    }

    override fun withdrawPredictedContact(step: Int) {
        check(level().isClientSide) { "Predicted contacts are presented on the client" }
        if (isRemoved) return
        if (clientImpact.withdraw(step)) {
            resumePending = true
        }
    }

    private fun predictContactAhead() {
        val level = level() as? ServerLevel ?: return
        if (isRemoved || !smoothsBallisticFlight()) return
        if (!ServerTickClock.hasTrackers(level, this)) return

        val owner = this.owner
        val prediction = ServerImpactLookahead.predict(
            level,
            this,
            this,
            owner?.id ?: -1,
            owner?.rootVehicle?.id ?: -1,
            { context -> level.clip(context) },
            ClientImpactClip.BodyTest.SHELL,
            ::contactPasses
        )
        val sent = sentPrediction
        if (prediction == null) {
            if (sent != null) {
                withdrawPrediction(sent, "no contact on the path any more (target moved, block gone)")
            }
            return
        }

        val point = prediction.point
        if (sent != null) {
            if (prediction.step == sent.step && sent.point.distanceToSqr(point) < 1.0E-4) {
                return
            }
            if (prediction.step != sent.step) {
                withdrawPrediction(
                    sent,
                    if (prediction.step > sent.step) "the contact moved to a later step" else "the contact moved to an earlier step"
                )
            }
        }
        sentPrediction = prediction
        sendPacketToTrackingThis(ProjectileImpactPointMessage(id, point.x, point.y, point.z, prediction.step, false))
    }

    private fun withdrawPrediction(sent: ServerImpactLookahead.Prediction, cause: String) {
        sentPrediction = null
        ServerImpactLookahead.reportWithdrawn(cause)
        sendPacketToTrackingThis(ProjectileContactWithdrawnMessage(id, sent.step))
        NetworkTelemetry.recordSystemWork("projectile.motion_correction")
        sendPacketToTrackingThis(ClientMotionSyncMessage.ballistic(this))
    }

    private fun notePassedPrediction() {
        val sent = sentPrediction ?: return
        if (!isRemoved && sent.step <= tickCount) {
            sentPrediction = null
            passedPrediction = sent
        }
    }

    override fun clientPresentedSteps(): Double {
        return clientPresentation()?.clock?.presented ?: Double.NaN
    }

    override fun clientPresentedSteps(partialTick: Float): Double {
        return clientPresentation()?.presentedAt(partialTick) ?: Double.NaN
    }

    private fun presentationClock(): PresentationClock? {
        return clientPresentation()?.clock
    }

    override fun clientImpactPoint(): Vec3? = PresentedImpact.point(clientImpact, presentationClock())

    override fun clientImpactConfirmed(): Boolean = PresentedImpact.confirmed(clientImpact, presentationClock())

    override fun clientImpactPending(): Boolean = PresentedImpact.pending(clientImpact, presentationClock())

    override fun clientImpactPendingStep(): Int = PresentedImpact.pendingStep(clientImpact, presentationClock())

    override fun clientImpactPendingAt(): Double = PresentedImpact.pendingAt(clientImpact, presentationClock())

    override fun clientImpactAt(): Double = PresentedImpact.impactAt(clientImpact, presentationClock())

    override fun clientStallHeld(): Boolean = PresentedImpact.stallHeld(clientImpact, presentationClock(), isRemoved)

    override fun clientFinalImpactKnown(): Boolean = clientImpact.confirmed || clientImpact.pending

    override fun clientShooterId(): Int? = clipShooterId.takeIf { it >= 0 }

    override fun clientContactStop(): ContactEase.Stop? = clientImpact.easeStop()

    override fun clientServerStep(): Int? = stallHold.serverStep(System.nanoTime())

    override fun clientShooterRootVehicleId(): Int? = clipShooterRootId.takeIf { it >= 0 }

    override fun acceptImpactPoint(point: Vec3) {
        acceptImpactPoint(point, tickCount)
    }

    override fun acceptImpactPoint(point: Vec3, step: Int) {
        check(level().isClientSide) { "Impact points are presented on the client" }
        if (isRemoved) return

        if (tickCount >= step) {
            clientImpact.confirm(point)
            clientImpact.noteLinger(ClientServerClock.getLatest())
            ballisticCorrection.clear()
            clientPresentation()?.stopOnTakenStep(presentedRound, step, point)
        } else {
            if (clientImpact.point != null) {
                clientPresentation()?.clock?.clearContact()
            }
            clientImpact.confirmLater(point, step)
        }
    }

    override fun clientRebaseFlight(step: Int, position: Vec3, velocity: Vec3) {
        check(level().isClientSide) { "Client-flown rounds are rebased on the client" }
        val presentation = clientPresentation() ?: return
        ballisticCorrection.clear()
        tickCount = step
        presentation.rebase(presentedRound, step, position)
        xo = position.x
        yo = position.y
        zo = position.z
        xOld = position.x
        yOld = position.y
        zOld = position.z
        deltaMovement = velocity
    }

    override fun clientFarFlightPaused(paused: Boolean) {
        check(level().isClientSide) { "Far-flight pauses are presented on the client" }
        clientPresentation()?.serverPaused = paused
    }

    override fun clientFarFlightPaused(): Boolean {
        check(level().isClientSide) { "Far-flight pauses are presented on the client" }
        return clientPresentation() != null &&
            PresentedImpact.farFlightPaused(clientImpact, requirePresentation("Far-flight pause state"), isRemoved)
    }

    override fun tick() {
        if (level().isClientSide && clientImpact.lingering) {
            val serverPaused = clientPresentation()?.serverPaused == true
            when (clientImpact.lingerCheck(
                ClientServerClock.getLatest(),
                100,
                serverPaused,
                ClientImpactRemoval.removalDeferred(this),
                600L
            )) {
                ClientImpactState.LingerCheck.LOST -> {
                    ClientImpactRemoval.removeLost(this)
                    return
                }
                ClientImpactState.LingerCheck.HELD_LONG -> ClientImpactRemoval.heldLong(this)
                ClientImpactState.LingerCheck.WAITING -> Unit
            }
        }

        val presentation = clientPresentation()
        if (presentation == null) {
            stepOnce()
        } else {
            val now = System.nanoTime()
            val rate = ServerTimeEstimate.rate()
            val newest = stallHold.serverStep(now)
            val serverStepAt = ServerTimeEstimate.serverTime()?.let { stallHold.serverStepAt(it, now) }
            presentation.stopAhead = clientImpact.stopAhead()
            presentation.tick(
                presentedRound,
                serverStepAt,
                newest,
                rate,
                clientImpact.pendingFinalStep,
                ::presentationLabel
            )
            StallHoldReport.presented(rate)
            if (presentation.clock.held && !presentation.serverPaused) {
                StallHoldReport.holding(id, presentation.clock.presented - (newest ?: tickCount).toDouble(), now)
            }
        }
    }

    protected open fun afterClientFlightStep() {
    }

    private fun stepOnce() {
        if (FarProjectileSimulation.isBelowBedrock(this)) {
            discard()
            return
        }

        val stepStart = position()
        val stepVelocity = deltaMovement
        if (!level().isClientSide) {
            FlightRoundVisuals.beginStep(this)
            contactThisStep = false
            passDetail = null
        }

        motionSyncPending = false
        ballisticStartPosition = null
        if (!level().isClientSide && smoothsBallisticFlight()) {
            ballisticStartPosition = position()
            ballisticStartVelocity = deltaMovement
        }

        EliteVehicleDiagnostics.projectile(this)
        val restingVelocity = if (level().isClientSide && clientImpact.stopped) deltaMovement else null
        val restingXRot = xRot
        val restingYRot = yRot
        if (restingVelocity != null) {
            deltaMovement = Vec3.ZERO
        }

        super.tick()

        if (restingVelocity != null) {
            deltaMovement = restingVelocity
            xRot = restingXRot
            yRot = restingYRot
        }

        if (isRemoved) return
        if (FarProjectileSimulation.isBelowBedrock(this)) {
            discard()
            return
        }

        if (level().isClientSide) {
            val fastMoving = isFastMoving()
            if (isMotorProjectile()) {
                val burning = isMotorBurning()
                if (!motorSoundStarted && burning && fastMoving) {
                    motorSoundStarted = true
                    playFlySound.accept(this)
                } else if (!coastSoundStarted && motorSoundStarted && !burning && fastMoving) {
                    coastSoundStarted = true
                    playCoastSound.accept(this)
                }
            } else if (!isFastMoving && fastMoving) {
                playFlySound.accept(this)
            }
            if (fastMoving) {
                playNearFlySound.accept(this)
            }
            isFastMoving = fastMoving
        } else {
            isFastMoving = isFastMoving()
        }

        val friction = if (isInWater) 0.8f else 0.99f
        val vanillaMotion = deltaMovement
        val vanillaGravity = gravity.toDouble()
        val configuredGravity = gravity.toDouble()
        deltaMovement = NominalProjectileMotion.finiteThrowableStep(vanillaMotion, vanillaGravity, friction, configuredGravity)
            ?: NominalProjectileMotion.afterVanillaThrowableStep(vanillaMotion, vanillaGravity, friction, configuredGravity)

        if (!level().isClientSide && !isRemoved) {
            physicalRocketFlight?.let { flight ->
                deltaMovement = flight.advance(deltaMovement)
            }
        }
        if (!isRemoved) {
            rocketMotorFlight?.let { flight ->
                deltaMovement = flight.step(tickCount, deltaMovement)
            }
        }

        if (level().isClientSide && !isRemoved) {
            val pendingFinalStep = clientImpact.pendingFinalStep
            val dueFinal = clientImpact.takeDueFinal(tickCount)
            if (dueFinal != null) {
                clientImpact.noteLinger(ClientServerClock.getLatest())
                ballisticCorrection.clear()
                clientPresentation()?.clock?.let { clock ->
                    val touched = if (pendingFinalStep == tickCount) position() else dueFinal
                    clock.contact(pendingFinalStep, dueFinal, touched)
                }
            }

            val stoppedAt = clientImpact.point
            if (stoppedAt != null) {
                setPos(stoppedAt)
            } else {
                ballisticCorrection.next()?.let { corr ->
                    setPos(x + corr.x, y + corr.y, z + corr.z)
                }

                if (ballisticSpawned && smoothsBallisticFlight()) {
                    val touched = clientContact(stepStart, position())
                    val contact = touched?.takeUnless { it.passes }
                    if (touched != null && touched.passes) {
                        val factor = contactPassVelocityFactor(touched.entity!!, touched.point, stepStart, stepVelocity)
                        if (factor != 1.0) {
                            val pass = BallisticPass.after(this, stepStart, stepVelocity, factor, tickCount)
                            val blend = position().subtract(stepStart.add(stepVelocity))
                            setPos(pass.end.add(blend))
                            deltaMovement = pass.velocity
                            passedBody.passed(touched.entity!!.id, tickCount)
                        }
                    }

                    val predicted = clientImpact.predictedFor(tickCount)
                    val stopAt = clientImpact.nearer(stepStart, contact?.point, predicted)
                    if (stopAt != null) {
                        val own = contact != null && stopAt === contact.point
                        val hitEntity = own && contact?.entity != null
                        val fromPrediction = stopAt === predicted
                        val hitEntityId = if (own) contact?.entity?.id ?: -1 else -1
                        clientImpact.stop(stopAt, hitEntity, tickCount, fromPrediction, hitEntityId, predicted != null)
                        clientImpact.noteLinger(ClientServerClock.getLatest())
                        ballisticCorrection.clear()
                        clientPresentation()?.clock?.contact(tickCount, stopAt, position())
                        setPos(stopAt)
                    }
                }
            }
            afterClientFlightStep()
        }

        if (!level().isClientSide) {
            lastStepGameTime = level().gameTime
            notePassedPrediction()
        }

        if (!isRemoved && FarProjectileSimulation.isBelowBedrock(this)) {
            discard()
            return
        }

        if (!isRemoved) {
            if (deferTickSynchronization()) {
                pendingMotionSyncTick = tickCount
                motionSyncPending = true
            } else {
                syncMotion()
            }
        }

        val effectiveLife = if (farProjectileUsesBulletTtl()) {
            min(getLife(), ActiveProjectileReduction.effectiveBulletTtlTicks(level()))
        } else {
            getLife()
        }
        if (level() is ServerLevel && tickCount > effectiveLife && (!FarProjectileSimulation.ignoresNativeExpiry(this) || farProjectileUsesBulletTtl())) {
            expireAtLifeEnd()
        }

        predictContactAhead()
        if (!level().isClientSide) {
            FlightRoundVisuals.endStep(this)
        }
    }

    protected open fun detonatesOnExpiry(): Boolean = true

    internal fun expireAtLifeEnd() {
        if (FarProjectileSimulation.isBelowBedrock(this)) {
            discard()
            return
        }
        if (explosionRadiusValue > 0f && detonatesOnExpiry()) {
            causeExplode(position())
        }
        discard()
    }

    override fun updateRotation() {
        val vec3 = this.deltaMovement
        val d0 = vec3.horizontalDistance()
        this.xRot = lerpRotation(
            this.xRotO,
            -(Mth.atan2(vec3.y, d0) * (180f / Math.PI.toFloat()).toDouble()).toFloat()
        )
        this.yRot = lerpRotation(
            this.yRotO,
            -(Mth.atan2(vec3.x, vec3.z) * (180f / Math.PI.toFloat()).toDouble()).toFloat()
        )
    }

    fun impactFromCarrier(result: EntityHitResult) {
        if (!level().isClientSide && !isRemoved) {
            onHit(result)
        }
    }

    override fun onHit(result: HitResult) {
        if (result.type != HitResult.Type.MISS && FarProjectileSimulation.isBelowBedrock(level(), result.location.y)) {
            discard()
            return
        }

        PairedGunImpact.contactStarted(this, result)
        if (result is BlockHitResult && result.type == HitResult.Type.BLOCK) {
            ProjectileCollisionQueries.noteBlockContact(level(), result)
        }
        if (!level().isClientSide && result.type != HitResult.Type.MISS) {
            contactThisStep = true
        }

        val struck = (result as? EntityHitResult)?.entity
        val vehicle = struck?.takeIf { it.rootVehicle is VehicleEntity }
        val predicted = if (!level().isClientSide && vehicle != null) {
            VehicleImpactOutcomes.predict(this, vehicle, (result as EntityHitResult).location, deltaMovement)
        } else {
            null
        }
        val velocityBefore = deltaMovement
        val modeledFactor = if (level().isClientSide || !smoothsBallisticFlight()) {
            Double.NaN
        } else if (result is EntityHitResult) {
            contactPassVelocityFactor(result.entity, result.location, position(), velocityBefore)
        } else {
            1.0
        }

        val previous = stampedPresentationImpact
        stampedPresentationImpact = result.location
        hitPath = null
        try {
            val pair = PairedGunImpact.prepare(this, result)
            if (pair == null) {
                onHitResolved(result)
            } else {
                PairedGunImpact.resolve(
                    pair,
                    result,
                    { it ->
                        if (!ForgeEventFactory.onProjectileImpact(it, result)) {
                            (it as FastThrowableProjectile).onHitResolved(result)
                        }
                    },
                    { it -> readAdditionalSaveData(it) }
                )
            }
        } finally {
            stampedPresentationImpact = previous
        }

        if (!level().isClientSide && result is EntityHitResult && !isRemoved && deltaMovement.lengthSqr() < velocityBefore.lengthSqr()) {
            passedBody.passed(result.entity.id, tickCount)
        }
        if (!modeledFactor.isNaN() && !isRemoved && result.type != HitResult.Type.MISS) {
            PassVelocityReport.check(this, result, velocityBefore, modeledFactor, deltaMovement)
        }

        if (level().isClientSide || result !is EntityHitResult) return
        if (vehicle != null) {
            VehicleImpactOutcomes.checkOutcome(this, vehicle, result.location, predicted, isRemoved)
        }
        if (!isRemoved) {
            val entityKey = EntityType.getKey(result.entity.type)
            val predictorText = if (vehicle != null) {
                val word = when (predicted) {
                    null -> "nothing"
                    true -> "ends"
                    false -> "passes"
                }
                " (vehicle predictor said $word)"
            } else {
                ""
            }
            val recordedPath = hitPath ?: "no recorded hit path"
            passDetail = "$entityKey$predictorText via $recordedPath; family rule endsFlightAt = ${endsFlightAt(result.entity)}"
        }
    }

    private fun onHitResolved(result: HitResult) {
        if (result.type == HitResult.Type.MISS) return
        if (level().isClientSide) {
            super.onHit(result)
            return
        }

        val cancelled = when (result) {
            is EntityHitResult -> postEvent(HitEntity(owner, this, result.entity, result.location))
            is BlockHitResult -> postEvent(
                HitBlock(
                    result.blockPos,
                    level().getBlockState(result.blockPos),
                    result.direction,
                    owner,
                    this,
                    result.location
                )
            )
            else -> false
        }
        if (cancelled) {
            hitPath = "a legacy HitEntity / HitBlock event listener cancelled the hit"
            return
        }

        val context = when (result) {
            is EntityHitResult -> ProjectileImpactContext.entity(
                owner,
                this,
                result.entity,
                result.location,
                ModDamageTypes.causeProjectileHitDamage(level().registryAccess(), this, owner)
            )
            is BlockHitResult -> ProjectileImpactContext.block(
                owner,
                this,
                result.location,
                result.blockPos,
                level().getBlockState(result.blockPos),
                result.direction
            )
            else -> null
        }
        val resolution = context?.let { ProjectileImpactResolver.resolve(it) } ?: ProjectileImpactResult.defaultResult()
        hitPath = "impact resolver: ${resolution.disposition}, ${resolution.presentationOutcome}${
            if (resolution.continuesDefaultPipeline()) ", then the family's own hit code" else ""
        }"

        if (!resolution.continuesDefaultPipeline()) {
            if (resolution.consumesProjectile()) {
                if (resolution.presentationOutcome != ProjectileImpactPresentationOutcome.RICOCHET) {
                    detonateResolvedImpact(result.location, resolution)
                }
                discard()
            }
            return
        }

        resolution.residualDamage?.let { damageValue = it }
        resolution.residualExplosionDamage?.let { explosionDamageValue = it }
        resolution.residualExplosionRadius?.let { explosionRadiusValue = it }

        activeImpactResult = resolution
        try {
            super.onHit(result)
        } finally {
            activeImpactResult = null
        }
    }

    open fun destroyBlock(blockHitResult: BlockHitResult) {
        val resultPos = blockHitResult.blockPos
        val hardness = this.level().getBlockState(resultPos).block.defaultDestroyTime()
        if (hardness != -1f) {
            if (ExplosionConfig.explosionsBreakBlocks()) {
                if (firstHit) {
                    causeExplode(blockHitResult.getLocation())
                    firstHit = false
                    queueServerWork(3) { this.discard() }
                }
                if (ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get() && !ProjectileProfiles.suppressesVehicleBlockDamage(this)) {
                    this.level().destroyBlock(resultPos, true)
                }
            }
        } else {
            causeExplode(blockHitResult.getLocation())
            this.discard()
        }
        if (!ExplosionConfig.explosionsBreakBlocks()) {
            causeExplode(blockHitResult.getLocation())
            this.discard()
        }
    }

    protected fun blockPenetrationResistance(result: BlockHitResult): Double? {
        if (!ExplosionConfig.explosionsBreakBlocks()) {
            destroyBlock(result)
            return null
        }

        val level = level()
        val pos = result.blockPos
        val blockState = level.getBlockState(pos)
        val hardness = blockState.block.defaultDestroyTime()
        val resistance = 0.95 - (hardness / 100f).coerceIn(0f, 1f)

        if (blockState.canOcclude() || blockState.soundType === SoundType.GLASS) {
            durability -= 5 + hardness.toInt()
        }
        if (blockState.soundType === SoundType.STONE) {
            durability -= 5
        }
        if (blockState.soundType === SoundType.METAL ||
            blockState.soundType === SoundType.COPPER ||
            blockState.soundType === SoundType.NETHERITE_BLOCK
        ) {
            durability -= 25
        }

        if (hardness <= durability && hardness != -1f && !ProjectileProfiles.suppressesVehicleBlockDamage(this)) {
            level.destroyBlock(pos, true)
        }

        return if (hardness != -1f && hardness <= durability && durability > 0) {
            resistance
        } else {
            causeExplode(pos.center)
            discard()
            null
        }
    }

    private fun detonateResolvedImpact(location: Vec3, resolution: ProjectileImpactResult) {
        if (!exploded && TntBlast.active(this)) {
            exploded = true
            activeImpactResult = resolution
            try {
                buildExplosion(location).explode()
            } finally {
                activeImpactResult = null
            }
        }
    }

    protected fun <T : FastThrowableProjectile> inheritPenetrationState(
        target: T,
        resistance: Double,
        configureSubtype: T.() -> Unit
    ): T {
        target.owner = owner
        target.durability = durability
        target.configureSubtype()
        target.setGravity(gravityValue)
        target.setLife(lifeValue - tickCount)
        target.setDamage((damageValue.toDouble() * resistance).toFloat())
        target.setExplosionDamage((explosionDamageValue.toDouble() * resistance).toFloat())
        target.setExplosionRadius((explosionRadiusValue.toDouble() * resistance).toFloat())
        ProjectileProfiles.copy(this, target)
        TntEquivalents.copy(this, target)
        return target
    }

    open fun buildExplosion(vec3: Vec3): CustomExplosion.Builder {
        val resolvedExplosionDamage = activeImpactResult?.residualExplosionDamage ?: explosionDamageValue
        val resolvedExplosionRadius = activeImpactResult?.residualExplosionRadius ?: explosionRadiusValue
        return CustomExplosion.Builder(this)
            .attacker(this.owner)
            .damage(resolvedExplosionDamage)
            .radius(resolvedExplosionRadius)
            .position(vec3)
            .withParticleType(explosionParticleType(resolvedExplosionRadius))
            .emitFx(shouldEmitDefaultImpactFx())
            .tntEquivalent(TntEquivalents.resolve(this))
    }

    open fun causeExplode(vec3: Vec3) {
        if (FarProjectileSimulation.isBelowBedrock(level(), vec3.y) || FarProjectileSimulation.isBelowBedrock(this)) {
            discard()
            return
        }

        if (!exploded) {
            exploded = true
            if (activeImpactResult == null || !activeImpactResult!!.suppressesDefaultExplosion() || TntBlast.active(this)) {
                buildExplosion(vec3).explode()
            }
        }

        if (discardAfterExplode()) {
            this.discard()
        }
    }

    protected fun shouldEmitDefaultImpactFx(): Boolean {
        return !PairedGunImpact.isAdditional(this) &&
            (activeImpactResult == null || !activeImpactResult!!.suppressesDefaultVisuals())
    }

    override fun suppressesNativeVehicleModuleDamage(): Boolean {
        return activeImpactResult != null && activeImpactResult!!.suppressesNativeModuleDamage()
    }

    open fun explosionParticleType(radius: Float): ParticleTool.ParticleType {
        return if (radius < 2.0) {
            ParticleTool.ParticleType.MINI
        } else if (radius in 2.0..<4.0) {
            ParticleTool.ParticleType.SMALL
        } else if (radius in 4.0..<7.0) {
            ParticleTool.ParticleType.MEDIUM
        } else if (radius in 7.0..<10.0) {
            ParticleTool.ParticleType.LARGE
        } else if (radius in 10.0..<20.0) {
            ParticleTool.ParticleType.HUGE
        } else {
            ParticleTool.ParticleType.GIANT
        }
    }

    open fun discardAfterExplode(): Boolean = false

    protected open fun deferTickSynchronization(): Boolean = false

    protected open fun commitTickSynchronization() {
        if (motionSyncPending) {
            motionSyncPending = false
            if (pendingMotionSyncTick == tickCount && !isRemoved) {
                syncMotion()
            }
        }
    }

    override fun syncMotion() {
        if (this.level().isClientSide || isRemoved) return

        val start = ballisticStartPosition
        ballisticStartPosition = null
        val deviated = start == null || BallisticSync.deviates(
            start,
            ballisticStartVelocity,
            position(),
            deltaMovement,
            ballisticStepAt(tickCount, ballisticStartVelocity)
        )

        val passed = passedPrediction
        passedPrediction = null
        if (passed != null) {
            ServerImpactLookahead.reportWrong(
                level() as ServerLevel,
                this,
                passed,
                contactThisStep,
                deviated,
                start,
                passDetail
            )
        }

        if (interpolatesFlight()) {
            MunitionFlightSync.queue(this)
            return
        }

        val mode = motionSyncMode()
        if (mode == MotionSyncMode.EVERY_TICK && smoothsBallisticFlight()) {
            NetworkTelemetry.recordSystemWork("projectile.motion_correction")
            sendPacketToTrackingThis(ClientMotionSyncMessage.ballistic(this))
            return
        }

        when (mode) {
            MotionSyncMode.NONE -> return
            MotionSyncMode.ENTITY_INTERVAL -> {
                if (smoothsBallisticFlight()) {
                    if (!deviated && !contactThisStep && passed == null && tickCount % 10 != 0) {
                        return
                    }
                    NetworkTelemetry.recordSystemWork("projectile.motion_correction")
                    sendPacketToTrackingThis(ClientMotionSyncMessage.ballistic(this))
                    return
                }
                if (tickCount % this.type.updateInterval() != 0) {
                    return
                }
                NetworkTelemetry.recordSystemWork("projectile.motion_correction")
                sendPacketToTrackingThis(ClientMotionSyncMessage(this))
            }
            MotionSyncMode.EVERY_TICK -> {
                NetworkTelemetry.recordSystemWork("projectile.motion_correction")
                sendPacketToTrackingThis(ClientMotionSyncMessage(this))
            }
        }
    }

    open fun motionSyncMode(): MotionSyncMode {
        return if (!shouldSyncMotion()) {
            MotionSyncMode.NONE
        } else {
            ProjectileProfiles.motionSyncMode(this, MotionSyncMode.ENTITY_INTERVAL)
        }
    }

    open fun isFastMoving(): Boolean {
        return this.deltaMovement.length() >= 0.5
    }

    open fun isMotorProjectile(): Boolean {
        return physicalRocketFlight != null || rocketMotorFlight != null || this is MissileProjectile
    }

    open fun isMotorBurning(): Boolean {
        return when {
            physicalRocketFlight != null -> tickCount / 20.0 < physicalRocketFlight!!.configuration.motor.burnDurationSeconds
            rocketMotorFlight != null -> tickCount <= rocketMotorFlight!!.motor.burnTicks
            else -> isFastMoving()
        }
    }

    override fun smoothsBallisticFlight(): Boolean = false

    open fun interpolatesFlight(): Boolean = hasPhysicalRocketMotor()

    override fun ballisticStep(velocity: Vec3): Vec3 {
        return NominalProjectileMotion.afterFastThrowableAirStep(velocity, gravity.toDouble())
    }

    override fun ballisticStepAt(tick: Int, velocity: Vec3): Vec3 {
        val base = ballisticStep(velocity)
        return rocketMotorFlight?.takeIf { tick >= 1 }?.step(tick, base) ?: base
    }

    override fun acceptBallisticState(tick: Int, position: Vec3, velocity: Vec3) {
        if (!level().isClientSide || isRemoved) return

        stallHold.anchor(tick, System.nanoTime())
        val provisionalStop = clientImpact.point != null && !clientImpact.confirmed
        if (clientImpact.holdsAgainst(tick)) return

        val released = resumePending || (provisionalStop && clientImpact.point == null)
        resumePending = false
        val presentation = clientPresentation() ?: return

        val gravity = gravity.toDouble()
        val dragProduct = 0.9999999607572647
        val motor = rocketMotorFlight
        val unstep: (Int, Vec3) -> Vec3 = { step, v ->
            (if (motor != null && step >= 1) motor.unstep(step, v) else v)
                .add(0.0, gravity, 0.0)
                .scale(1.0 / dragProduct)
        }
        val pathAt: (Int) -> Pair<Vec3, Vec3>? = { k ->
            BallisticSync.alignAt(tick, k, position, velocity, ::ballisticStepAt, unstep)
        }

        val aligned = BallisticSync.alignAt(tick, tickCount, position, velocity, ::ballisticStepAt, unstep)
        if (aligned == null) {
            PresentationReport.rebasedFarFromServer(::presentationLabel)
            clientRebaseFlight(tick, position, velocity)
            return
        }

        deltaMovement = aligned.second
        val speed = aligned.second.length()
        if (!released) {
            if (!ballisticCorrection.offer(aligned.first.subtract(presentation.physical), speed)) {
                snapBallistic(presentation, pathAt, aligned)
            }
        } else {
            val offset = presentation.resume(presentedRound) { it -> pathAt(it)?.first }
            if (offset != null && ballisticCorrection.offer(offset.scale(-1.0), speed)) {
                return
            }
            snapBallistic(presentation, pathAt, aligned)
        }
    }

    private fun snapBallistic(
        presentation: ClientFlightPresentation,
        pathAt: (Int) -> Pair<Vec3, Vec3>?,
        at: Pair<Vec3, Vec3>
    ) {
        ballisticCorrection.clear()
        presentation.snap(presentedRound, { it -> pathAt(it)?.first }, at.first)
        val drawn = presentation.drawn
        xo = drawn.x
        yo = drawn.y
        zo = drawn.z
        xOld = drawn.x
        yOld = drawn.y
        zOld = drawn.z
        deltaMovement = at.second
    }

    override fun lerpMotion(x: Double, y: Double, z: Double) {
        if (level().isClientSide && interpolatesFlight() && (hasPhysicalRocketMotor() || MunitionFlightClient.playing(this))) {
            return
        }
        if (ballisticSpawned && level().isClientSide && smoothsBallisticFlight()) {
            return
        }
        super.lerpMotion(x, y, z)
    }

    override fun lerpTo(x: Double, y: Double, z: Double, yRot: Float, xRot: Float, steps: Int, teleport: Boolean) {
        if (level().isClientSide && interpolatesFlight() && (hasPhysicalRocketMotor() || MunitionFlightClient.playing(this))) {
            return
        }
        if (level().isClientSide && smoothsBallisticFlight()) {
            val presentation = clientPresentation() ?: return
            val target = Vec3(x, y, z)
            if (BallisticSync.grossDivergence(target.subtract(presentation.physical), deltaMovement)) {
                snapBallistic(presentation, { null }, target to deltaMovement)
            }
            return
        }
        super.lerpTo(x, y, z, yRot, xRot, steps, teleport)
    }

    open fun shouldSyncMotion(): Boolean = true

    override fun writeSpawnData(buffer: FriendlyByteBuf) {
        val motion = this.deltaMovement
        buffer.writeFloat(motion.x.toFloat())
        buffer.writeFloat(motion.y.toFloat())
        buffer.writeFloat(motion.z.toFloat())
        buffer.writeVarInt(tickCount)
        buffer.writeFloat(gravityValue)
        buffer.writeVarInt(AircraftRoundConsolidation.weight(this))
        ProjectileTerrainPayload.from(this).writeSpawn(buffer)
        ProjectileProfiles.writeSpawnData(this, buffer)
        FlightRoundVisuals.writeSpawn(this, buffer)
        PhysicalRocketFlight.writeSpawn(physicalRocketFlight, buffer)
        RocketMotorFlight.writeSpawn(rocketMotorFlight, buffer)
        PresentationIdCodec.writeSpawn(_presentationId, buffer)
        val owner = this.owner
        buffer.writeVarInt(owner?.id ?: -1)
        buffer.writeVarInt(owner?.rootVehicle?.id ?: -1)
        buffer.writeVarLong(if (lastStepGameTime == Long.MIN_VALUE) level().gameTime else lastStepGameTime)
    }

    override fun readSpawnData(additionalData: FriendlyByteBuf) {
        this.setDeltaMovement(
            additionalData.readFloat().toDouble(),
            additionalData.readFloat().toDouble(),
            additionalData.readFloat().toDouble()
        )
        tickCount = additionalData.readVarInt()
        val syncedGravity = additionalData.readFloat()
        if (!syncedGravity.isInfinite() && !syncedGravity.isNaN()) {
            gravityValue = syncedGravity
        }
        AircraftRoundConsolidation.mark(this, additionalData.readVarInt())
        ballisticSpawned = true
        clientTerrainPayload = ProjectileTerrainPayload.readSpawn(additionalData)
        ProjectileProfiles.readSpawnData(this, additionalData)
        FlightRoundVisuals.readSpawn(this, additionalData)
        physicalRocketFlight = PhysicalRocketFlight.readSpawn(additionalData)
        if (hasPhysicalRocketMotor()) {
            require(this is SmallRocketEntity || this is MediumRocketEntity)
            FlightRoundVisuals.useNativeClientPresentation(uuid)
        }
        rocketMotorFlight = RocketMotorFlight.readSpawn(additionalData)
        require(rocketMotorFlight == null || this is SmallRocketEntity || this is MediumRocketEntity)
        _presentationId = PresentationIdCodec.readSpawn(additionalData)
        clipShooterId = additionalData.readVarInt()
        clipShooterRootId = additionalData.readVarInt()
        stallHold.anchorAt(tickCount, additionalData.readVarLong(), System.nanoTime())
        spawnStep = tickCount
        spawnPosition = position()
        registerAircraftReleaseRenderOrigin()
        BallisticArrival.arrived(this)
    }

    private fun registerAircraftReleaseRenderOrigin() {
        if (!level().isClientSide || spawnStep != 0 || clipShooterRootId < 0) return
        val isDropOrUnguidedWire = this is AerialBombEntity ||
            (this is WireGuideMissileEntity && !hasPhysicalRocketMotor() && ProjectileProfiles.guidedPropulsion(this)?.rocketMotor == null)
        if (!isDropOrUnguidedWire) return

        val vehicle = level().getEntity(clipShooterRootId) as? VehicleEntity ?: return
        if (!AircraftProjectileDamage.isAircraft(vehicle)) return

        val lag = vehicle.position().subtract(vehicle.positionCodec.decode(0L, 0L, 0L))
        val lagSq = lag.lengthSqr()
        if (lagSq.isInfinite() || lagSq.isNaN() || lagSq !in 1.0E-6..4096.0) return

        val inv = Matrix4d(vehicle.getVehicleTransform(1.0f)).invert()
        val shifted = position().add(lag)
        val local = inv.transformPosition(Vector3d(shifted.x, shifted.y, shifted.z))
        val localVec = Vec3(local.x, local.y, local.z)
        if (!localVec.x.isInfinite() && !localVec.x.isNaN() &&
            !localVec.y.isInfinite() && !localVec.y.isNaN() &&
            !localVec.z.isInfinite() && !localVec.z.isNaN()
        ) {
            ClientRenderHandler.registerAircraftDropOrigin(uuid, vehicle.id, localVec)
        }
    }

    open fun getSound(): SoundEvent = SoundEvents.EMPTY

    open fun getVolume(): Float = 0.5f

    override fun getAddEntityPacket(): Packet<ClientGamePacketListener> {
        return NetworkHooks.getEntitySpawningPacket(this)
    }

    override fun shouldRenderAtSqrDistance(pDistance: Double): Boolean = true

    override fun setDamage(damage: Float) {
        this.damageValue = damage
    }

    override fun setExplosionDamage(explosionDamage: Float) {
        this.explosionDamageValue = explosionDamage
    }

    override fun setExplosionRadius(radius: Float) {
        this.explosionRadiusValue = radius
    }

    override fun setLife(life: Int) {
        this.lifeValue = life
    }

    open fun getLife(): Int = lifeValue

    public override fun getGravity(): Float = this.gravityValue

    override fun setGravity(gravity: Float) {
        this.gravityValue = gravity
    }

    open fun largeTrail() {
        emitNativeTrail(ProjectileTrailKind.LARGE) { level, pos ->
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y, pos.z, 0.0, 0.0, 0.0)
        }
    }

    open fun mediumTrail() {
        emitNativeTrail(ProjectileTrailKind.MEDIUM) { level, pos ->
            val random = this.random.nextFloat()
            level.addParticle(
                CustomCloudOption(
                    0.6f,
                    0.58f,
                    0.57f,
                    (120 + 40 * random).toInt(),
                    1.5f + 0.5f * random,
                    0f,
                    cooldown = false,
                    light = false
                ),
                pos.x + 0.25f * random,
                pos.y + 0.25f * random,
                pos.z + 0.25f * random,
                0.0,
                0.0,
                0.0
            )
        }
    }

    open fun smallTrail() {
        emitNativeTrail(ProjectileTrailKind.SMALL) { level, pos ->
            val random = this.random.nextFloat()
            level.addParticle(
                ParticleTypes.SMOKE,
                pos.x + 0.25f * random,
                pos.y + 0.25f * random,
                pos.z + 0.25f * random,
                0.0,
                0.0,
                0.0
            )
        }
    }

    private inline fun emitNativeTrail(
        kind: ProjectileTrailKind,
        emitParticle: (Level, Vec3) -> Unit
    ) {
        val level = level()
        if (!level.isClientSide || ProjectileTrailProviders.emit(this, kind) || drawnSteps() <= 2.0) return

        val current = Vec3(x, y + bbHeight / 2, z)
        val currentToPrevious = Vec3(xo, yo + (bbHeight / 2).toDouble(), zo).subtract(current)
        val segmentLength = currentToPrevious.length()
        if (segmentLength <= 1.0E-6) return

        val direction = currentToPrevious.scale(1.0 / segmentLength)
        var distance = 0.0
        while (distance < segmentLength) {
            emitParticle(level, current.add(direction.scale(distance)))
            distance += NATIVE_TRAIL_SAMPLE_SPACING
        }
    }

    fun checkNoClip(target: Entity, pos: Vec3): Boolean {
        return this.level().clip(
            ClipContext(
                pos,
                target.boundingBox.center,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY,
                this
            )
        ).type != HitResult.Type.BLOCK
    }

    override fun shoot(pX: Double, pY: Double, pZ: Double, pVelocity: Float, pInaccuracy: Float) {
        val vec3 = Vec3(pX, pY, pZ).normalize().add(
            this.random.triangle(0.0, 0.0172275 * pInaccuracy.toDouble()),
            this.random.triangle(0.0, 0.0172275 * pInaccuracy.toDouble()),
            this.random.triangle(0.0, 0.0172275 * pInaccuracy.toDouble())
        ).scale(pVelocity.toDouble())
        this.deltaMovement = vec3
        val d0 = vec3.horizontalDistance()
        this.yRot = (-Mth.atan2(vec3.x, vec3.z) * (180f / Math.PI.toFloat()).toDouble()).toFloat()
        this.xRot = (-Mth.atan2(vec3.y, d0) * (180f / Math.PI.toFloat()).toDouble()).toFloat()
        this.yRotO = this.yRot
        this.xRotO = this.xRot
    }

    companion object {
        private const val NATIVE_TRAIL_SAMPLE_SPACING = 2.0
        var playFlySound: Consumer<FastThrowableProjectile> = Consumer { }
        var playCoastSound: Consumer<FastThrowableProjectile> = Consumer { }
        var playNearFlySound: Consumer<FastThrowableProjectile> = Consumer { }
    }

    enum class MotionSyncMode {
        NONE,
        ENTITY_INTERVAL,
        EVERY_TICK
    }
}
