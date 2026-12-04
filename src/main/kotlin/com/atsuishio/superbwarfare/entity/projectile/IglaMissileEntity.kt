package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.api.aircraft.AircraftCartridges
import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures
import com.atsuishio.superbwarfare.api.aircraft.KinematicCountermeasureState
import com.atsuishio.superbwarfare.config.server.CountermeasureConfig
import com.atsuishio.superbwarfare.data.gun.GunData.Companion.from
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.resource.BedrockModelLoader
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.RangeTool.calculateFiringSolution
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.VectorTool.checkNoClip
import com.atsuishio.superbwarfare.tools.angleTo
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.animal.Pig
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sqrt

open class IglaMissileEntity : MissileProjectile, BasicGeoProjectileEntity {

    constructor(type: EntityType<out IglaMissileEntity>, level: Level) : super(type, level) {
        this.noCulling = true
    }

    constructor(entity: Entity?, level: Level, damage: Float, explosionDamage: Float, explosionRadius: Float) : super(
        ModEntities.IGLA_MISSILE.get(), entity, level
    ) {
        this.noCulling = true
        this.damageValue = damage
        this.explosionDamageValue = explosionDamage
        this.explosionRadiusValue = explosionRadius
        this.durability = 0
    }

    override fun getDefaultItem(): Item {
        return ModItems.MEDIUM_ANTI_AIR_MISSILE.get()
    }

    override fun tick() {
        super.tick()
        if (this.isRemoved) return

        mediumTrail()

        val entity = EntityFindUtil.findEntity(this.level(), this.targetUUID)
        if (!this.distracted && !this.level().isClientSide) {
            if (CountermeasureConfig.kinematic()) {
                if (this.tickCount % 2 == 0) {
                    val decoyFlare = evaluateKinematicFlareDecoy(entity)
                    if (decoyFlare != null) {
                        this.targetUUID = decoyFlare.stringUUID
                        this.distracted = true
                    }
                }
            } else {
                val decoy = SeekTool.seekDecoy(this, 32.0, 90.0)
                if (decoy != null) {
                    this.targetUUID = decoy.stringUUID
                    this.distracted = true
                }
            }
        }

        if (entity != null && this.targetUUID != "none") {
            val shouldWarn = if (entity is VehicleEntity && CountermeasureConfig.strictWarningHardware()) {
                AircraftCountermeasures.definition(entity)?.missileApproachWarning == true
            } else {
                true
            }
            if (shouldWarn &&
                (!entity.passengers.isEmpty() || entity is VehicleEntity) &&
                entity.tickCount % (max(0.04 * this.distanceTo(entity), 2.0).toInt()) == 0
            ) {
                entity.level().playSound(
                    null,
                    entity.onPos,
                    if (entity is Pig) SoundEvents.PIG_HURT else ModSounds.MISSILE_WARNING.get(),
                    SoundSource.PLAYERS,
                    2f,
                    1f
                )
            }

            val targetPos = Vec3(
                entity.x,
                entity.y + 0.5f * entity.bbHeight + (if (entity is EnderDragon) -3 else 0),
                entity.z
            )
            val toVec = calculateFiringSolution(
                position(),
                targetPos,
                entity.deltaMovement,
                deltaMovement.length(),
                0.0
            )

            if (this.tickCount > 1) {
                lostTarget = deltaMovement.angleTo(toVec) > 120 && !lostTarget

                val owner = this.owner
                if (owner is Player && owner.mainHandItem.`is`(ModItems.IGLA_9K38.get()) && !lost) {
                    val handItem = owner.mainHandItem
                    val data = from(handItem)
                    lost = !data.zooming.get() || !checkNoClip(owner.eyePosition, targetPos, this.level())
                }

                if (!lostTarget && !lost) {
                    turn(toVec, ((tickCount - 1) * 0.5f).coerceIn(0f, 15f))
                    this.deltaMovement = NativeMissileThrust.step(this.deltaMovement, lookAngle, this.tickCount, 8.4, 0.24)
                }

                if (lostTarget) {
                    this.targetUUID = "none"
                }
            }
        }

        if (lost) {
            deltaMovement = deltaMovement.add(0.0, 0.03, 0.0)
            this.targetUUID = "none"
        }
    }

    private fun evaluateKinematicFlareDecoy(target: Entity?): FlareDecoyEntity? {
        val velocity = this.deltaMovement
        val dir = if (velocity.lengthSqr() > 1.0E-6) velocity.normalize() else this.lookAngle
        val flares = this.level().getEntitiesOfClass(
            FlareDecoyEntity::class.java,
            this.boundingBox.inflate(FLARE_SCAN_RANGE)
        ) { it.isAlive && !it.isRemoved }
        if (flares.isEmpty()) return null

        val gateCos = cos(Math.toRadians(FLARE_GATE_HALF_DEG))
        var weightSum = 0.0
        var bestFlare: FlareDecoyEntity? = null
        var bestWeight = 0.0

        for (flare in flares) {
            val rel = flare.position().subtract(this.position())
            val distSqr = rel.lengthSqr()
            if (distSqr <= 1.0E-6 || distSqr > FLARE_SCAN_RANGE * FLARE_SCAN_RANGE) continue
            val alignment = dir.dot(rel.scale(1.0 / sqrt(distSqr)))
            if (alignment < gateCos) continue
            val brightness = KinematicCountermeasureState.flareBrightness(flare.tickCount)
            if (brightness <= 0.05) continue
            val weight = brightness * (0.45 + 0.55 * ((alignment - gateCos) / (1.0 - gateCos)).coerceIn(0.0, 1.0))
            weightSum += weight
            if (weight > bestWeight) {
                bestWeight = weight
                bestFlare = flare
            }
        }

        if (bestFlare == null || weightSum <= 0.0) return null
        val (targetHeat, targetGLoad) = targetSignature(target)
        val chance = kinematicFlareDistractionChance(weightSum, targetHeat, targetGLoad)
        return if (chance > 0.0 && this.random.nextDouble() < chance) bestFlare else null
    }

    private fun targetSignature(target: Entity?): Pair<Double, Double> {
        val vehicle = target as? VehicleEntity ?: return 0.85 to 1.0
        if (!AircraftCountermeasures.isAircraft(vehicle)) return 0.85 to 1.0
        val heli = vehicle.vehicleType === VehicleType.HELICOPTER
        val snapshot = vehicle.getVehicleFlightInstrumentSnapshot(1.0f)
        val heat = AircraftCartridges.heat(
            heli,
            vehicle.engineRunning(),
            snapshot.controlSurfaces?.afterburnerActive == true,
            snapshot.throttle
        )
        val gLoad = snapshot.fixedWingSignedLiftG?.takeIf { it.isFinite() } ?: vehicle.lastAircraftGLoad
        return heat to gLoad
    }

    override fun isMotorProjectile(): Boolean = true

    override fun isMotorBurning(): Boolean = this.tickCount in 2..120 && !this.lost

    override fun getSound(): SoundEvent {
        return ModSounds.ROCKET_FLY.get()
    }

    override fun getVolume(): Float {
        return 0.4f
    }

    override fun getModel() = BedrockModelLoader.IGLA_9K38_MISSILE_MODEL

    companion object {
        private const val FLARE_SCAN_RANGE = 36.0
        private const val FLARE_GATE_HALF_DEG = 30.0

        internal fun manoeuvre(gLoad: Double): Double {
            val clamped = if (gLoad.isFinite()) abs(gLoad) else 1.0
            return 1.0 + (clamped - 1.0).coerceIn(0.0, 6.0) * 0.28
        }

        internal fun kinematicFlareDistractionChance(
            flareWeightSum: Double,
            targetHeat: Double,
            targetGLoad: Double
        ): Double {
            if (!flareWeightSum.isFinite() || flareWeightSum <= 0.0) return 0.0
            val denom = if (targetHeat.isFinite()) max(targetHeat, 0.15) else 1.0
            val ratio = flareWeightSum * manoeuvre(targetGLoad) / denom
            return if (ratio < 0.7) 0.0 else ((ratio - 0.7) / 3.0).coerceIn(0.0, 0.65)
        }
    }
}
