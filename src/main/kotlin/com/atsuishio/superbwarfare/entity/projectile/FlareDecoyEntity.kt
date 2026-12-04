package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.client.renderer.AircraftCountermeasureEffects
import com.atsuishio.superbwarfare.init.ModEntities
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MoverType
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.minecraftforge.network.NetworkHooks

open class FlareDecoyEntity : Entity {
    var countermeasureLifetimeTicks: Int = 200
        internal set

    constructor(type: EntityType<out FlareDecoyEntity>, world: Level) : super(type, world)

    constructor(level: Level) : super(ModEntities.FLARE_DECOY.get(), level)

    override fun getAddEntityPacket(): Packet<ClientGamePacketListener> {
        return NetworkHooks.getEntitySpawningPacket(this)
    }

    override fun readAdditionalSaveData(compoundTag: CompoundTag) {
    }

    override fun addAdditionalSaveData(compoundTag: CompoundTag) {
    }

    override fun defineSynchedData() {
    }

    override fun shouldRenderAtSqrDistance(distance: Double): Boolean {
        return distance <= MAX_RENDER_DISTANCE_SQR
    }

    override fun tick() {
        super.tick()
        this.deltaMovement = stepMotion(this.deltaMovement)
        this.move(MoverType.SELF, this.deltaMovement)

        if (level().isClientSide()) {
            AircraftCountermeasureEffects.flareTrail(this)
        }
        if (this.tickCount >= this.countermeasureLifetimeTicks.coerceIn(1, 200) || this.isInWater || this.onGround()) {
            this.discard()
        }
    }

    fun decoyShoot(entity: Entity, shootVec: Vec3, pVelocity: Float, pInaccuracy: Float) {
        val vec3 = shootVec.normalize().add(
            this.random.triangle(0.0, 0.0172275 * pInaccuracy.toDouble()),
            this.random.triangle(0.0, 0.0172275 * pInaccuracy.toDouble()),
            this.random.triangle(0.0, 0.0172275 * pInaccuracy.toDouble())
        ).scale(pVelocity.toDouble())
        this.deltaMovement = entity.deltaMovement.scale(0.75).add(vec3)
        val d0 = vec3.horizontalDistance()
        this.yRot = (Mth.atan2(vec3.x, vec3.z) * 57.2957763671875).toFloat()
        this.xRot = (Mth.atan2(vec3.y, d0) * 57.2957763671875).toFloat()
        this.yRotO = this.yRot
        this.xRotO = this.xRot
    }

    companion object {
        const val AIR_DRAG_PER_TICK: Double = 0.89
        const val GRAVITY_PER_TICK: Double = 0.018
        const val MAX_RENDER_DISTANCE_SQR: Double = 1.024E7

        @JvmStatic
        fun stepMotion(velocity: Vec3): Vec3 {
            return Vec3(
                velocity.x * AIR_DRAG_PER_TICK,
                velocity.y * AIR_DRAG_PER_TICK - GRAVITY_PER_TICK,
                velocity.z * AIR_DRAG_PER_TICK
            )
        }
    }
}
