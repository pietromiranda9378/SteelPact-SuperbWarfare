package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.api.aircraft.AircraftBombFlight
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombPenetrator
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombRetarder
import com.atsuishio.superbwarfare.api.aircraft.AircraftClusterBomb
import com.atsuishio.superbwarfare.api.aircraft.AircraftDesignationData
import com.atsuishio.superbwarfare.api.aircraft.AircraftMunitionDebug
import com.atsuishio.superbwarfare.api.aircraft.AircraftTvGuidance
import com.atsuishio.superbwarfare.api.projectile.FarProjectileSimulation
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.blast.TntBlast
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import java.util.UUID

open class AerialBombEntity(type: EntityType<out AerialBombEntity>, level: Level) : DestroyableProjectile(type, level) {
    private var clientDrag: Double? = null
    private var clientGuided: Boolean = false
    private var retarder: AircraftBombRetarder? = null

    override fun ignoreExplosion(): Boolean = true

    override fun farProjectileMaximumLifetimeTicks(): Int = 2400

    override fun farProjectileExplosionRadius(): Double {
        return if (!AircraftClusterBomb.configured(this) &&
            !AircraftClusterBomb.isTypedChild(this) &&
            !AircraftClusterBomb.isSensorDispenser(this)
        ) {
            super.farProjectileExplosionRadius()
        } else {
            0.0
        }
    }

    fun hasGuidedFlight(): Boolean {
        return persistentData.getString("BvpBombMode") in setOf("LASER", "GPS", "TV")
    }

    @JvmOverloads
    fun configure(
        mode: String,
        aircraft: UUID,
        gravity: Float,
        drag: Double,
        turnDegrees: Double,
        damage: Float,
        radius: Float,
        gps: Vec3?,
        target: UUID? = null
    ) {
        require(!level().isClientSide && mode in setOf("DUMB", "LASER", "GPS", "TV"))
        this.gravity = gravity
        this.explosionDamageValue = damage
        this.explosionRadiusValue = radius
        persistentData.putString("BvpBombMode", mode)
        persistentData.putUUID("BvpBombAircraft", aircraft)
        persistentData.putDouble("BvpBombDrag", drag)
        persistentData.putDouble("BvpBombTurn", turnDegrees)
        if (target != null) {
            persistentData.putUUID("BvpBombTarget", target)
        }
        if (gps != null) {
            persistentData.putDouble("BvpBombGpsX", gps.x)
            persistentData.putDouble("BvpBombGpsY", gps.y)
            persistentData.putDouble("BvpBombGpsZ", gps.z)
        }
    }

    fun configureRetarder(configuration: AircraftBombRetarder.Configuration) {
        require(
            !level().isClientSide &&
                persistentData.getString("BvpBombMode") == "DUMB" &&
                persistentData.getDouble("BvpBombDrag") == 0.0 &&
                !AircraftClusterBomb.configured(this)
        )
        this.retarder = AircraftBombRetarder.start(configuration)
    }

    override fun addAdditionalSaveData(compound: CompoundTag) {
        super.addAdditionalSaveData(compound)
        retarder?.let { compound.put("BvpBombRetarderV1", it.toTag()) }
    }

    override fun readAdditionalSaveData(compound: CompoundTag) {
        super.readAdditionalSaveData(compound)
        this.retarder = if (compound.contains("BvpBombRetarderV1")) {
            require(compound.contains("BvpBombRetarderV1", 10))
            AircraftBombRetarder.fromTag(compound.getCompound("BvpBombRetarderV1"))
        } else {
            null
        }
        if (this.retarder != null) {
            require(
                persistentData.getString("BvpBombMode") == "DUMB" &&
                    persistentData.getDouble("BvpBombDrag") == 0.0 &&
                    !AircraftClusterBomb.configured(this)
            )
        }
    }

    override fun interpolatesFlight(): Boolean {
        return retarder != null || if (level().isClientSide) clientGuided else hasGuidedFlight()
    }

    private fun bombDrag(): Double? {
        return if (level().isClientSide) {
            clientDrag
        } else if (persistentData.contains("BvpBombMode")) {
            persistentData.getDouble("BvpBombDrag")
        } else {
            null
        }
    }

    override fun smoothsBallisticFlight(): Boolean {
        return !interpolatesFlight() && motionSyncMode() != MotionSyncMode.NONE
    }

    override fun lerpMotion(x: Double, y: Double, z: Double) {
        if (!level().isClientSide || retarder == null) {
            super.lerpMotion(x, y, z)
        }
    }

    override fun lerpTo(x: Double, y: Double, z: Double, yRot: Float, xRot: Float, steps: Int, teleport: Boolean) {
        if (!level().isClientSide || retarder == null) {
            super.lerpTo(x, y, z, yRot, xRot, steps, teleport)
        }
    }

    override fun ballisticStep(velocity: Vec3): Vec3 {
        val base = super.ballisticStep(velocity)
        val drag = bombDrag()
        return if (drag != null) AircraftBombFlight.applyHorizontalDrag(base, drag) else base
    }

    override fun deferTickSynchronization(): Boolean = true

    override fun writeSpawnData(buffer: FriendlyByteBuf) {
        super.writeSpawnData(buffer)
        buffer.writeDouble(bombDrag() ?: -1.0)
        buffer.writeBoolean(hasGuidedFlight())
        AircraftBombRetarder.writeSpawn(retarder, buffer)
    }

    override fun readSpawnData(additionalData: FriendlyByteBuf) {
        super.readSpawnData(additionalData)
        val drag = additionalData.readDouble()
        clientDrag = if (drag.isFinite() && drag >= 0.0) drag else null
        clientGuided = additionalData.readBoolean()
        retarder = AircraftBombRetarder.readSpawn(additionalData)
        if (retarder != null) {
            require(!clientGuided && clientDrag == 0.0)
        }
    }

    override fun afterClientFlightStep() {
        bombDrag()?.let { drag ->
            deltaMovement = AircraftBombFlight.applyHorizontalDrag(deltaMovement, drag)
        }
    }

    override fun tick() {
        try {
            flightTick()
        } finally {
            commitTickSynchronization()
        }
    }

    private fun flightTick() {
        super.tick()
        if (isRemoved || level().isClientSide) return
        if (AircraftBombPenetrator.tick(this)) return
        if (AircraftClusterBomb.tick(this)) return

        val activeRetarder = this.retarder
        if (activeRetarder != null) {
            deltaMovement = activeRetarder.advance(deltaMovement)
            return
        }

        val tag = persistentData
        if (!tag.contains("BvpBombMode")) return

        val mode = tag.getString("BvpBombMode")
        val guided = mode != "DUMB"
        var velocity = deltaMovement
        if (!guided) {
            velocity = AircraftBombFlight.applyHorizontalDrag(velocity, tag.getDouble("BvpBombDrag"))
        }

        var aimPoint: Vec3? = when (mode) {
            "TV" -> {
                if (AircraftTvGuidance.isTv(this)) {
                    AircraftTvGuidance.aimPoint(this)
                } else if (tag.hasUUID("BvpBombTarget")) {
                    val target = (level() as? ServerLevel)?.getEntity(tag.getUUID("BvpBombTarget"))
                    if (target != null && (!target.isAlive || target.isRemoved || (target as? VehicleEntity)?.isWreck == true)) {
                        tag.remove("BvpBombTarget")
                        null
                    } else {
                        target?.boundingBox?.center
                    }
                } else {
                    null
                }
            }

            "GPS" -> {
                if (tag.contains("BvpBombGpsX")) {
                    Vec3(tag.getDouble("BvpBombGpsX"), tag.getDouble("BvpBombGpsY"), tag.getDouble("BvpBombGpsZ"))
                } else {
                    null
                }
            }

            "LASER" -> {
                val serverLevel = level() as? ServerLevel
                if (serverLevel != null && tag.hasUUID("BvpBombAircraft")) {
                    AircraftDesignationData.get(serverLevel)
                        .get(tag.getUUID("BvpBombAircraft"))
                        ?.live(serverLevel, tag.getLong("BvpLaserPoint"))
                } else {
                    null
                }
            }

            else -> null
        }

        if (mode != "DUMB" && (aimPoint != null) != tag.getBoolean("BvpBombHadTarget")) {
            tag.putBoolean("BvpBombHadTarget", aimPoint != null)
            AircraftMunitionDebug.log(this, if (aimPoint != null) "bomb guidance acquired" else "bomb guidance lost")
        }

        if (!guided) {
            deltaMovement = velocity
            return
        }

        val preGravityVelocity = velocity.add(0.0, gravity.toDouble(), 0.0)
        val maxTurn = Math.toRadians(tag.getDouble("BvpBombTurn").coerceIn(0.0, 15.0))
        if (mode == "TV") {
            val glide = AircraftBombFlight.Glide.of(tag, AircraftBombFlight.Glide.TV_DEFAULT)
            deltaMovement = AircraftBombFlight.limitTvSpeed(
                AircraftBombFlight.glideStep(
                    preGravityVelocity,
                    gravity.toDouble(),
                    AircraftBombFlight.tvGlideDirection(position(), preGravityVelocity, aimPoint, glide),
                    AircraftBombFlight.tvMaxTurn(preGravityVelocity.length(), gravity.toDouble(), maxTurn, glide),
                    glide
                ),
                preGravityVelocity.length()
            )
        } else {
            val glide = AircraftBombFlight.Glide.of(tag)
            val direction = if (aimPoint != null) AircraftBombFlight.guidedDirection(position(), aimPoint, glide) else null
            deltaMovement = AircraftBombFlight.glideStep(preGravityVelocity, gravity.toDouble(), direction, maxTurn, glide)
        }
    }

    override fun getDefaultItem(): Item {
        return ModItems.MEDIUM_AERIAL_BOMB.get()
    }

    override fun getSound(): SoundEvent {
        return ModSounds.SHELL_FLY.get()
    }

    override fun getVolume(): Float {
        return 0.7f
    }

    override fun onHit(result: HitResult) {
        if (result.type != HitResult.Type.MISS && FarProjectileSimulation.isBelowBedrock(level(), result.location.y)) {
            this.discard()
            return
        }
        if (AircraftBombPenetrator.isFuzing(this)) return
        if (!level().isClientSide &&
            result is EntityHitResult &&
            AircraftClusterBomb.configured(this) &&
            !AircraftClusterBomb.isTypedChild(this)
        ) {
            val entity = result.entity
            val owner = this.owner
            if (entity != owner && (owner == null || entity != owner.vehicle) && entity !is AerialBombEntity) {
                if (AircraftClusterBomb.release(this, result.location)) {
                    return
                }
            }
        }
        super.onHit(result)
    }

    override fun endsFlightAt(entity: Entity): Boolean {
        return entity !is AerialBombEntity
    }

    override fun onHitEntity(result: EntityHitResult) {
        val entity = result.entity
        val owner = this.owner
        if (entity == owner || (owner != null && entity == owner.vehicle) || entity is AerialBombEntity) return
        if (AircraftClusterBomb.isTypedChild(this) || AircraftClusterBomb.consumeSensorImpact(this)) {
            detonateTypedChild(result.location)
            this.discard()
            return
        }
        if (AircraftClusterBomb.release(this, result.location)) return

        AircraftMunitionDebug.log(this, "bomb entity impact")
        super.onHitEntity(result)
        if (this.level() is ServerLevel) {
            if (extraCraterEnabled()) {
                val aabb = AABB(result.location, result.location).inflate(5.0)
                BlockPos.betweenClosedStream(aabb).forEach {
                    val hard = this.level().getBlockState(it).block.defaultDestroyTime()
                    if (hard != -1f && Vec3(it.x.toDouble(), it.y.toDouble(), it.z.toDouble()).distanceTo(result.location) < 3) {
                        this.level().destroyBlock(it, true)
                    }
                }
            }

            causeExplode(result.location)
            this.discard()
        }
    }

    override fun onHitBlock(blockHitResult: BlockHitResult) {
        if (AircraftClusterBomb.isTypedChild(this) || AircraftClusterBomb.consumeSensorImpact(this)) {
            detonateTypedChild(blockHitResult.location)
            this.discard()
            return
        }
        if (AircraftClusterBomb.release(this, blockHitResult.location)) return
        if (AircraftBombPenetrator.begin(this, blockHitResult)) return

        AircraftMunitionDebug.log(this, "bomb block impact")
        super.onHitBlock(blockHitResult)
        if (this.level() is ServerLevel) {
            if (extraCraterEnabled()) {
                val aabb = AABB(blockHitResult.location, blockHitResult.location).inflate(5.0)
                BlockPos.betweenClosedStream(aabb).forEach {
                    val hard = this.level().getBlockState(it).block.defaultDestroyTime()
                    if (hard != -1f && Vec3(it.x.toDouble(), it.y.toDouble(), it.z.toDouble()).distanceTo(blockHitResult.location) < 3) {
                        this.level().destroyBlock(it, true)
                    }
                }
            }

            causeExplode(blockHitResult.location)
            this.discard()
        }
    }

    override fun causeExplode(vec3: Vec3) {
        if (FarProjectileSimulation.isBelowBedrock(level(), vec3.y) || FarProjectileSimulation.isBelowBedrock(this)) {
            this.discard()
            return
        }
        if (AircraftClusterBomb.isTypedChild(this) || AircraftClusterBomb.consumeSensorImpact(this)) {
            detonateTypedChild(vec3)
            this.discard()
            return
        }
        if (AircraftClusterBomb.release(this, vec3)) return
        super.causeExplode(vec3)
    }

    override fun buildExplosion(vec3: Vec3): CustomExplosion.Builder {
        return super.buildExplosion(vec3).penetrator(AircraftBombPenetrator.direction(this))
    }

    private fun detonateTypedChild(at: Vec3) {
        if (!exploded && level() is ServerLevel && TntBlast.active(this)) {
            exploded = true
            buildExplosion(at).explode()
        }
    }

    private fun extraCraterEnabled(): Boolean {
        return ExplosionConfig.extraBlockEffects() && !TntBlast.active(this)
    }
}
