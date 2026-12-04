package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.api.event.ProjectileHitEvent.HitBlock
import com.atsuishio.superbwarfare.api.event.ProjectileHitEvent.HitEntity
import com.atsuishio.superbwarfare.api.projectile.ActiveProjectileReduction
import com.atsuishio.superbwarfare.api.projectile.BallisticArrival
import com.atsuishio.superbwarfare.api.projectile.BallisticSync
import com.atsuishio.superbwarfare.api.projectile.BulletHitBox
import com.atsuishio.superbwarfare.api.projectile.ClientFlightPresentation
import com.atsuishio.superbwarfare.api.projectile.ClientFlownImpact
import com.atsuishio.superbwarfare.api.projectile.ClientImpactClip
import com.atsuishio.superbwarfare.api.projectile.ClientImpactRemoval
import com.atsuishio.superbwarfare.api.projectile.ClientImpactState
import com.atsuishio.superbwarfare.api.projectile.ClientServerClock
import com.atsuishio.superbwarfare.api.projectile.ContactEase
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess
import com.atsuishio.superbwarfare.api.projectile.FarProjectileSimulation
import com.atsuishio.superbwarfare.api.projectile.NativeProjectileSweep
import com.atsuishio.superbwarfare.api.projectile.PairedGunImpact
import com.atsuishio.superbwarfare.api.projectile.PresentationClock
import com.atsuishio.superbwarfare.api.projectile.PresentationReport
import com.atsuishio.superbwarfare.api.projectile.PresentedImpact
import com.atsuishio.superbwarfare.api.projectile.PresentedRound
import com.atsuishio.superbwarfare.api.projectile.ProfiledProjectile
import com.atsuishio.superbwarfare.api.projectile.ProjectileClearTerrain
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.ProjectileTerrainPayload
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile
import com.atsuishio.superbwarfare.api.projectile.SequencedProjectile
import com.atsuishio.superbwarfare.api.projectile.ServerImpactLookahead
import com.atsuishio.superbwarfare.api.projectile.ServerTickClock
import com.atsuishio.superbwarfare.api.projectile.ServerTimeEstimate
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile
import com.atsuishio.superbwarfare.api.projectile.StallHold
import com.atsuishio.superbwarfare.api.projectile.StallHoldReport
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactContext
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactDamagePolicy
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactDisposition
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactPresentationOutcome
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactPresentations
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResolver
import com.atsuishio.superbwarfare.api.projectile.impact.ProjectileImpactResult
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponDamagePolicy
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals
import com.atsuishio.superbwarfare.client.particle.BulletDecalOption
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.client.particle.ImpactDebrisOption
import com.atsuishio.superbwarfare.config.server.ProjectileConfig
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.diagnostics.ProjectileHitDiagnostics
import com.atsuishio.superbwarfare.entity.OBBEntity
import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.entity.mixin.ICustomKnockback
import com.atsuishio.superbwarfare.entity.mixin.OBBHitter
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes.causeGunFireAbsoluteDamage
import com.atsuishio.superbwarfare.init.ModDamageTypes.causeGunFireDamage
import com.atsuishio.superbwarfare.init.ModDamageTypes.causeGunFireHeadshotAbsoluteDamage
import com.atsuishio.superbwarfare.init.ModDamageTypes.causeGunFireHeadshotDamage
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.weapon.BeastItem.Companion.beastKill
import com.atsuishio.superbwarfare.network.NetworkTelemetry
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.network.message.receive.ClientMotionSyncMessage
import com.atsuishio.superbwarfare.network.message.receive.ProjectileContactWithdrawnMessage
import com.atsuishio.superbwarfare.network.message.receive.ProjectileImpactPointMessage
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.FormatTool.format1D
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.tools.ParticleTool
import com.atsuishio.superbwarfare.tools.VectorTool.isInLiquid
import com.atsuishio.superbwarfare.tools.blast.TntBlast
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents
import com.atsuishio.superbwarfare.tools.forceHurt
import com.atsuishio.superbwarfare.world.phys.EntityResult
import com.atsuishio.superbwarfare.world.phys.ExtendedEntityRayTraceResult
import com.atsuishio.superbwarfare.world.phys.ProjectileContact
import com.atsuishio.superbwarfare.world.phys.ProjectileHitSelection
import com.atsuishio.superbwarfare.world.phys.ProjectileSweepTraversal
import net.minecraft.core.BlockPos
import net.minecraft.core.BlockPos.MutableBlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.Tag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundSoundPacket
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.tags.FluidTags
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.SoundType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraftforge.entity.IEntityAdditionalSpawnData
import net.minecraftforge.entity.PartEntity
import net.minecraftforge.network.NetworkHooks
import java.util.*
import java.util.function.BiFunction
import java.util.function.Function
import java.util.function.Predicate
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

@Suppress("unused")
open class ProjectileEntity(entityType: EntityType<out ProjectileEntity>, level: Level) : Projectile(entityType, level),
    CustomSyncMotionEntity,
    ExplosiveProjectile,
    IEntityAdditionalSpawnData,
    ProfiledProjectile,
    SequencedProjectile,
    ProjectileImpactDamagePolicy,
    FarProjectileAccess,
    SmoothedBallisticProjectile,
    ClientFlownImpact,
    PairedGunImpact.Carrier {

    private var gunGroup: PairedGunImpact.Group? = null
    private var _projectileProfileId: ResourceLocation? = null
    private var _resolvedProjectileProfile: ResolvedProjectileProfile? = null
    private var _projectileShotSequence: Long = 0L
    private var _projectileDimensions: EntityDimensions? = null
    private var activeImpactResult: ProjectileImpactResult? = null
    private var lastImpactPassed: Boolean = false
    private var lastImpactStopsTraversal: Boolean = false
    private var tntDetonated: Boolean = false
    private var impactShrapnel: Boolean = false
    private var ballisticStartPosition: Vec3? = null
    private var ballisticStartVelocity: Vec3 = Vec3.ZERO
    private var ballisticExpectedVelocity: Vec3? = null
    private var ballisticEnteredWater: Boolean = false
    private val ballisticCorrection = BallisticSync.Correction()
    private var ballisticSpawned: Boolean = false
    private val clientImpact = ClientImpactState()
    private var clipShooterId: Int = -1
    private var clipShooterRootId: Int = -1
    private var contactThisStep: Boolean = false
    private var sentPrediction: ServerImpactLookahead.Prediction? = null
    private var passedPrediction: ServerImpactLookahead.Prediction? = null
    private var lastStepGameTime: Long = Long.MIN_VALUE
    private val stallHold = StallHold()
    private var presentation: ClientFlightPresentation? = null
    private var spawnStep: Int = Int.MIN_VALUE
    private var spawnPosition: Vec3? = null
    private var resumePending: Boolean = false

    private val presentedRound = object : PresentedRound {
        override fun position(): Vec3 = this@ProjectileEntity.position()

        override fun setPosition(position: Vec3) {
            this@ProjectileEntity.setPos(position)
        }

        override fun getSteps(): Int = this@ProjectileEntity.tickCount

        override fun setSteps(value: Int) {
            this@ProjectileEntity.tickCount = value
        }

        override fun getRemoved(): Boolean = this@ProjectileEntity.isRemoved

        override fun step() {
            this@ProjectileEntity.stepOnce()
        }
    }

    // 子弹的发射者，可以为空
    var shooter: Entity? = null
        get() {
            if (field == null) {
                field = this.owner
                this.shooterId = field?.id ?: 0
            }
            return field
        }
        protected set(value) {
            field = value
            this.shooterId = value?.id ?: 0
        }

    // 子弹的发射者的ID
    var shooterId: Int = 0
        protected set

    // 子弹的伤害
    private var damage = 1f

    // 子弹的爆头倍率
    private var headShot = 1f

    // 子弹的打腿倍率
    private var legShot = 0.5f

    // 是否为野兽弹
    private var beast = false

    // 子弹是否是瞄准时发射的
    var isZoom: Boolean = false
        private set

    // 子弹的穿甲比例
    var bypassArmorRate: Float = 0.0f
        private set

    // 爆炸伤害（用于高爆弹等）
    private var explosionDamage = 0.0f

    // 爆炸半径（用于高爆弹等）
    private var explosionRadius = 0.0f

    internal var clientTerrainPayload: ProjectileTerrainPayload = ProjectileTerrainPayload.EMPTY
        private set

    // 燃烧弹等级
    private var fireLevel = 0

    // 是否为龙息弹
    private var dragonBreath = false

    // 击退力度
    private var knockback = 0.05f

    // 出膛速度
    private var velocity = 20f

    // 是否强制击退生物
    private var forceKnockback = false

    // 是否能穿墙
    var isPenetrating: Boolean = false

    // 子弹造成的状态效果
    private val mobEffects = arrayListOf<MobEffectInstance>()

    // 发射子弹的武器ID
    var gunItemId: String? = null
        private set

    // 重力
    private var gravity = 0.05f
    private var life = 40
    private var presentationImpact: Vec3? = null

    init {
        this.noCulling = true
    }

    constructor(level: Level) : this(ModEntities.PROJECTILE.get(), level)

    override fun gunImpactGroup(): PairedGunImpact.Group? = this.gunGroup

    override fun setGunImpactGroup(group: PairedGunImpact.Group?) {
        this.gunGroup = group
    }

    override fun farProjectileExplosionRadius(): Double {
        return max(this.explosionRadius.toDouble(), TntBlast.farQueryRadius(this))
    }

    override fun farProjectileCollisionPadding(): Double = 3.0

    override fun farProjectileUsesBulletTtl(): Boolean = this.fireLevel == 0 && !this.isImpactShrapnel()

    override fun farProjectileUsesLoadedFlight(): Boolean = this.fireLevel == 0 && !this.isImpactShrapnel()

    override fun farProjectileLifetimeTicks(): Int {
        return (if (this.fireLevel > 0) 10 else this.life).coerceIn(0, 2399) + 1
    }

    override fun farProjectileMaximumLifetimeTicks(): Int {
        return if (this.farProjectileUsesBulletTtl()) 160 else 140
    }

    override fun farProjectileTerminatesNextTick(currentAge: Int): Boolean {
        return currentAge >= (if (this.fireLevel > 0) 10 else this.life)
    }

    private fun fluidStep(velocity: Vec3, tick: Int, entersWater: Boolean, endsInLiquid: Boolean): Vec3 {
        var v = if (entersWater) velocity.multiply(0.1, 0.1, 0.1) else velocity
        v = this.ballisticStepAt(tick, v)
        return if (endsInLiquid) v.multiply(0.75, 0.75, 0.75) else v
    }

    private fun stepEndsInWaterBlock(level: Level, from: Vec3, to: Vec3): Boolean {
        val fluid = rayTraceBlocks(
            level,
            ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this),
            if (!this.isPenetrating && !this.beast) {
                nominalBlockIgnorePredicate()
            } else {
                Predicate { true }
            }
        )
        return level.getBlockState(fluid.blockPos).block === Blocks.WATER
    }

    override fun ballisticStepThrough(
        from: Vec3,
        to: Vec3,
        velocity: Vec3,
        tick: Int,
        startsInWater: Boolean
    ): Vec3 {
        val level = this.level()
        val entersWater = !startsInWater && this.stepEndsInWaterBlock(level, from, to)
        return this.fluidStep(velocity, tick, entersWater, isInLiquid(level, to))
    }

    override fun touchesWaterAt(position: Vec3): Boolean {
        val box = this.boundingBox.move(position.subtract(this.position())).deflate(0.001)
        val level = this.level()
        val cursor = MutableBlockPos()
        for (x in Mth.floor(box.minX) until Mth.ceil(box.maxX)) {
            for (y in Mth.floor(box.minY) until Mth.ceil(box.maxY)) {
                for (z in Mth.floor(box.minZ) until Mth.ceil(box.maxZ)) {
                    cursor.set(x, y, z)
                    val fluid = level.getFluidState(cursor)
                    if (fluid.`is`(FluidTags.WATER) && y + fluid.getHeight(level, cursor) >= box.minY) {
                        return true
                    }
                }
            }
        }
        return false
    }

    private fun clientPresentation(): ClientFlightPresentation? {
        this.presentation?.let { return it }
        if (!this.level().isClientSide || !this.ballisticSpawned || !this.smoothsBallisticFlight()) {
            return null
        }
        val start = checkNotNull(this.spawnPosition) {
            "Client-flown round ${this.stringUUID} has spawn data but no spawn position"
        }
        return ClientFlightPresentation(this.spawnStep, start).also {
            this.presentation = it
        }
    }

    private fun requirePresentation(what: String): ClientFlightPresentation {
        return checkNotNull(this.clientPresentation()) {
            "$what for ${EntityType.getKey(this.type)} ${this.stringUUID}, which this client does not fly"
        }
    }

    private fun presentationLabel(): String {
        return "${EntityType.getKey(this.type)} ${this.stringUUID} (client step ${this.tickCount})"
    }

    internal fun terrainBlastRadius(): Float = this.explosionRadius

    override fun addAdditionalSaveData(compound: CompoundTag) {
        super.addAdditionalSaveData(compound)
        PairedGunImpact.saveCompanion(this, compound)
        ProjectileProfiles.writeAdditionalSaveData(this, compound)
        val projectileData = CompoundTag()
        projectileData.putInt("Version", 1)
        projectileData.putFloat("Damage", this.damage)
        projectileData.putFloat("HeadShot", this.headShot)
        projectileData.putFloat("LegShot", this.legShot)
        projectileData.putBoolean("Beast", this.beast)
        projectileData.putBoolean("Zoom", this.isZoom)
        projectileData.putFloat("BypassArmorRate", this.bypassArmorRate)
        projectileData.putFloat("ExplosionDamage", this.explosionDamage)
        projectileData.putFloat("ExplosionRadius", this.explosionRadius)
        projectileData.putInt("FireLevel", this.fireLevel)
        projectileData.putBoolean("DragonBreath", this.dragonBreath)
        projectileData.putFloat("Knockback", this.knockback)
        projectileData.putFloat("Velocity", this.velocity)
        projectileData.putBoolean("ForceKnockback", this.forceKnockback)
        projectileData.putBoolean("Penetrating", this.isPenetrating)
        projectileData.putBoolean("ImpactShrapnel", this.isImpactShrapnel())
        projectileData.putBoolean("TntDetonated", this.tntDetonated)
        projectileData.putFloat("Gravity", this.gravity)
        projectileData.putInt("Life", this.life)
        projectileData.putInt("Age", this.tickCount.coerceAtLeast(0))
        this.gunItemId?.let { projectileData.putString("GunItemId", it) }

        val effects = ListTag()
        this.mobEffects.forEach { effects.add(it.save(CompoundTag())) }
        projectileData.put("MobEffects", effects)
        compound.put(PROJECTILE_DATA_TAG, projectileData)
    }

    override fun readAdditionalSaveData(compound: CompoundTag) {
        super.readAdditionalSaveData(compound)
        PairedGunImpact.loadCompanion(this, compound)
        ProjectileProfiles.readAdditionalSaveData(this, compound)
        if (compound.contains(PROJECTILE_DATA_TAG, Tag.TAG_COMPOUND.toInt())) {
            val projectileData = compound.getCompound(PROJECTILE_DATA_TAG)
            projectileData.readIfPresent("Damage", Tag.TAG_FLOAT.toInt()) { this@ProjectileEntity.damage = getFloat(it) }
            projectileData.readIfPresent("HeadShot", Tag.TAG_FLOAT.toInt()) { this@ProjectileEntity.headShot = getFloat(it) }
            projectileData.readIfPresent("LegShot", Tag.TAG_FLOAT.toInt()) { this@ProjectileEntity.legShot = getFloat(it) }
            projectileData.readIfPresent("Beast", Tag.TAG_BYTE.toInt()) { this@ProjectileEntity.beast = getBoolean(it) }
            projectileData.readIfPresent("Zoom", Tag.TAG_BYTE.toInt()) { this@ProjectileEntity.isZoom = getBoolean(it) }
            projectileData.readIfPresent("BypassArmorRate", Tag.TAG_FLOAT.toInt()) { this@ProjectileEntity.bypassArmorRate = getFloat(it) }
            projectileData.readIfPresent("ExplosionDamage", Tag.TAG_FLOAT.toInt()) { this@ProjectileEntity.explosionDamage = getFloat(it) }
            projectileData.readIfPresent("ExplosionRadius", Tag.TAG_FLOAT.toInt()) { this@ProjectileEntity.explosionRadius = getFloat(it) }
            projectileData.readIfPresent("FireLevel", Tag.TAG_INT.toInt()) { this@ProjectileEntity.fireLevel = getInt(it) }
            projectileData.readIfPresent("DragonBreath", Tag.TAG_BYTE.toInt()) { this@ProjectileEntity.dragonBreath = getBoolean(it) }
            projectileData.readIfPresent("Knockback", Tag.TAG_FLOAT.toInt()) { this@ProjectileEntity.knockback = getFloat(it) }
            projectileData.readIfPresent("Velocity", Tag.TAG_FLOAT.toInt()) { this@ProjectileEntity.velocity = getFloat(it) }
            projectileData.readIfPresent("ForceKnockback", Tag.TAG_BYTE.toInt()) { this@ProjectileEntity.forceKnockback = getBoolean(it) }
            this.tntDetonated = projectileData.getBoolean("TntDetonated")
            projectileData.readIfPresent("Penetrating", Tag.TAG_BYTE.toInt()) { this@ProjectileEntity.isPenetrating = getBoolean(it) }
            projectileData.readIfPresent("ImpactShrapnel", Tag.TAG_BYTE.toInt()) {
                this@ProjectileEntity.impactShrapnel = getBoolean(it)
                this@ProjectileEntity.entityData.set(IMPACT_SHRAPNEL, this@ProjectileEntity.impactShrapnel)
            }
            if (this.retireImpactShrapnel()) return
            projectileData.readIfPresent("Gravity", Tag.TAG_FLOAT.toInt()) { this@ProjectileEntity.gravity = getFloat(it) }
            projectileData.readIfPresent("Life", Tag.TAG_INT.toInt()) { this@ProjectileEntity.life = getInt(it) }
            if (this.impactShrapnel) {
                this.entityData.set(IMPACT_SHRAPNEL_LIFE, this.life.coerceIn(1, 16))
            }
            projectileData.readIfPresent("Age", Tag.TAG_INT.toInt()) { this@ProjectileEntity.tickCount = getInt(it).coerceAtLeast(0) }
            projectileData.readIfPresent("GunItemId", Tag.TAG_STRING.toInt()) { this@ProjectileEntity.gunItemId = getString(it) }
            projectileData.readIfPresent("MobEffects", Tag.TAG_LIST.toInt()) {
                this@ProjectileEntity.mobEffects.clear()
                val effects = getList(it, Tag.TAG_COMPOUND.toInt())
                for (i in 0 until effects.size) {
                    MobEffectInstance.load(effects.getCompound(i))?.let { effect ->
                        this@ProjectileEntity.mobEffects.add(effect)
                    }
                }
            }
        }
    }

    override fun getProjectileProfileId(): ResourceLocation? = this._projectileProfileId

    override fun getResolvedProjectileProfile(): ResolvedProjectileProfile? = this._resolvedProjectileProfile

    override fun getProjectileShotSequence(): Long = this._projectileShotSequence

    override fun setProjectileShotSequence(sequence: Long) {
        this._projectileShotSequence = sequence.coerceAtLeast(0L)
    }

    override fun setProjectileProfileId(id: ResourceLocation?) {
        this.applyProjectileProfile(id, ProjectileProfiles.resolve(id))
    }

    override fun copyProjectileProfileFrom(source: ProfiledProjectile) {
        this.applyProjectileProfile(source.getProjectileProfileId(), source.getResolvedProjectileProfile())
        this.setProjectileShotSequence((source as? SequencedProjectile)?.getProjectileShotSequence() ?: 0L)
    }

    private fun applyProjectileProfile(id: ResourceLocation?, profile: ResolvedProjectileProfile?) {
        this._projectileProfileId = id
        this._resolvedProjectileProfile = profile
        this._projectileDimensions = profile?.collision?.let { EntityDimensions.fixed(it.width, it.height) }
        this.refreshDimensions()
    }

    override fun getDimensions(pPose: Pose): EntityDimensions {
        return this._projectileDimensions ?: super.getDimensions(pPose)
    }

    override fun writeSpawnData(buffer: FriendlyByteBuf) {
        val motion = this.deltaMovement
        buffer.writeFloat(motion.x.toFloat())
        buffer.writeFloat(motion.y.toFloat())
        buffer.writeFloat(motion.z.toFloat())
        buffer.writeVarInt(this.tickCount)
        buffer.writeFloat(this.gravity)
        buffer.writeVarInt(AircraftRoundConsolidation.weight(this))
        ProjectileTerrainPayload.from(this).writeSpawn(buffer)
        ProjectileProfiles.writeSpawnData(this, buffer)
        FlightRoundVisuals.writeSpawn(this, buffer)
        val shooter = this.shooter
        buffer.writeVarInt(shooter?.id ?: -1)
        buffer.writeVarInt(shooter?.rootVehicle?.id ?: -1)
        buffer.writeVarLong(if (this.lastStepGameTime == Long.MIN_VALUE) this.level().gameTime else this.lastStepGameTime)
    }

    override fun readSpawnData(additionalData: FriendlyByteBuf) {
        this.setDeltaMovement(
            additionalData.readFloat().toDouble(),
            additionalData.readFloat().toDouble(),
            additionalData.readFloat().toDouble()
        )
        this.tickCount = additionalData.readVarInt()
        val syncedGravity = additionalData.readFloat()
        if (!syncedGravity.isInfinite() && !syncedGravity.isNaN()) {
            this.gravity = syncedGravity
        }
        AircraftRoundConsolidation.mark(this, additionalData.readVarInt())
        this.ballisticSpawned = true
        this.clientTerrainPayload = ProjectileTerrainPayload.readSpawn(additionalData)
        ProjectileProfiles.readSpawnData(this, additionalData)
        FlightRoundVisuals.readSpawn(this, additionalData)
        this.clipShooterId = additionalData.readVarInt()
        this.clipShooterRootId = additionalData.readVarInt()
        this.stallHold.anchorAt(this.tickCount, additionalData.readVarLong(), System.nanoTime())
        this.spawnStep = this.tickCount
        this.spawnPosition = this.position()
        this.setOldPosAndRot()
        BallisticArrival.arrived(this)
    }

    override fun smoothsBallisticFlight(): Boolean {
        return this.motionSyncMode() === FastThrowableProjectile.MotionSyncMode.ENTITY_INTERVAL
    }

    override fun ballisticStep(velocity: Vec3): Vec3 {
        return NominalProjectileMotion.afterStep(velocity, this.gravity.toDouble())
    }

    override fun acceptBallisticState(tick: Int, position: Vec3, velocity: Vec3) {
        if (!this.level().isClientSide || this.isRemoved) return
        this.stallHold.anchor(tick, System.nanoTime())
        val provisionalStop = this.clientImpact.point != null && !this.clientImpact.confirmed
        if (this.clientImpact.holdsAgainst(tick)) return
        val released = this.resumePending || (provisionalStop && this.clientImpact.point == null)
        this.resumePending = false
        val presentation = this.clientPresentation() ?: return
        val gravity = this.gravity.toDouble()
        val unstep: (Vec3) -> Vec3 = { v -> v.add(0.0, gravity, 0.0) }
        val pathAt: (Int) -> Pair<Vec3, Vec3>? = { k ->
            BallisticSync.align(tick, k, position, velocity, this::ballisticStep, unstep)
        }
        val aligned = BallisticSync.align(tick, this.tickCount, position, velocity, this::ballisticStep, unstep)
        if (aligned == null) {
            PresentationReport.rebasedFarFromServer(this::presentationLabel)
            this.clientRebaseFlight(tick, position, velocity)
            return
        }
        this.deltaMovement = aligned.second
        val speed = aligned.second.length()
        if (!released) {
            if (!this.ballisticCorrection.offer(aligned.first.subtract(presentation.physical), speed)) {
                this.snapBallistic(presentation, pathAt, aligned)
            }
        } else {
            val offset = presentation.resume(this.presentedRound) { pathAt(it)?.first }
            if (offset != null && this.ballisticCorrection.offer(offset.scale(-1.0), speed)) {
                return
            }
            this.snapBallistic(presentation, pathAt, aligned)
        }
    }

    fun clipsClientVisualTerrain(): Boolean = !this.isPenetrating && !this.beast

    private fun clientContact(from: Vec3, to: Vec3): ClientImpactClip.Contact? {
        val level = this.level()
        return ClientImpactClip.clip(
            level,
            this,
            from,
            to,
            this.clipShooterId,
            this.clipShooterRootId,
            if (this.isPenetrating) null else { context -> rayTraceNominalBlocks(level, context) },
            ClientImpactClip.BodyTest.BULLET
        )
    }

    override fun clientPresentedSteps(): Double {
        return this.clientPresentation()?.clock?.presented ?: Double.NaN
    }

    override fun clientPresentedSteps(partialTick: Float): Double {
        return this.clientPresentation()?.presentedAt(partialTick) ?: Double.NaN
    }

    private fun presentationClock(): PresentationClock? = this.clientPresentation()?.clock

    override fun clientImpactPoint(): Vec3? = PresentedImpact.point(this.clientImpact, this.presentationClock())

    override fun clientImpactConfirmed(): Boolean = PresentedImpact.confirmed(this.clientImpact, this.presentationClock())

    override fun clientImpactPending(): Boolean = PresentedImpact.pending(this.clientImpact, this.presentationClock())

    override fun clientImpactPendingStep(): Int = PresentedImpact.pendingStep(this.clientImpact, this.presentationClock())

    override fun clientImpactPendingAt(): Double = PresentedImpact.pendingAt(this.clientImpact, this.presentationClock())

    override fun clientImpactAt(): Double = PresentedImpact.impactAt(this.clientImpact, this.presentationClock())

    override fun clientStallHeld(): Boolean = PresentedImpact.stallHeld(this.clientImpact, this.presentationClock(), this.isRemoved)

    override fun clientFinalImpactKnown(): Boolean = this.clientImpact.confirmed || this.clientImpact.pending

    override fun clientShooterId(): Int? = this.clipShooterId.takeIf { it >= 0 }

    override fun clientContactStop(): ContactEase.Stop? = this.clientImpact.easeStop()

    override fun clientServerStep(): Int? = this.stallHold.serverStep(System.nanoTime())

    override fun clientShooterRootVehicleId(): Int? = this.clipShooterRootId.takeIf { it >= 0 }

    override fun acceptImpactPoint(point: Vec3) {
        this.acceptImpactPoint(point, this.tickCount)
    }

    override fun acceptImpactPoint(point: Vec3, step: Int) {
        check(this.level().isClientSide) { "Impact points are presented on the client" }
        if (this.isRemoved) return
        if (this.tickCount >= step) {
            this.clientImpact.confirm(point)
            this.clientImpact.noteLinger(ClientServerClock.latest)
            this.ballisticCorrection.clear()
            this.clientPresentation()?.stopOnTakenStep(this.presentedRound, step, point)
        } else {
            if (this.clientImpact.point != null) {
                this.clientPresentation()?.clock?.clearContact()
            }
            this.clientImpact.confirmLater(point, step)
        }
    }

    override fun acceptPredictedContact(step: Int, point: Vec3) {
        check(this.level().isClientSide) { "Predicted contacts are presented on the client" }
        if (this.isRemoved || this.clientImpact.stopped || this.clientImpact.pending) return
        if (this.tickCount >= step) {
            this.clientImpact.stop(point, false, step, true)
            this.clientImpact.noteLinger(ClientServerClock.latest)
            this.ballisticCorrection.clear()
            this.clientPresentation()?.stopOnTakenStep(this.presentedRound, step, point)
        } else {
            this.clientImpact.predict(step, point)
        }
    }

    override fun withdrawPredictedContact(step: Int) {
        check(this.level().isClientSide) { "Predicted contacts are presented on the client" }
        if (this.isRemoved) return
        if (this.clientImpact.withdraw(step)) {
            this.resumePending = true
        }
    }

    override fun clientRebaseFlight(step: Int, position: Vec3, velocity: Vec3) {
        check(this.level().isClientSide) { "Client-flown rounds are rebased on the client" }
        val presentation = this.clientPresentation() ?: return
        this.ballisticCorrection.clear()
        this.tickCount = step
        presentation.rebase(this.presentedRound, step, position)
        this.xo = position.x
        this.yo = position.y
        this.zo = position.z
        this.xOld = position.x
        this.yOld = position.y
        this.zOld = position.z
        this.deltaMovement = velocity
    }

    override fun clientFarFlightPaused(paused: Boolean) {
        check(this.level().isClientSide) { "Far-flight pauses are presented on the client" }
        this.clientPresentation()?.serverPaused = paused
    }

    override fun clientFarFlightPaused(): Boolean {
        check(this.level().isClientSide) { "Far-flight pauses are presented on the client" }
        return this.clientPresentation() != null &&
            PresentedImpact.farFlightPaused(this.clientImpact, this.requirePresentation("Far-flight pause state"), this.isRemoved)
    }

    private fun predictContactAhead() {
        val level = this.level() as? ServerLevel ?: return
        if (this.isRemoved || !this.smoothsBallisticFlight()) return
        if (!ServerTickClock.hasTrackers(level, this)) return
        if (this.beast) return
        val shooter = this.shooter
        val prediction = ServerImpactLookahead.predict(
            level,
            this,
            this,
            shooter?.id ?: -1,
            shooter?.rootVehicle?.id ?: -1,
            if (this.isPenetrating) null else { context -> rayTraceNominalBlocks(level, context) },
            ClientImpactClip.BodyTest.BULLET
        )
        val sent = this.sentPrediction
        if (prediction == null) {
            if (sent != null) {
                this.withdrawPrediction(sent, "no contact on the path any more (target moved, block gone)")
            }
            return
        }
        val point = prediction.point
        if (sent != null) {
            if (prediction.step == sent.step && sent.point.distanceToSqr(prediction.point) < 1.0E-4) {
                return
            }
            if (prediction.step != sent.step) {
                this.withdrawPrediction(
                    sent,
                    if (prediction.step > sent.step) "the contact moved to a later step" else "the contact moved to an earlier step"
                )
            }
        }
        this.sentPrediction = prediction
        MinecraftUtil.sendPacketToTrackingThis(
            this,
            ProjectileImpactPointMessage(this.id, point.x, point.y, point.z, prediction.step, false)
        )
    }

    private fun withdrawPrediction(sent: ServerImpactLookahead.Prediction, cause: String) {
        this.sentPrediction = null
        ServerImpactLookahead.reportWithdrawn(cause)
        MinecraftUtil.sendPacketToTrackingThis(this, ProjectileContactWithdrawnMessage(this.id, sent.step))
        NetworkTelemetry.recordSystemWork("projectile.motion_correction")
        MinecraftUtil.sendPacketToTrackingThis(this, ClientMotionSyncMessage.ballistic(this))
    }

    private fun notePassedPrediction() {
        val sent = this.sentPrediction ?: return
        if (!this.isRemoved && sent.step <= this.tickCount) {
            this.sentPrediction = null
            this.passedPrediction = sent
        }
    }

    private fun snapBallistic(
        presentation: ClientFlightPresentation,
        pathAt: (Int) -> Pair<Vec3, Vec3>?,
        at: Pair<Vec3, Vec3>
    ) {
        this.ballisticCorrection.clear()
        presentation.snap(this.presentedRound, { pathAt(it)?.first }, at.first)
        val drawn = presentation.drawn
        this.xo = drawn.x
        this.yo = drawn.y
        this.zo = drawn.z
        this.xOld = drawn.x
        this.yOld = drawn.y
        this.zOld = drawn.z
        this.deltaMovement = at.second
    }

    override fun lerpMotion(x: Double, y: Double, z: Double) {
        if (!this.ballisticSpawned || !this.level().isClientSide || !this.smoothsBallisticFlight()) {
            super.lerpMotion(x, y, z)
        }
    }

    override fun lerpTo(x: Double, y: Double, z: Double, yRot: Float, xRot: Float, steps: Int, teleport: Boolean) {
        if (this.level().isClientSide && this.smoothsBallisticFlight()) {
            val presentation = this.clientPresentation() ?: return
            val target = Vec3(x, y, z)
            if (BallisticSync.grossDivergence(target.subtract(presentation.physical), this.deltaMovement)) {
                this.snapBallistic(presentation, { null }, target to this.deltaMovement)
            }
        } else {
            super.lerpTo(x, y, z, yRot, xRot, steps, teleport)
        }
    }

    override fun getAddEntityPacket(): Packet<ClientGamePacketListener> {
        return NetworkHooks.getEntitySpawningPacket(this)
    }

    protected fun findEntityOnPath(startVec: Vec3, endVec: Vec3): EntityResult? {
        var nearest: EntityResult? = null
        val entities = this.level().getEntities(
            this,
            this.boundingBox
                .expandTowards(this.deltaMovement)
                .inflate((if (this.beast) 3 else 1).toDouble()),
            PROJECTILE_TARGETS
        )
        var closestDistance = Double.MAX_VALUE

        for (entity in entities) {
            if (entity == this.shooter || this.shooter != null && entity == this.shooter!!.vehicle) continue
            if (this.shooter != null && entity.rootVehicle === this.shooter!!.rootVehicle) continue

            if (entity is TargetEntity && entity.entityData.get(TargetEntity.DOWN_TIME) > 0) continue
            if (entity is DPSGeneratorEntity && entity.entityData.get(DPSGeneratorEntity.DOWN_TIME) > 0) continue

            val result = this.getHitResult(entity, startVec, endVec) ?: continue
            val distanceToHit = startVec.distanceTo(result.hitVec)
            if (distanceToHit < closestDistance) {
                nearest = result
                closestDistance = distanceToHit
            }
        }
        return nearest
    }

    protected fun findEntitiesOnPath(startVec: Vec3, endVec: Vec3): MutableList<EntityResult> {
        val hitEntities: MutableList<EntityResult> = arrayListOf()
        val entities = this.level().getEntities(
            this,
            this.boundingBox
                .expandTowards(this.deltaMovement)
                .inflate(1.0),
            PROJECTILE_TARGETS
        )
        for (entity in entities) {
            if (this.shooter == null || entity !== shooter && entity !== this.shooter!!.vehicle) {
                val result = this.getHitResult(entity, startVec, endVec) ?: continue
                if (entity.vehicle != null && this.shooter != null && entity.vehicle === this.shooter!!.vehicle) continue
                hitEntities.add(result)
            }
        }
        return hitEntities
    }

    /**
     * From TaC-Z
     */
    private fun getHitResult(entity: Entity, startVec: Vec3, endVec: Vec3): EntityResult? {
        val hitPos: Vec3?
        var hitPart: OBB.Part? = null

        if (!this.level().isClientSide && entity is ProjectileCollisionTarget && entity.usesDetailedProjectileCollision()) {
            val hit = ProjectileHitDiagnostics.query(
                this,
                entity,
                "bullet_detailed",
                startVec,
                endVec,
                ProjectileCollisionQueries.loadedPartHit(this, startVec, endVec, entity::clipProjectile)
            ) ?: return null
            hitPos = hit.point()
            hitPart = hit.part()
        } else if (entity is WireGuideMissileEntity && this !is WireGuideMissileEntity) {
            hitPos = ProjectileCollisionQueries.loadedPointHit(this, startVec, endVec) { from, to ->
                WireGuideMissileEntity.preciseInterceptionHitPoint(entity, from, to)
            }
        } else if (entity is OBBEntity && !entity.enableAABB()) {
            val boxes = entity.getOBBs()
            val hit = ProjectileHitDiagnostics.query(
                this,
                entity,
                "bullet_obb",
                startVec,
                endVec,
                ProjectileCollisionQueries.loadedPartHit(this, startVec, endVec) { from, to ->
                    ProjectileHitSelection.nearestObb(boxes, from, to, 0.0)
                }
            ) ?: return null
            hitPos = hit.point()
            hitPart = hit.part()
        } else {
            var boundingBox = BulletHitBox.step(entity, this.shooter)
            if (this.beast) {
                boundingBox = boundingBox.inflate(3.0)
            }
            hitPos = ProjectileCollisionQueries.loadedBoxHit(this, boundingBox, startVec, endVec, false)
        }

        if (hitPos == null) {
            return null
        }

        val hitBoxPos = hitPos.subtract(entity.position())
        var headshot = false
        var legShot = false
        val eyeHeight = entity.eyeHeight
        val bodyHeight = entity.bbHeight
        if (eyeHeight - 0.25 < hitBoxPos.y && hitBoxPos.y < eyeHeight + 0.3 && entity is LivingEntity) {
            headshot = true
        }
        if (hitBoxPos.y < 0.33 * bodyHeight && entity is LivingEntity) {
            legShot = true
        }
        return EntityResult(entity, hitPos, headshot, legShot, hitPart)
    }

    override fun defineSynchedData() {
        this.entityData.define(COLOR_R, DEFAULT_R)
        this.entityData.define(COLOR_G, DEFAULT_G)
        this.entityData.define(COLOR_B, DEFAULT_B)
        this.entityData.define(IMPACT_SHRAPNEL, false)
        this.entityData.define(IMPACT_SHRAPNEL_LIFE, 0)
    }

    override fun remove(reason: RemovalReason) {
        if (PairedGunImpact.deferRemoval(this, reason)) {
            return
        }
        if (this.level().isClientSide &&
            this.smoothsBallisticFlight() &&
            !FarProjectileSimulation.isBelowBedrock(this) &&
            (reason == RemovalReason.DISCARDED || reason == RemovalReason.KILLED)
        ) {
            this.clientImpact.noteLinger(ClientServerClock.latest)
            return
        }
        if (!this.level().isClientSide && !PairedGunImpact.isAdditional(this)) {
            FlightRoundVisuals.end(this, this.presentationImpact)
            val impact = this.presentationImpact
            if (impact != null && !this.isRemoved && this.smoothsBallisticFlight()) {
                MinecraftUtil.sendPacketToTrackingThis(
                    this,
                    ProjectileImpactPointMessage(this.id, impact.x, impact.y, impact.z, this.tickCount, true)
                )
            }
        }
        super.remove(reason)
    }

    override fun tick() {
        if (this.retireImpactShrapnel()) return

        if (this.level().isClientSide && this.clientImpact.lingering) {
            when (this.clientImpact.lingerCheck(
                ClientServerClock.latest,
                100,
                this.clientPresentation()?.serverPaused == true,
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

        val presentation = this.clientPresentation()
        if (presentation == null) {
            this.stepOnce()
        } else {
            val now = System.nanoTime()
            val rate = ServerTimeEstimate.rate()
            val newest = this.stallHold.serverStep(now)
            val smoothed = ServerTimeEstimate.serverTime()?.let { this.stallHold.serverStepAt(it, now) }
            presentation.stopAhead = this.clientImpact.stopAhead()
            presentation.tick(
                this.presentedRound,
                smoothed,
                newest,
                rate,
                this.clientImpact.pendingFinalStep,
                this::presentationLabel
            )
            StallHoldReport.presented(rate)
            if (presentation.clock.held && !presentation.serverPaused) {
                StallHoldReport.holding(this.id, presentation.clock.presented - (newest ?: this.tickCount).toDouble(), now)
            }
        }
    }

    private fun stepOnce() {
        if (FarProjectileSimulation.isBelowBedrock(this)) {
            this.discard()
            return
        }
        if (!this.level().isClientSide) {
            FlightRoundVisuals.beginStep(this)
        }
        super.tick()
        updateHeading()

        val vec = this.deltaMovement
        val level = this.level()
        val startsInWater = this.isInWater
        var flownFrom: Vec3? = null
        var flownTo: Vec3? = null

        if (!level.isClientSide()) {
            this.ballisticStartPosition = this.position()
            this.ballisticStartVelocity = vec
            this.ballisticExpectedVelocity = null
            this.contactThisStep = false

            val startVec = this.position()
            var endVec = startVec.add(this.deltaMovement)
            val clearTerrain = level is ServerLevel &&
                ProjectileCollisionQueries.inScope(level) &&
                ProjectileClearTerrain.isClear(level, startVec, endVec)

            val result = when {
                clearTerrain -> NativeProjectileSweep.miss(startVec, endVec)
                !this.isPenetrating && !this.beast -> rayTraceNominalBlocks(
                    level,
                    ClipContext(startVec, endVec, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)
                )
                else -> rayTraceBlocks(
                    level,
                    ClipContext(startVec, endVec, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)
                ) { true }
            }

            val fluidResult = if (clearTerrain) {
                result
            } else {
                rayTraceBlocks(
                    level,
                    ClipContext(startVec, endVec, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this),
                    when {
                        this.isPenetrating || this.beast -> Predicate { true }
                        ProjectileConfig.projectilesBreakBlocks() -> IGNORE_LIST.and { input -> !input.`is`(ModTags.Blocks.BULLET_CAN_DESTROY) }
                        else -> IGNORE_LIST
                    }
                )
            }

            this.ballisticEnteredWater = !startsInWater && !clearTerrain && level.getBlockState(fluidResult.blockPos).block === Blocks.WATER

            if (result.type != HitResult.Type.MISS) {
                endVec = result.location
            }

            val bounds = this.boundingBox.expandTowards(this.deltaMovement).inflate(1.0)
            val entityResults = if (level is ServerLevel && NativeProjectileSweep.bodiesAbsent(level, bounds)) {
                emptyList()
            } else {
                this.findEntitiesOnPath(startVec, endVec).also { results ->
                    if (results.size > 1) {
                        ProjectileHitSelection.sortFromStart(results, startVec) { it.hitVec }
                    }
                }
            }

            if (EliteDiagnostics.isEnabled(level)) {
                EliteDiagnostics.record(
                    this,
                    "hitreg",
                    "bullet_sweep",
                    "start",
                    startVec,
                    "clipped_end",
                    endVec,
                    "block",
                    result.type,
                    "contacts",
                    entityResults.size
                )
            }

            ProjectileSweepTraversal.visit(
                entityResults,
                { entityResult ->
                    var entityHit: ExtendedEntityRayTraceResult? = ExtendedEntityRayTraceResult(entityResult)
                    val resEntity = entityResult.entity
                    val shooter = this.shooter
                    if (resEntity is Player && shooter is Player && !shooter.canHarmPlayer(resEntity)) {
                        entityHit = null
                    }

                    var stopsTraversal = false
                    val passedImpact = if (entityHit != null) {
                        this.onHit(entityHit)
                        stopsTraversal = this.takeLastImpactStopsTraversal()
                        this.takeLastImpactPassed()
                    } else {
                        false
                    }

                    if (!stopsTraversal && !this.isRemoved) {
                        if (!this.beast && !passedImpact) {
                            this.bypassArmorRate -= 0.2f
                            if (this.bypassArmorRate < 0.8f && entityHit != null &&
                                (resEntity !is TargetEntity || resEntity.entityData.get(TargetEntity.DOWN_TIME) <= 0) &&
                                (resEntity !is DPSGeneratorEntity || resEntity.entityData.get(DPSGeneratorEntity.DOWN_TIME) <= 0)
                            ) {
                                return@visit false
                            }
                        }
                        true
                    } else {
                        false
                    }
                },
                {
                    if (!this.isRemoved) {
                        this.onHit(result)
                    }
                }
            )

            this.onHitWater(fluidResult.location, fluidResult)
            this.setPos(this.x + vec.x, this.y + vec.y, this.z + vec.z)
        } else {
            val from = this.position()
            val to = from.add(vec)
            val finalStep = this.clientImpact.pendingFinalStep
            val dueFinal = this.clientImpact.takeDueFinal(this.tickCount)
            if (dueFinal != null) {
                this.clientImpact.noteLinger(ClientServerClock.latest)
                this.ballisticCorrection.clear()
                this.clientPresentation()?.clock?.contact(
                    finalStep,
                    dueFinal,
                    if (finalStep == this.tickCount) to else dueFinal
                )
            }

            val stoppedAt = this.clientImpact.point
            if (stoppedAt != null) {
                this.setPos(stoppedAt)
            } else {
                val contact = if (this.ballisticSpawned && this.smoothsBallisticFlight() && !this.beast) {
                    this.clientContact(from, to)
                } else {
                    null
                }
                val predicted = this.clientImpact.predictedFor(this.tickCount)
                val stopAt = this.clientImpact.nearer(from, contact?.point, predicted)
                if (stopAt != null) {
                    val own = contact != null && stopAt === contact.point
                    this.clientImpact.stop(
                        stopAt,
                        own && contact!!.entity != null,
                        this.tickCount,
                        stopAt === predicted,
                        if (own) contact!!.entity?.id ?: -1 else -1,
                        predicted != null
                    )
                    this.clientImpact.noteLinger(ClientServerClock.latest)
                    this.ballisticCorrection.clear()
                    this.clientPresentation()?.clock?.contact(this.tickCount, stopAt, to)
                    this.setPos(stopAt)
                } else {
                    val blend = this.ballisticCorrection.next()
                    this.setPos(if (blend == null) to else to.add(blend))
                    flownFrom = from
                    flownTo = to
                }
            }
        }

        if (this.isRemoved) return
        if (FarProjectileSimulation.isBelowBedrock(this)) {
            this.discard()
            return
        }

        this.deltaMovement = if (flownFrom != null && flownTo != null && this.smoothsBallisticFlight()) {
            this.ballisticStepThrough(flownFrom, flownTo, vec, this.tickCount, startsInWater)
        } else {
            NominalProjectileMotion.afterStep(this.deltaMovement, this.gravity.toDouble())
        }

        val effectiveLife = if (this.fireLevel > 0) {
            10
        } else if (this.farProjectileUsesBulletTtl()) {
            min(this.life, ActiveProjectileReduction.effectiveBulletTtlTicks(level))
        } else {
            this.life
        }
        if (this.tickCount > effectiveLife) {
            val keepFlying = if (this.farProjectileUsesBulletTtl()) {
                false
            } else if (level.isClientSide) {
                this.farProjectileUsesLoadedFlight()
            } else {
                FarProjectileSimulation.ignoresNativeExpiry(this)
            }
            if (!keepFlying) {
                this.discard()
            }
        }

        if (this.fireLevel > 0 && this.dragonBreath && level is ServerLevel) {
            val randomPos = this.tickCount * 0.08 * (Math.random() - 0.5)
            ParticleTool.sendParticle(
                level,
                ParticleTypes.FLAME,
                (this.xo + this.x) / 2 + randomPos,
                (this.yo + this.y) / 2 + randomPos,
                (this.zo + this.z) / 2 + randomPos,
                0,
                this.deltaMovement.x,
                this.deltaMovement.y,
                this.deltaMovement.z,
                max(this.deltaMovement.length() - 1.1 * this.tickCount, 0.2),
                true
            )
        }

        if (level is ServerLevel) {
            val endsInLiquid = isInLiquid(level, this.position())
            if (endsInLiquid) {
                this.deltaMovement = this.deltaMovement.multiply(0.75, 0.75, 0.75)
            }
            this.ballisticExpectedVelocity = this.fluidStep(vec, this.tickCount, this.ballisticEnteredWater, endsInLiquid)
            if (this.isInWater) {
                val l = this.deltaMovement.length()
                var i = 0.0
                while (i < l) {
                    val startPos = Vec3(this.xo, this.yo, this.zo)
                    val pos = startPos.add(this.deltaMovement.normalize().scale(i))
                    ParticleTool.sendParticle(
                        level,
                        ParticleTypes.BUBBLE_COLUMN_UP,
                        pos.x,
                        pos.y,
                        pos.z,
                        1,
                        0.0,
                        0.0,
                        0.0,
                        0.001,
                        true
                    )
                    i++
                }
            }
        }

        if (!this.level().isClientSide) {
            this.lastStepGameTime = this.level().gameTime
            this.notePassedPrediction()
        }

        syncMotion()
        this.predictContactAhead()
        if (!this.level().isClientSide) {
            FlightRoundVisuals.endStep(this)
        }
    }

    override fun syncMotion() {
        if (this.level().isClientSide) return
        when (this.motionSyncMode()) {
            FastThrowableProjectile.MotionSyncMode.NONE -> return
            FastThrowableProjectile.MotionSyncMode.ENTITY_INTERVAL -> {
                val start = this.ballisticStartPosition
                this.ballisticStartPosition = null
                if (this.isRemoved) return
                val deviated = if (start != null) {
                    val expected = checkNotNull(this.ballisticExpectedVelocity) {
                        "${EntityType.getKey(this.type)} step ${this.tickCount} without its expected velocity"
                    }
                    BallisticSync.deviates(start, this.ballisticStartVelocity, this.position(), this.deltaMovement, expected)
                } else {
                    true
                }
                val passed = this.passedPrediction
                this.passedPrediction = null
                if (passed != null) {
                    ServerImpactLookahead.reportWrong(
                        this.level() as ServerLevel,
                        this,
                        passed,
                        this.contactThisStep,
                        deviated,
                        start,
                        null
                    )
                }
                if (!deviated && !this.contactThisStep && passed == null && this.tickCount % 10 != 0) {
                    return
                }
                NetworkTelemetry.recordSystemWork("projectile.motion_correction")
                MinecraftUtil.sendPacketToTrackingThis(this, ClientMotionSyncMessage.ballistic(this))
            }
            FastThrowableProjectile.MotionSyncMode.EVERY_TICK -> {
                NetworkTelemetry.recordSystemWork("projectile.motion_correction")
                MinecraftUtil.sendPacketToTrackingThis(this, ClientMotionSyncMessage(this))
            }
        }
    }

    open fun motionSyncMode(): FastThrowableProjectile.MotionSyncMode {
        return ProjectileProfiles.motionSyncMode(this, FastThrowableProjectile.MotionSyncMode.ENTITY_INTERVAL)
    }

    override fun onHit(result: HitResult) {
        if (result.type != HitResult.Type.MISS && FarProjectileSimulation.isBelowBedrock(this.level(), result.location.y)) {
            this.discard()
            return
        }
        PairedGunImpact.contactStarted(this, result)
        if (result is BlockHitResult && result.type == HitResult.Type.BLOCK) {
            ProjectileCollisionQueries.noteBlockContact(this.level(), result)
        }
        if (!this.level().isClientSide && result.type != HitResult.Type.MISS) {
            this.contactThisStep = true
        }
        val previous = this.presentationImpact
        this.presentationImpact = result.location
        try {
            val pair = PairedGunImpact.prepare(this, result)
            if (pair == null) {
                this.onHitResolved(result)
            } else {
                PairedGunImpact.resolve(
                    pair,
                    result,
                    { (it as ProjectileEntity).onHitResolved(result) },
                    {
                        this.readAdditionalSaveData(it)
                        this.lastImpactPassed = true
                        this.lastImpactStopsTraversal = false
                    }
                )
            }
        } finally {
            this.presentationImpact = previous
        }
    }

    private fun onHitResolved(result: HitResult) {
        this.lastImpactPassed = false
        this.lastImpactStopsTraversal = false
        if (this.retireImpactShrapnel()) return
        if (result.type == HitResult.Type.MISS) return

        if (result is ExtendedEntityRayTraceResult) {
            val entity = result.entity
            if (entity.id == this.shooterId) return
            if (this.shooter is Player && entity.hasIndirectPassenger(this.shooter!!)) return

            OBBHitter.getInstance(this).`sbw$setProjectileContact`(
                ProjectileContact(
                    entity.uuid,
                    this.level().gameTime,
                    result.hitPart ?: OBB.Part.EMPTY
                )
            )
            if (result.hitPart != null && this.level() is ServerLevel && !ProjectileImpactPresentations.ownsMaterialAudio(this)) {
                this.level().playSound(
                    null,
                    BlockPos.containing(result.location),
                    ModSounds.HIT.get(),
                    SoundSource.PLAYERS,
                    1f,
                    1f
                )
            }
        } else {
            OBBHitter.getInstance(this).`sbw$setProjectileContact`(null)
        }

        val legacyEventCancelled = when (result) {
            is ExtendedEntityRayTraceResult -> MinecraftUtil.postEvent(HitEntity(this.shooter, this, result))
            is BlockHitResult -> MinecraftUtil.postEvent(
                HitBlock(
                    result.blockPos,
                    this.level().getBlockState(result.blockPos),
                    result.direction,
                    this.shooter,
                    this,
                    result.location
                )
            )
            else -> false
        }

        if (legacyEventCancelled) {
            this.lastImpactPassed = true
            this.lastImpactStopsTraversal = this.isRemoved
            return
        }

        val context = when (result) {
            is ExtendedEntityRayTraceResult -> ProjectileImpactContext.entity(
                this.shooter,
                this,
                result.entity,
                result.location,
                causeGunFireDamage(this.level().registryAccess(), this, this.shooter)
            )
            is BlockHitResult -> ProjectileImpactContext.block(
                this.shooter,
                this,
                result.location,
                result.blockPos,
                this.level().getBlockState(result.blockPos),
                result.direction
            )
            else -> null
        }

        val resolution = context?.let { ProjectileImpactResolver.resolve(it) } ?: ProjectileImpactResult.defaultResult()
        if (!resolution.continuesDefaultPipeline()) {
            this.lastImpactPassed = resolution.disposition === ProjectileImpactDisposition.PASS
            this.lastImpactStopsTraversal = ProjectileSweepTraversal.stops(resolution)
            if (resolution.consumesProjectile()) {
                if (!this.tntDetonated &&
                    TntBlast.active(this) &&
                    resolution.presentationOutcome != ProjectileImpactPresentationOutcome.RICOCHET
                ) {
                    this.activeImpactResult = resolution
                    try {
                        this.explosionBullet(this, result.location)
                    } finally {
                        this.activeImpactResult = null
                    }
                }
                this.discard()
            }
            return
        }

        resolution.residualDamage?.let { this.damage = it }
        resolution.residualExplosionDamage?.let { this.explosionDamage = it }
        resolution.residualExplosionRadius?.let { this.explosionRadius = it }

        this.activeImpactResult = resolution
        try {
            if (result is BlockHitResult) {
                val level = this.level()
                if (result.type == HitResult.Type.MISS) return
                val resultPos = result.blockPos
                val state = level.getBlockState(resultPos)
                val event = state.block.getSoundType(state, level, resultPos, this).breakSound
                if (!PairedGunImpact.isAdditional(this) && !resolution.suppressesDefaultVisuals()) {
                    level.playSound(
                        null,
                        result.location.x,
                        result.location.y,
                        result.location.z,
                        event,
                        SoundSource.AMBIENT,
                        1.0f,
                        1.0f
                    )
                }
                val hitVec = result.location
                this.onHitBlock(hitVec, result)
                if (this.shouldExplode(resolution)) {
                    this.explosionBullet(this, hitVec)
                }
            }

            if (result is ExtendedEntityRayTraceResult) {
                val entity = result.entity
                this.emitDefaultEntityImpactParticles(entity, result.location)
                if (this.shouldExplode(resolution)) {
                    this.explosionBullet(this, result.location)
                }
                this.onHitEntity(entity, result)
                entity.invulnerableTime = 0
            }
        } finally {
            this.activeImpactResult = null
        }
    }

    private fun takeLastImpactPassed(): Boolean {
        val passed = this.lastImpactPassed
        this.lastImpactPassed = false
        return passed
    }

    private fun takeLastImpactStopsTraversal(): Boolean {
        val stopsTraversal = this.lastImpactStopsTraversal
        this.lastImpactStopsTraversal = false
        return stopsTraversal
    }

    private fun emitDefaultEntityImpactParticles(entity: Entity, location: Vec3) {
        val level = this.level()
        if (!PairedGunImpact.isAdditional(this) &&
            this.activeImpactResult?.suppressesDefaultVisuals() != true &&
            level is ServerLevel &&
            entity is OBBEntity &&
            !entity.enableAABB()
        ) {
            ParticleTool.sendParticle(
                level,
                ModParticleTypes.FIRE_STAR.get(),
                location.x,
                location.y,
                location.z,
                2,
                0.0,
                0.0,
                0.0,
                0.2,
                false
            )
            ParticleTool.sendParticle(
                level,
                ParticleTypes.SMOKE,
                location.x,
                location.y,
                location.z,
                2,
                0.0,
                0.0,
                0.0,
                0.01,
                false
            )
        }
    }

    // 脱靶（
    private fun getRings(direction: Direction, hitVec: Vec3): Int {
        val x = abs(Mth.frac(hitVec.x) - 0.5)
        val y = abs(Mth.frac(hitVec.y) - 0.5)
        val z = abs(Mth.frac(hitVec.z) - 0.5)
        val axis = direction.axis
        val v = when (axis) {
            Direction.Axis.Y -> max(x, z)
            Direction.Axis.Z -> max(x, y)
            else -> max(y, z)
        }
        return max(1, ceil(10.0 * ((0.5 - v) / 0.5).coerceIn(0.0, 1.0)).toInt())
    }

    open fun recordHitScore(direction: Direction, hitVec: Vec3) {
        val shooter = this.shooter ?: return
        val score = getRings(direction, hitVec)
        val distance = shooter.position().distanceTo(hitVec)
        if (shooter is Player) {
            if (!PairedGunImpact.isAdditional(this)) {
                shooter.displayClientMessage(
                    Component.literal(score.toString())
                        .append(Component.translatable("tips.superbwarfare.shoot.rings"))
                        .append(Component.literal(" " + format1D(distance, "m"))),
                    false
                )
            }
            if (shooter is ServerPlayer && !PairedGunImpact.isAdditional(this)) {
                MinecraftUtil.sendPacketTo(
                    shooter,
                    ClientboundSoundPacket(
                        if (score == 10) Holder.direct(ModSounds.HEADSHOT.get()) else Holder.direct(ModSounds.INDICATION.get()),
                        SoundSource.PLAYERS,
                        shooter.x,
                        shooter.y,
                        shooter.z,
                        1f,
                        1f,
                        shooter.level().random.nextLong()
                    )
                )
                MinecraftUtil.sendPacketTo(shooter, ClientIndicatorMessage(if (score == 10) 1 else 0, 5))
            }

            val stack = shooter.offhandItem
            if (stack.`is`(ModItems.TRANSCRIPT.get())) {
                val size = 10
                val tags = stack.getOrCreateTag().getList("Scores", Tag.TAG_COMPOUND.toInt())
                val queue: Queue<CompoundTag> = ArrayDeque()
                for (i in 0 until tags.size) {
                    queue.add(tags.getCompound(i))
                }
                val tag = CompoundTag()
                tag.putInt("Score", score)
                tag.putDouble("Distance", distance)
                queue.offer(tag)
                while (queue.size > size) {
                    queue.poll()
                }
                val newTags = ListTag()
                newTags.addAll(queue)
                stack.getOrCreateTag().put("Scores", newTags)
            }
        }
    }

    protected fun onHitWater(location: Vec3, result: BlockHitResult) {
        val level = this.level()
        if (level is ServerLevel) {
            val pos = result.blockPos
            val state = this.level().getBlockState(pos)

            if (state.block != Blocks.WATER && state.block != Blocks.LAVA) {
                return
            }

            val face = result.direction
            val dir = Vec3(face.stepX.toDouble(), face.stepY.toDouble(), face.stepZ.toDouble())
                .add(this.deltaMovement.normalize().scale(-0.1))

            if (state.block === Blocks.WATER) {
                if (!this.isInWater) {
                    val particleData = CustomCloudOption(1f, 1f, 1f, 80, 0.5f, 1f, false, false)
                    for (i in 0 until 10) {
                        val vec3 = randomVec(dir, 40.0)
                        ParticleTool.sendParticle(
                            level,
                            particleData,
                            location.x + 0.12 * i * dir.x,
                            location.y + 0.12 * i * dir.y,
                            location.z + 0.12 * i * dir.z,
                            0,
                            vec3.x,
                            vec3.y,
                            vec3.z,
                            15.0,
                            true
                        )
                    }
                    ParticleTool.spawnBulletHitWaterParticles(level, location)
                    level.playSound(
                        null,
                        BlockPos(location.x.toInt(), location.y.toInt(), location.z.toInt()),
                        ModSounds.HIT_WATER.get(),
                        SoundSource.BLOCKS,
                        1.0f,
                        1.0f
                    )

                    val l = this.deltaMovement.length()
                    var i = 0.0
                    while (i < l) {
                        val p = location.add(this.deltaMovement.normalize().scale(i))
                        ParticleTool.sendParticle(
                            level,
                            ParticleTypes.BUBBLE_COLUMN_UP,
                            p.x,
                            p.y,
                            p.z,
                            1,
                            0.0,
                            0.0,
                            0.0,
                            0.001,
                            false
                        )
                        i++
                    }
                    this.deltaMovement = this.deltaMovement.multiply(0.1, 0.1, 0.1)
                }
            } else if (state.block === Blocks.LAVA && !this.isInLava) {
                val particleData = BlockParticleOption(ParticleTypes.BLOCK, state)
                for (i in 0 until 7) {
                    val vec3 = randomVec(dir, 20.0)
                    ParticleTool.sendParticle(
                        level,
                        particleData,
                        location.x + 0.1 * i * dir.x,
                        location.y + 0.1 * i * dir.y,
                        location.z + 0.1 * i * dir.z,
                        0,
                        vec3.x,
                        vec3.y,
                        vec3.z,
                        10.0,
                        true
                    )
                }
                ParticleTool.sendParticle(
                    level,
                    ParticleTypes.LAVA,
                    location.x,
                    location.y,
                    location.z,
                    4,
                    0.0,
                    0.0,
                    0.0,
                    0.6,
                    true
                )
                level.playSound(
                    null,
                    BlockPos(location.x.toInt(), location.y.toInt(), location.z.toInt()),
                    SoundEvents.LAVA_POP,
                    SoundSource.BLOCKS,
                    1.0f,
                    1.0f
                )
                this.discard()
            }
        }
    }

    protected fun onHitBlock(location: Vec3, result: BlockHitResult) {
        val level = this.level()
        if (level is ServerLevel) {
            val pos = result.blockPos
            val face = result.direction
            val state = this.level().getBlockState(pos)

            val dir = Vec3(face.stepX.toDouble(), face.stepY.toDouble(), face.stepZ.toDouble())
            val suppressDefaultVisuals = PairedGunImpact.isAdditional(this) || this.activeImpactResult?.suppressesDefaultVisuals() == true

            if (this.beast) {
                if (!suppressDefaultVisuals) {
                    ParticleTool.sendParticle(
                        level,
                        ParticleTypes.END_ROD,
                        location.x,
                        location.y,
                        location.z,
                        15,
                        0.1,
                        0.1,
                        0.1,
                        0.05,
                        true
                    )
                }
            } else {
                if (!suppressDefaultVisuals) {
                    val bulletDecalOption = if (this.entityData.get(COLOR_R) == DEFAULT_R &&
                        this.entityData.get(COLOR_G) == DEFAULT_G &&
                        this.entityData.get(COLOR_B) == DEFAULT_B
                    ) {
                        BulletDecalOption(result.direction, result.blockPos)
                    } else {
                        BulletDecalOption(
                            result.direction,
                            result.blockPos,
                            this.entityData.get(COLOR_R),
                            this.entityData.get(COLOR_G),
                            this.entityData.get(COLOR_B)
                        )
                    }
                    ParticleTool.sendParticle(
                        level,
                        bulletDecalOption,
                        location.x,
                        location.y,
                        location.z,
                        1,
                        0.0,
                        0.0,
                        0.0,
                        0.0,
                        true
                    )
                    summonVectorParticle(level, state, location, dir)
                }

                this.discard()
            }

            if (!suppressDefaultVisuals) {
                level.playSound(
                    null,
                    BlockPos(location.x.toInt(), location.y.toInt(), location.z.toInt()),
                    ModSounds.LAND.get(),
                    SoundSource.BLOCKS,
                    1.0f,
                    1.0f
                )
            }
        }
    }

    open fun summonVectorParticle(serverLevel: ServerLevel, state: BlockState, pos: Vec3, dir: Vec3) {
        ParticleTool.sendParticle(
            serverLevel,
            ImpactDebrisOption(state, dir, IMPACT_DEBRIS_SPEED),
            pos.x,
            pos.y,
            pos.z,
            7,
            0.05,
            0.05,
            0.05,
            0.0,
            true
        )

        for (i in 0 until 3) {
            val vec3 = randomVec(dir, 20.0)
            ParticleTool.sendParticle(
                serverLevel,
                ParticleTypes.SMOKE,
                pos.x,
                pos.y,
                pos.z,
                0,
                vec3.x,
                vec3.y,
                vec3.z,
                0.05,
                true
            )
        }
        val soundType = state.soundType
        if (soundType === SoundType.METAL || soundType === SoundType.ANVIL || soundType === SoundType.CHAIN || soundType === SoundType.COPPER || soundType === SoundType.NETHERITE_BLOCK) {
            serverLevel.playSound(null, pos.x, pos.y, pos.z, ModSounds.HIT.get(), SoundSource.BLOCKS, 2f, 1f)
            for (i in 0 until 3) {
                val vec3 = randomVec(dir, 80.0)
                ParticleTool.sendParticle(
                    serverLevel,
                    ModParticleTypes.FIRE_STAR.get(),
                    pos.x,
                    pos.y,
                    pos.z,
                    0,
                    vec3.x,
                    vec3.y,
                    vec3.z,
                    0.2 + 0.1 * Math.random(),
                    true
                )
            }
        }
    }

    fun randomVec(vec3: Vec3, spread: Double): Vec3 {
        return vec3.normalize().add(
            this.random.triangle(0.0, 0.0172275 * spread),
            this.random.triangle(0.0, 0.0172275 * spread),
            this.random.triangle(0.0, 0.0172275 * spread)
        )
    }

    protected fun onHitEntity(entity: Entity?, result: ExtendedEntityRayTraceResult) {
        if (entity == null) return
        var target = entity
        val headshot = result.isHeadshot
        val legShot = result.isLegShot
        if (target is PartEntity<*>) {
            target = target.parent
        }

        if (target is LivingEntity) {
            if (!PairedGunImpact.isAdditional(this)) {
                target.level().playSound(
                    null,
                    target.onPos,
                    ModSounds.MELEE_HIT.get(),
                    SoundSource.PLAYERS,
                    1f,
                    (2 * Math.random() - 1).toFloat() * 0.1f + 1.0f
                )
            }
            if (this.beast) {
                beastKill(this.shooter, target)
                return
            }
        }

        this.damage *= (this.deltaMovement.length() / this.velocity).coerceIn(0.0, 1.0).toFloat()

        val shooter = this.shooter
        if (headshot) {
            if (shooter is ServerPlayer && !PairedGunImpact.isAdditional(this)) {
                MinecraftUtil.sendPacketTo(
                    shooter,
                    ClientboundSoundPacket(
                        Holder.direct(ModSounds.HEADSHOT.get()),
                        SoundSource.PLAYERS,
                        shooter.x,
                        shooter.y,
                        shooter.z,
                        1f,
                        1f,
                        shooter.level().random.nextLong()
                    )
                )
                MinecraftUtil.sendPacketTo(shooter, ClientIndicatorMessage(1, 5))
            }
            performOnHit(target, this.damage, true, this.knockback.toDouble())
        } else {
            if (shooter is ServerPlayer && !PairedGunImpact.isAdditional(this)) {
                MinecraftUtil.sendPacketTo(
                    shooter,
                    ClientboundSoundPacket(
                        Holder.direct(ModSounds.INDICATION.get()),
                        SoundSource.PLAYERS,
                        shooter.x,
                        shooter.y,
                        shooter.z,
                        1f,
                        1f,
                        shooter.level().random.nextLong()
                    )
                )
                MinecraftUtil.sendPacketTo(shooter, ClientIndicatorMessage(0, 5))
            }
            if (legShot) {
                if (target is LivingEntity) {
                    if (target is Player && target.isCreative) {
                        return
                    }
                    if (!target.level().isClientSide()) {
                        target.addEffect(MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 2, false, false))
                    }
                }
                this.damage *= this.legShot
            }
            performOnHit(target, this.damage, false, this.knockback.toDouble())
        }

        if (!this.mobEffects.isEmpty() && target is LivingEntity) {
            for (instance in this.mobEffects) {
                target.addEffect(instance, this.shooter)
            }
        }

        this.discard()
    }

    open fun performOnHit(entity: Entity, damage: Float, headshot: Boolean, knockback: Double) {
        if (entity is LivingEntity) {
            if (this.forceKnockback) {
                entity.addDeltaMovement(
                    this.deltaMovement.multiply(1.0, 0.0, 1.0).normalize().scale(knockback)
                )
                performDamage(entity, damage, headshot)
            } else {
                val knockbackEntity = ICustomKnockback.getInstance(entity)
                knockbackEntity.`superbWarfare$setKnockbackStrength`(knockback)
                performDamage(entity, damage, headshot)
                knockbackEntity.`superbWarfare$resetKnockbackStrength`()
            }
        } else {
            performDamage(entity, damage, headshot)
        }
    }

    private fun shouldExplode(resolution: ProjectileImpactResult): Boolean {
        return if (TntBlast.active(this)) {
            !this.tntDetonated
        } else {
            this.explosionDamage > 0 && !resolution.suppressesDefaultExplosion()
        }
    }

    protected fun explosionBullet(projectile: Entity, hitVec: Vec3) {
        if (FarProjectileSimulation.isBelowBedrock(this.level(), hitVec.y) || FarProjectileSimulation.isBelowBedrock(this)) {
            this.discard()
            return
        }
        val kg = TntEquivalents.resolve(projectile)
        if (TntBlast.active(kg)) {
            if (this.tntDetonated) return
            this.tntDetonated = true
        }
        CustomExplosion.Builder(projectile)
            .attacker(this.shooter)
            .damage(this.explosionDamage)
            .radius(this.explosionRadius)
            .position(hitVec)
            .emitFx(!PairedGunImpact.isAdditional(this) && this.activeImpactResult?.suppressesDefaultVisuals() != true)
            .tntEquivalent(kg)
            .explode()
    }

    override fun suppressesNativeVehicleModuleDamage(): Boolean {
        return this.activeImpactResult?.suppressesNativeModuleDamage() == true
    }

    override fun setDamage(damage: Float) {
        this.damage = damage
    }

    fun getDamage(): Float = this.damage

    override fun shoot(living: LivingEntity?, vecX: Double, vecY: Double, vecZ: Double, velocity: Float, spread: Float) {
        val vec3 = Vec3(vecX, vecY, vecZ).normalize().add(
            this.random.triangle(0.0, 0.0172275 * spread),
            this.random.triangle(0.0, 0.0172275 * spread),
            this.random.triangle(0.0, 0.0172275 * spread)
        ).scale(velocity.toDouble())
        this.deltaMovement = vec3
        val d0 = vec3.horizontalDistance()
        this.yRot = (Mth.atan2(vec3.x, vec3.z) * (180.0 / PI)).toFloat()
        this.xRot = (Mth.atan2(vec3.y, d0) * (180.0 / PI)).toFloat()
        this.yRotO = this.yRot
        this.xRotO = this.xRot
    }

    override fun updateHeading() {
        val horizontalDistance = this.deltaMovement.horizontalDistance()
        this.yRot = (Mth.atan2(this.deltaMovement.x, this.deltaMovement.z) * (180.0 / PI)).toFloat()
        this.xRot = (Mth.atan2(this.deltaMovement.y, horizontalDistance) * (180.0 / PI)).toFloat()
        this.yRotO = this.yRot
        this.xRotO = this.xRot
    }

    private fun performDamage(entity: Entity, damage: Float, isHeadshot: Boolean) {
        val rate = this.bypassArmorRate.coerceIn(0f, 1f)
        val normalDamage = damage * (1 - rate).coerceIn(0f, 1f)
        val absoluteDamage = damage * rate.coerceIn(0f, 1f)

        entity.invulnerableTime = 0

        val headShotModifier = if (isHeadshot) this.headShot else 1f
        if (absoluteDamage > 0) {
            entity.forceHurt(
                if (isHeadshot) {
                    causeGunFireHeadshotAbsoluteDamage(this.level().registryAccess(), this, this.shooter)
                } else {
                    causeGunFireAbsoluteDamage(this.level().registryAccess(), this, this.shooter)
                },
                absoluteDamage * headShotModifier
            )
            entity.invulnerableTime = 0
            if (entity is VehicleEntity && this.bypassArmorRate > 1f) {
                entity.hurt(
                    causeGunFireAbsoluteDamage(this.level().registryAccess(), this, this.shooter),
                    (absoluteDamage * (this.bypassArmorRate - 1) * 0.5f * VehicleWeaponDamagePolicy.scale(this)).toFloat()
                )
            }
        }
        if (normalDamage > 0) {
            entity.forceHurt(
                if (isHeadshot) {
                    causeGunFireHeadshotDamage(this.level().registryAccess(), this, this.shooter)
                } else {
                    causeGunFireDamage(this.level().registryAccess(), this, this.shooter)
                },
                normalDamage * headShotModifier
            )
            entity.invulnerableTime = 0
        }
    }

    override fun setGravity(gravity: Float) {
        this.gravity = gravity
    }

    override fun setExplosionDamage(explosionDamage: Float) {
        this.explosionDamage = explosionDamage
    }

    override fun setExplosionRadius(radius: Float) {
        this.explosionRadius = radius
    }

    /**
     * Builders
     */
    fun shooter(shooter: Entity?): ProjectileEntity {
        this.shooter = shooter
        this.owner = shooter
        return this
    }

    fun damage(damage: Float): ProjectileEntity {
        this.damage = damage
        return this
    }

    fun velocity(velocity: Float): ProjectileEntity {
        this.velocity = velocity
        return this
    }

    fun headShot(headShot: Float): ProjectileEntity {
        this.headShot = headShot
        return this
    }

    fun legShot(legShot: Float): ProjectileEntity {
        this.legShot = legShot
        return this
    }

    fun beast(): ProjectileEntity {
        this.beast = true
        return this
    }

    fun fireBullet(fireLevel: Int, dragonBreath: Boolean): ProjectileEntity {
        this.fireLevel = fireLevel
        this.dragonBreath = dragonBreath
        return this
    }

    fun zoom(zoom: Boolean): ProjectileEntity {
        this.isZoom = zoom
        return this
    }

    fun bypassArmorRate(bypassArmorRate: Float): ProjectileEntity {
        this.bypassArmorRate = bypassArmorRate
        return this
    }

    fun effect(mobEffectInstances: List<MobEffectInstance>): ProjectileEntity {
        this.mobEffects.addAll(mobEffectInstances)
        return this
    }

    fun tracerRgb(): FloatArray {
        return floatArrayOf(
            this.entityData.get(COLOR_R),
            this.entityData.get(COLOR_G),
            this.entityData.get(COLOR_B)
        )
    }

    fun gravityPerTick(): Float = this.gravity

    fun presentationLifetime(): Int {
        return (if (this.fireLevel > 0) 11 else this.life + 1).coerceIn(1, 12000)
    }

    fun setRGB(rgb: FloatArray) {
        this.entityData.set(COLOR_R, rgb[0])
        this.entityData.set(COLOR_G, rgb[1])
        this.entityData.set(COLOR_B, rgb[2])
    }

    fun knockback(knockback: Float): ProjectileEntity {
        this.knockback = knockback
        return this
    }

    fun forceKnockback(): ProjectileEntity {
        this.forceKnockback = true
        return this
    }

    fun setGunItemId(stack: ItemStack): ProjectileEntity {
        this.gunItemId = stack.descriptionId
        return this
    }

    fun setGunItemId(id: String?): ProjectileEntity {
        this.gunItemId = id
        return this
    }

    fun markImpactShrapnel(): ProjectileEntity {
        this.impactShrapnel = true
        this.entityData.set(IMPACT_SHRAPNEL, true)
        this.entityData.set(IMPACT_SHRAPNEL_LIFE, this.life.coerceIn(1, 16))
        this.retireImpactShrapnel()
        return this
    }

    private fun retireImpactShrapnel(): Boolean {
        if (!this.level().isClientSide && this.isImpactShrapnel()) {
            this.discard()
            return true
        }
        return false
    }

    fun isImpactShrapnel(): Boolean {
        return this.impactShrapnel || (this.entityData != null && this.entityData.get(IMPACT_SHRAPNEL))
    }

    fun impactShrapnelLifetime(): Int = this.entityData.get(IMPACT_SHRAPNEL_LIFE)

    override fun setLife(life: Int) {
        this.life = life
        if (this.isImpactShrapnel()) {
            this.entityData.set(IMPACT_SHRAPNEL_LIFE, life.coerceIn(1, 16))
        }
    }

    companion object {
        private const val PROJECTILE_DATA_TAG = "SbwProjectileData"
        private const val IMPACT_DEBRIS_SPEED = 0.26

        @JvmField
        val COLOR_R: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(ProjectileEntity::class.java, EntityDataSerializers.FLOAT)

        @JvmField
        val COLOR_G: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(ProjectileEntity::class.java, EntityDataSerializers.FLOAT)

        @JvmField
        val COLOR_B: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(ProjectileEntity::class.java, EntityDataSerializers.FLOAT)

        @JvmField
        val IMPACT_SHRAPNEL: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(ProjectileEntity::class.java, EntityDataSerializers.BOOLEAN)

        @JvmField
        val IMPACT_SHRAPNEL_LIFE: EntityDataAccessor<Int> =
            SynchedEntityData.defineId(ProjectileEntity::class.java, EntityDataSerializers.INT)

        private val PROJECTILE_TARGETS =
            Predicate { input: Entity? -> input != null && input.isPickable && !input.isSpectator && input.isAlive }
        private val IGNORE_LIST = Predicate { input: BlockState ->
            input.`is`(ModTags.Blocks.BULLET_IGNORE) && !(input.`is`(Blocks.IRON_DOOR) || input.`is`(Blocks.IRON_TRAPDOOR))
        }

        // 子弹的颜色
        const val DEFAULT_R: Float = 1.0f
        const val DEFAULT_G: Float = 222 / 255f
        const val DEFAULT_B: Float = 39 / 255f

        @JvmStatic
        fun rayTraceNominalBlocks(world: Level, context: ClipContext): BlockHitResult {
            return rayTraceBlocks(world, context, nominalBlockIgnorePredicate())
        }

        @JvmStatic
        fun rayTraceNominalCell(world: Level, context: ClipContext, blockPos: BlockPos): BlockHitResult? {
            return rayTraceCell(world, context, blockPos, nominalBlockIgnorePredicate())
        }

        @JvmStatic
        internal fun rayTraceAcceptedNominalCell(
            world: Level,
            context: ClipContext,
            blockPos: BlockPos,
            blockState: BlockState,
            fluidState: FluidState
        ): BlockHitResult? {
            return clipAcceptedCell(world, context, blockPos, blockState, fluidState)
        }

        @JvmStatic
        fun isNominalBlockIgnored(blockState: BlockState): Boolean {
            return nominalBlockIgnorePredicate().test(blockState)
        }

        private fun nominalBlockIgnorePredicate(): Predicate<BlockState> {
            return if (ProjectileConfig.projectilesBreakBlocks()) {
                IGNORE_LIST.and { input -> !input.`is`(ModTags.Blocks.BULLET_CAN_DESTROY) }
            } else {
                IGNORE_LIST
            }
        }

        @JvmStatic
        fun rayTraceBlocks(
            world: Level,
            context: ClipContext,
            ignorePredicate: Predicate<BlockState>
        ): BlockHitResult {
            return performRayTrace(
                context,
                { rayTraceContext, blockPos -> rayTraceCell(world, rayTraceContext, blockPos, ignorePredicate) },
                { rayTraceContext ->
                    val vec3 = rayTraceContext.from.subtract(rayTraceContext.to)
                    BlockHitResult.miss(
                        rayTraceContext.to,
                        Direction.getNearest(vec3.x, vec3.y, vec3.z),
                        BlockPos.containing(rayTraceContext.to)
                    )
                }
            )
        }

        private fun rayTraceCell(
            world: Level,
            context: ClipContext,
            blockPos: BlockPos,
            ignorePredicate: Predicate<BlockState>
        ): BlockHitResult? {
            val blockState = world.getBlockState(blockPos)
            if (ignorePredicate.test(blockState)) return null
            val fluidState = world.getFluidState(blockPos)
            return clipAcceptedCell(world, context, blockPos, blockState, fluidState)
        }

        private fun clipAcceptedCell(
            world: Level,
            context: ClipContext,
            blockPos: BlockPos,
            blockState: BlockState,
            fluidState: FluidState
        ): BlockHitResult? {
            val startVec = context.from
            val endVec = context.to
            val blockShape = context.getBlockShape(blockState, world, blockPos)
            val blockResult = world.clipWithInteractionOverride(startVec, endVec, blockPos, blockShape, blockState)
            val fluidShape = context.getFluidShape(fluidState, world, blockPos)
            val fluidResult = fluidShape.clip(startVec, endVec, blockPos)
            val blockDistance = blockResult?.location?.let { context.from.distanceToSqr(it) } ?: Double.MAX_VALUE
            val fluidDistance = fluidResult?.location?.let { context.from.distanceToSqr(it) } ?: Double.MAX_VALUE
            return if (blockDistance <= fluidDistance) blockResult else fluidResult
        }

        private fun <T> performRayTrace(
            context: ClipContext,
            hitFunction: BiFunction<ClipContext, BlockPos, T?>,
            function: Function<ClipContext, T>
        ): T {
            val startVec = context.from
            val endVec = context.to
            if (startVec != endVec) {
                val startX = Mth.lerp(-0.0000001, endVec.x, startVec.x)
                val startY = Mth.lerp(-0.0000001, endVec.y, startVec.y)
                val startZ = Mth.lerp(-0.0000001, endVec.z, startVec.z)
                val endX = Mth.lerp(-0.0000001, startVec.x, endVec.x)
                val endY = Mth.lerp(-0.0000001, startVec.y, endVec.y)
                val endZ = Mth.lerp(-0.0000001, startVec.z, endVec.z)
                var blockX = Mth.floor(endX)
                var blockY = Mth.floor(endY)
                var blockZ = Mth.floor(endZ)
                val mutablePos = MutableBlockPos(blockX, blockY, blockZ)
                val t = hitFunction.apply(context, mutablePos)
                if (t != null) {
                    return t
                }

                val deltaX = startX - endX
                val deltaY = startY - endY
                val deltaZ = startZ - endZ
                val signX = Mth.sign(deltaX)
                val signY = Mth.sign(deltaY)
                val signZ = Mth.sign(deltaZ)
                val d9 = if (signX == 0) Double.MAX_VALUE else signX.toDouble() / deltaX
                val d10 = if (signY == 0) Double.MAX_VALUE else signY.toDouble() / deltaY
                val d11 = if (signZ == 0) Double.MAX_VALUE else signZ.toDouble() / deltaZ
                var d12 = d9 * (if (signX > 0) 1 - Mth.frac(endX) else Mth.frac(endX))
                var d13 = d10 * (if (signY > 0) 1 - Mth.frac(endY) else Mth.frac(endY))
                var d14 = d11 * (if (signZ > 0) 1 - Mth.frac(endZ) else Mth.frac(endZ))

                while (d12 <= 1 || d13 <= 1 || d14 <= 1) {
                    if (d12 < d13) {
                        if (d12 < d14) {
                            blockX += signX
                            d12 += d9
                        } else {
                            blockZ += signZ
                            d14 += d11
                        }
                    } else if (d13 < d14) {
                        blockY += signY
                        d13 += d10
                    } else {
                        blockZ += signZ
                        d14 += d11
                    }

                    val t1 = hitFunction.apply(context, mutablePos.set(blockX, blockY, blockZ))
                    if (t1 != null) {
                        return t1
                    }
                }
            }
            return function.apply(context)
        }
    }
}
