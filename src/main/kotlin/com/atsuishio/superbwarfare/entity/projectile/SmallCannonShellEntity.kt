package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.api.aircraft.AircraftProximityIndex
import com.atsuishio.superbwarfare.api.projectile.FarProjectileSimulation
import com.atsuishio.superbwarfare.api.projectile.NativeProjectileSweep
import com.atsuishio.superbwarfare.api.projectile.PairedGunImpact
import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.RoundManager
import com.atsuishio.superbwarfare.api.projectile.WarheadFragmentPolicy
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes.causeProjectileHitDamage
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents
import com.atsuishio.superbwarfare.tools.forceHurt
import com.atsuishio.superbwarfare.tools.MinecraftUtil.sendPacketTo
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.level.Explosion
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BellBlock
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3
import kotlin.math.max

open class SmallCannonShellEntity(type: EntityType<out SmallCannonShellEntity>, level: Level) :
    FastThrowableProjectile(type, level), PairedGunImpact.Carrier {
    private var gunGroup: PairedGunImpact.Group? = null
    private var aa = false
    private var proximityFuzeRadius: Float = 0f
    private var proximityArmDistance: Float = 15.0f
    private var distanceTraveled: Double = 0.0

    init {
        this.noCulling = true
        this.damageValue = 40f
        this.explosionDamageValue = 80f
        this.explosionRadiusValue = 5f
    }

    override fun gunImpactGroup(): PairedGunImpact.Group? = this.gunGroup

    override fun setGunImpactGroup(group: PairedGunImpact.Group?) {
        this.gunGroup = group
    }

    override fun farProjectileUsesBulletTtl(): Boolean = true

    override fun farProjectileUsesLoadedFlight(): Boolean = true

    override fun farProjectileMaximumLifetimeTicks(): Int = 160

    override fun farProjectileLookAheadTicks(): Int = if (!this.aa && this.proximityFuzeRadius <= 0f) 0 else 1

    override fun getDefaultItem(): Item {
        return ModItems.SMALL_SHELL_AP.get()
    }

    override fun addAdditionalSaveData(compound: CompoundTag) {
        super.addAdditionalSaveData(compound)
        compound.putFloat("Damage", this.damageValue)
        compound.putFloat("ExplosionDamage", this.explosionDamageValue)
        compound.putFloat("Radius", this.explosionRadiusValue)
        compound.putInt("Life", this.lifeValue)
        compound.putInt("Durability", this.durability)
        compound.putBoolean("AA", this.aa)
        if (this.proximityFuzeRadius > 0f) {
            compound.putFloat("ProximityFuzeRadius", this.proximityFuzeRadius)
            compound.putFloat("ProximityArmDistance", this.proximityArmDistance)
            compound.putDouble("DistanceTraveled", this.distanceTraveled)
        }
        PairedGunImpact.saveCompanion(this, compound)
    }

    override fun readAdditionalSaveData(compound: CompoundTag) {
        super.readAdditionalSaveData(compound)
        compound.readIfPresent("AA") { this@SmallCannonShellEntity.aa = getBoolean(it) }
        compound.readIfPresent("ProximityFuzeRadius") { this@SmallCannonShellEntity.proximityFuzeRadius = getFloat(it) }
        compound.readIfPresent("ProximityArmDistance") { this@SmallCannonShellEntity.proximityArmDistance = getFloat(it) }
        compound.readIfPresent("DistanceTraveled") { this@SmallCannonShellEntity.distanceTraveled = getDouble(it) }
        PairedGunImpact.loadCompanion(this, compound)
    }

    override fun onHitEntity(result: EntityHitResult) {
        super.onHitEntity(result)
        val entity = result.entity
        val owner = this.owner
        if (owner != null && owner.vehicle != null && entity == owner.vehicle) return
        if (this.level() is ServerLevel) {
            entity.forceHurt(causeProjectileHitDamage(this.level().registryAccess(), this, owner), damageValue)

            if (entity is LivingEntity) {
                entity.invulnerableTime = 0
            }

            if (this.tickCount > 0) {
                causeExplode(result.getLocation(), true)
            }
            this.discard()
        }
    }

    public override fun onHitBlock(blockHitResult: BlockHitResult) {
        super.onHitBlock(blockHitResult)
        val resultPos = blockHitResult.blockPos
        val state = this.level().getBlockState(resultPos)

        if (this.level() is ServerLevel) {
            val hardness = this.level().getBlockState(resultPos).block.defaultDestroyTime()
            if (hardness != -1f) {
                if (ExplosionConfig.extraBlockEffects() &&
                    Math.random() < (1.0 - (hardness / 50.0)).coerceIn(0.1, 1.0) &&
                    !ProjectileProfiles.suppressesVehicleBlockDamage(this)
                ) {
                    this.level().destroyBlock(resultPos, true)
                }
            }
        }

        val block = state.block
        if (block is BellBlock) {
            block.attemptToRing(this.level(), resultPos, blockHitResult.direction)
        }
        if (this.level() is ServerLevel) {
            causeExplode(blockHitResult.getLocation(), false)
        }
        this.discard()
    }

    private fun causeExplode(vec3: Vec3, hitEntity: Boolean, proximityAirburst: Boolean = false) {
        if (FarProjectileSimulation.isBelowBedrock(this.level(), vec3.y) || FarProjectileSimulation.isBelowBedrock(this)) {
            this.discard()
            return
        }
        val builder = CustomExplosion.Builder(this)
            .attacker(this.owner)
            .damage(explosionDamageValue)
            .radius(explosionRadiusValue)
            .position(vec3)
            .withParticleType(explosionParticleType(explosionRadiusValue))
            .destroyBlock {
                if (!hitEntity && !proximityAirburst) {
                    if (ExplosionConfig.explosionsBreakBlocks()) Explosion.BlockInteraction.DESTROY else Explosion.BlockInteraction.KEEP
                } else {
                    Explosion.BlockInteraction.KEEP
                }
            }
            .damageMultiplier(1.25f)
            .emitFx(this.shouldEmitDefaultImpactFx())
            .tntEquivalent(TntEquivalents.resolve(this))
        if (proximityAirburst) {
            builder.fragmentPattern(
                WarheadFragmentPolicy.Pattern.FORWARD_CONE,
                this.deltaMovement,
                WarheadFragmentPolicy(
                    48,
                    max(this.proximityFuzeRadius.toDouble() * 1.5, 8.0).coerceIn(1.0, 32.0),
                    max(this.explosionDamageValue * 0.25f, 12.0f).coerceAtMost(1000.0f),
                    4,
                    WarheadFragmentPolicy.Pattern.FORWARD_CONE
                )
            )
        }
        builder.explode()
    }

    override fun tick() {
        val sweepStart = this.position()
        super.tick()
        if (this.isRemoved) return

        val sweepEnd = this.position()
        val step = sweepEnd.distanceTo(sweepStart)
        if (step.isFinite()) {
            this.distanceTraveled += step
        }

        smallTrail()
        if (!this.level().isClientSide && this.proximityFuzeRadius > 0f && this.distanceTraveled >= this.proximityArmDistance) {
            if (checkAircraftProximityFuze(sweepStart, sweepEnd)) {
                return
            }
        }
        if (aa) {
            crushProjectile(sweepStart, sweepEnd)
        }
        enforceRangeCap()
    }

    private fun checkAircraftProximityFuze(sweepStart: Vec3, sweepEnd: Vec3): Boolean {
        val serverLevel = this.level() as? ServerLevel ?: return false
        val radius = this.proximityFuzeRadius.toDouble()
        if (!radius.isFinite() || radius <= 0.0) return false

        val shooterVehicle = this.owner?.rootVehicle
        var bestHit: AircraftProximityIndex.ProximityHit? = null
        AircraftProximityIndex.forEachAirborne(serverLevel) { aircraft ->
            if (aircraft === shooterVehicle) return@forEachAirborne
            val shift = Vec3(aircraft.x - aircraft.xo, aircraft.y - aircraft.yo, aircraft.z - aircraft.zo)
            val validShift = if (shift.lengthSqr() <= 400.0) shift else Vec3.ZERO
            val hit = AircraftProximityIndex.sweptProximityCpa(
                sweepStart,
                sweepEnd,
                aircraft.boundingBox,
                validShift,
                radius
            ) ?: return@forEachAirborne
            if (bestHit == null || hit.fraction < bestHit!!.fraction) {
                bestHit = hit
            }
        }
        val finalHit = bestHit ?: return false
        this.causeExplode(finalHit.burstPoint, true, true)
        this.discard()
        return true
    }

    fun configureProximityFuze(radius: Float, armDistance: Float) {
        if (!radius.isFinite() || radius <= 0f) return
        this.proximityFuzeRadius = radius.coerceIn(0.5f, 32.0f)
        this.proximityArmDistance = if (armDistance.isFinite() && armDistance >= 0f) armDistance else 15.0f
    }

    fun proximityFuzeRadius(): Float = this.proximityFuzeRadius

    fun proximityArmDistance(): Float = this.proximityArmDistance

    internal fun enforceRangeCap() {
        if (this.level().isClientSide) return
        val owner = this.owner ?: return
        if (this.distanceToSqr(owner) > MAX_RANGE_SQR && !FarProjectileSimulation.ignoresNativeExpiry(this)) {
            this.discard()
        }
    }

    override fun detonatesOnExpiry(): Boolean = false

    fun crushProjectile(velocity: Vec3) {
        val sweepEnd = this.position()
        crushProjectile(sweepEnd.subtract(velocity), sweepEnd)
    }

    private fun crushProjectile(sweepStart: Vec3, sweepEnd: Vec3) {
        if (this.isRemoved) return
        val level = this.level()
        if (level !is ServerLevel) return

        val frontBox = boundingBox.inflate(0.5).expandTowards(sweepEnd.subtract(sweepStart))
        val nativeEmpty = NativeProjectileSweep.nativeAntiAirTargetsAbsent(level, frontBox)
        if (nativeEmpty && !RoundManager.active()) return

        val candidates = if (nativeEmpty) {
            arrayListOf()
        } else {
            level.getEntities(EntityTypeTest.forClass(Projectile::class.java), frontBox) { it != this }
        }
        RoundManager.addTargets(level, frontBox, candidates, this, Projectile::class.java)

        var target: Projectile? = null
        var nearest = Double.POSITIVE_INFINITY
        for (candidate in candidates) {
            if (candidate is SmallCannonShellEntity) continue
            if (!ProjectileCollisionQueries.permitsContact(this, candidate.position())) continue
            val validSize = if (candidate is WireGuideMissileEntity) {
                ProjectileCollisionQueries.loadedPointHit(this, sweepStart, sweepEnd) { from, to ->
                    WireGuideMissileEntity.preciseInterceptionHitPoint(candidate, from, to)
                } != null
            } else {
                candidate.bbWidth >= 0.3 || candidate.bbHeight >= 0.3
            }
            if (!validSize) continue

            val distance = candidate.position().distanceTo(this.position())
            if (target == null || distance < nearest) {
                target = candidate
                nearest = distance
            }
        }

        if (target != null) {
            val hitResult = EntityHitResult(target)
            PairedGunImpact.contactStarted(this, hitResult)
            val contact = PairedGunImpact.prepare(this, hitResult)
            if (contact == null) {
                this.intercept(target)
            } else {
                PairedGunImpact.resolve(
                    contact,
                    hitResult,
                    { (it as SmallCannonShellEntity).intercept(target) },
                    { this.readAdditionalSaveData(it) }
                )
            }
        }
    }

    private fun intercept(target: Projectile) {
        causeExplode(target.position(), false)
        if (target is DestroyableProjectile) {
            val shooter = this.owner
            if (shooter is ServerPlayer && !PairedGunImpact.isAdditional(this)) {
                shooter.level().playSound(
                    null,
                    shooter.blockPosition(),
                    ModSounds.INDICATION.get(),
                    SoundSource.VOICE,
                    1f,
                    1f
                )
                sendPacketTo(shooter, ClientIndicatorMessage(0, 5))
            }
            target.forceHurt(
                causeProjectileHitDamage(this.level().registryAccess(), this, shooter),
                damageValue
            )
        } else {
            target.discard()
        }
        this.discard()
    }

    fun antiAir(antiAir: Boolean) {
        this.aa = antiAir
    }

    override fun isFastMoving(): Boolean {
        return false
    }

    override fun smoothsBallisticFlight(): Boolean {
        return this.motionSyncMode() === MotionSyncMode.ENTITY_INTERVAL
    }

    companion object {
        const val MAX_RANGE_BLOCKS: Double = 4608.0
        const val MAX_RANGE_SQR: Double = 2.1233664E7
    }
}
