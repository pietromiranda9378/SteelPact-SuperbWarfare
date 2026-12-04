package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.entity.getValue
import com.atsuishio.superbwarfare.entity.setValue
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.atsuishio.superbwarfare.init.ModDamageTypes.causeProjectileHitDamage
import com.atsuishio.superbwarfare.network.NetworkTelemetry
import com.atsuishio.superbwarfare.network.message.receive.EntitySyncMessage
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.forceHurt
import com.atsuishio.superbwarfare.tools.MinecraftUtil.sendPacketTo
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3
import net.minecraftforge.entity.IEntityAdditionalSpawnData
import net.minecraftforge.registries.ForgeRegistries

abstract class MissileProjectile : DestroyableProjectile, CustomSyncMotionEntity, IEntityAdditionalSpawnData {
    private var friendlySyncPending: Boolean = false
    private var pendingFriendlySyncTick: Int = 0

    @JvmField
    var targetPos: Vec3? = null

    @JvmField
    var guideType: Int = 0

    @JvmField
    var distracted: Boolean = false

    @JvmField
    var lost: Boolean = false

    @JvmField
    var lostTarget: Boolean = false

    open var targetUUID by TARGET_UUID

    override fun farProjectileMaximumLifetimeTicks(): Int = 2400

    override fun canHitEntity(target: Entity): Boolean {
        val launcher = this.owner
        if (target == launcher || (launcher != null && target == launcher.vehicle)) {
            return false
        }
        if (persistentData.hasUUID("BvpLaserAircraft") && target.uuid == persistentData.getUUID("BvpLaserAircraft")) {
            return false
        }
        if (persistentData.hasUUID("BvpTvAircraft") && target.uuid == persistentData.getUUID("BvpTvAircraft")) {
            return false
        }
        return super.canHitEntity(target)
    }

    constructor(pEntityType: EntityType<out ThrowableItemProjectile>, pLevel: Level) : super(pEntityType, pLevel)

    constructor(pEntityType: EntityType<out ThrowableItemProjectile>, pShooter: Entity?, pLevel: Level) :
            super(pEntityType, pLevel) {
        this.owner = pShooter
        if (pShooter != null) {
            this.setPos(pShooter.x, pShooter.eyeY - 0.1, pShooter.z)
        }
    }

    fun setTargetUuid(uuid: String) {
        this.targetUUID = uuid
    }

    fun setGuideType(guideType: Int) {
        this.guideType = guideType
    }

    fun setTargetVec(targetPos: Vec3?) {
        if (targetPos != null) {
            this.targetPos = targetPos
        }
    }

    override fun defineSynchedData() {
        super.defineSynchedData()
        this.entityData.define(TARGET_UUID, "none")
    }

    override fun readAdditionalSaveData(compound: CompoundTag) {
        super.readAdditionalSaveData(compound)
        if (compound.contains("TargetUuid")) {
            targetUUID = compound.getString("TargetUuid")
        }
    }

    override fun addAdditionalSaveData(compound: CompoundTag) {
        super.addAdditionalSaveData(compound)
        compound.putString("TargetUuid", this.targetUUID)
    }

    public override fun onHitBlock(result: BlockHitResult) {
        super.onHitBlock(result)
        if (this.level() is ServerLevel) {
            if (this.firstHit) {
                this.firstHit = false
                causeExplode(result.location)
            }
            val resultPos = result.blockPos
            if (level().getBlockState(resultPos).block.defaultDestroyTime() != -1.0f &&
                ExplosionConfig.explosionsBreakBlocks() &&
                ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get() &&
                !ProjectileProfiles.suppressesVehicleBlockDamage(this)
            ) {
                level().destroyBlock(resultPos, true)
            }
            this.deltaMovement = Vec3.ZERO
            this.setPos(result.location)
            this.discard()
        }
    }

    override fun onHitEntity(result: EntityHitResult) {
        val entity = result.entity
        val owner = this.owner
        if (!canHitEntity(entity)) return
        super.onHitEntity(result)
        if (this.level() is ServerLevel) {
            entity.forceHurt(
                causeProjectileHitDamage(this.level().registryAccess(), this, owner),
                this.damageValue
            )

            if (entity is LivingEntity) {
                entity.invulnerableTime = 0
            }

            causeExplode(result.location)
            this.discard()
        }
    }

    override fun updateRotation() {
    }

    override fun interpolatesFlight(): Boolean {
        return true
    }

    fun turn(vec3: Vec3, turnSpeed: Float) {
        val v0 = deltaMovement.normalize()
        val vec3x = vec3.add(v0.scale(-0.4))
        deltaMovement = deltaMovement.scale(1 - 0.0004 * VehicleVecUtils.calculateAngle(vec3x, v0))
        val turned = MissileTurn.rotateToward(lookAngle, vec3x, turnSpeed.toDouble())
        if (turned != null) {
            val horizontal = turned.horizontalDistance()
            if (horizontal > MissileTurn.MIN_HORIZONTAL_FOR_YAW) {
                this.yRot = (-Mth.atan2(turned.x, turned.z) * (180.0 / Math.PI)).toFloat()
            }
            this.xRot = (-Mth.atan2(turned.y, horizontal) * (180.0 / Math.PI)).toFloat()
        }
    }

    override fun isNoGravity(): Boolean {
        return true
    }

    override fun getGravity(): Float {
        return 0f
    }

    companion object {
        @JvmField
        val TARGET_UUID: EntityDataAccessor<String> =
            SynchedEntityData.defineId(MissileProjectile::class.java, EntityDataSerializers.STRING)
    }

    override fun tick() {
        this.friendlySyncPending = false
        super.tick()
        if (!this.isRemoved) {
            if (this.deferTickSynchronization()) {
                this.pendingFriendlySyncTick = this.tickCount
                this.friendlySyncPending = true
            } else {
                this.syncFriendlyMissileState()
            }
        }
    }

    override fun commitTickSynchronization() {
        val commitFriendly = this.friendlySyncPending && this.pendingFriendlySyncTick == this.tickCount
        this.friendlySyncPending = false
        super.commitTickSynchronization()
        if (commitFriendly && !this.isRemoved) {
            this.syncFriendlyMissileState()
        }
    }

    private fun syncFriendlyMissileState() {
        if (this.isRemoved) return
        val level = level()
        if (!MiscConfig.SYNC_ENTITY_OVER_RANGE.get()) return
        if (server != null && server!!.tickCount % MiscConfig.SYNC_ENTITY_INTERVAL.get() != 0) return

        if (level is ServerLevel && owner != null) {
            val friendlyMissileList = arrayListOf<EntitySyncMessage.SyncedEntity>()
            val synced = EntitySyncMessage.SyncedEntity(
                id,
                ForgeRegistries.ENTITY_TYPES.getKey(type)!!,
                position(),
                deltaMovement,
                serializeNBT()
            )

            friendlyMissileList.add(synced)

            val players = server!!.playerList.players
            var recipients = 0
            for (player in players) {
                if (SeekTool.IS_FRIENDLY.test(player, this.owner)) {
                    recipients++
                    sendPacketTo(player, EntitySyncMessage(level.dimension().location(), friendlyMissileList, true))
                }
            }
            NetworkTelemetry.recordSystemWork("contact.missile", players.size, recipients, 1)
        }
    }
}
