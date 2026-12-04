package com.atsuishio.superbwarfare.item.gun

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.projectile.ActiveProjectileReduction
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess
import com.atsuishio.superbwarfare.api.projectile.GuidedPhysicalRocketFlight
import com.atsuishio.superbwarfare.api.projectile.GuidedPropulsionProfile
import com.atsuishio.superbwarfare.api.projectile.PairedGunImpact
import com.atsuishio.superbwarfare.api.projectile.PhysicalRocketFlight
import com.atsuishio.superbwarfare.api.projectile.PresentedProjectile
import com.atsuishio.superbwarfare.api.projectile.ProjectileCalibers
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.ProjectileReductionEligibility
import com.atsuishio.superbwarfare.api.projectile.ProjectileVisualContinuation
import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight
import com.atsuishio.superbwarfare.api.projectile.TvPhysicalRocketFlight
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponDamagePolicy
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponShotDiagnostics
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleShotPredictionService
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals
import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.data.launchable.LaunchableEntityTool
import com.atsuishio.superbwarfare.data.launchable.ShootData
import com.atsuishio.superbwarfare.data.projectile.ProjectilePresentations
import com.atsuishio.superbwarfare.entity.projectile.CannonShellEntity
import com.atsuishio.superbwarfare.entity.projectile.CustomDamageProjectile
import com.atsuishio.superbwarfare.entity.projectile.CustomGravityEntity
import com.atsuishio.superbwarfare.entity.projectile.ExplosiveProjectile
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.SwarmDroneEntity
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.item.gun.vehicle.VehicleGun
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.phys.Vec3
import java.util.Locale
import kotlin.math.max

internal fun ProjectileInfo.resolvedProfileId(): ResourceLocation? {
    return profile ?: CustomData.LAUNCHABLE_ENTITY[itemId.trim()]?.profile
}

object ProjectileFactory {
    private const val ENTITY_GUIDANCE = 0
    private const val POSITION_GUIDANCE = 1

    internal fun presentationWeapon(parameters: ShootParameters): String? {
        val weapon = parameters.data.vehicleWeaponIdentity ?: return parameters.data.id
        val vehicle = listOfNotNull(parameters.ammoSupplier, parameters.shooter?.rootVehicle)
            .filterIsInstance<VehicleEntity>()
            .firstOrNull() ?: return null
        return "${EntityType.getKey(vehicle.type)}/$weapon"
    }

    internal fun prepare(parameters: ShootParameters): PreparedProjectile? {
        val data = parameters.projectileData ?: parameters.data
        val projectileInfo = data.get(GunProp.PROJECTILE)
        val projectileType = projectileInfo.itemId.trim()
        var velocity = adjustedVelocity(parameters)
        val entityType = EntityType.byString(projectileType).orElse(null)
        if (entityType == null) {
            VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                parameters,
                VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_ENTITY,
                "TYPE_UNAVAILABLE"
            )
            Mod.LOGGER.warn("Failed to create projectile entity {}", projectileType)
            return null
        }

        val entity = entityType.create(parameters.level)
        if (entity == null) {
            VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                parameters,
                VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_ENTITY,
                "CREATE_FAILED"
            )
            Mod.LOGGER.warn("Failed to create projectile entity {}", projectileType)
            return null
        }

        configureCommon(entity, parameters, data, velocity)
        configureTyped(entity, data)
        configureGuidance(entity, parameters)
        configureLaunchableData(entity, parameters, data, projectileInfo, projectileType)
        TntEquivalents.stamp(entity, data)

        val requestedProfileId = projectileInfo.resolvedProfileId()
        if (ProjectileProfiles.hasConflictingPhysicalPropulsion(requestedProfileId)) {
            VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                parameters,
                VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE,
                "CONFLICTING_PHYSICAL_PROPULSION"
            )
            return null
        }

        ProjectileProfiles.assign(entity, requestedProfileId)
        if (requestedProfileId == null && entity is PresentedProjectile) {
            val presentation = runCatching { parameters.data.selectedAmmoConsumer().ammo }.getOrNull()
            entity.setPresentationId(ProjectilePresentations.forShot(presentationWeapon(parameters), presentation))
        }

        if (entity is Projectile) {
            ProjectileCalibers.capture(entity, projectileInfo.caliberMm)
        }

        VehicleWeaponDamagePolicy.capture(entity, parameters)
        ProjectileReductionEligibility.capture(entity, parameters)

        val roundWeight = AircraftRoundConsolidation.launchWeight()
        if (roundWeight > 1) {
            AircraftRoundConsolidation.mark(entity, roundWeight)
        }

        if (requestedProfileId != null) {
            if (ProjectileProfiles.profileId(entity) == null) {
                VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                    parameters,
                    VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE,
                    "ENTITY_UNSUPPORTED"
                )
            } else if (ProjectileProfiles.resolve(entity) == null) {
                VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                    parameters,
                    VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE,
                    "PROFILE_UNAVAILABLE"
                )
            }
        }

        applyPerks(entity, data)
        if (entity is ExplosiveProjectile && entity is FarProjectileAccess && entity.farProjectileUsesBulletTtl()) {
            entity.setLife(ActiveProjectileReduction.effectiveBulletTtlTicks(entity.level()))
        }

        ProjectileProfiles.assignTypedSmallWhiteTracerPresentation(entity)
        runCatching { ProjectileProfiles.assignShotTracerPolicy(entity, parameters.projectileBeltTracer) }
        ProjectileProfiles.assignShotSequence(entity, currentProjectileShotSequence())

        val physicalRocket: PhysicalRocketFlight.Configuration?
        val physicalLaser: GuidedPhysicalRocketFlight.Configuration?
        val physicalTv: TvPhysicalRocketFlight.Configuration?
        val rocketMotor: RocketMotorFlight.Motor?
        try {
            val resolvedProfile = ProjectileProfiles.resolve(entity) ?: ProjectileProfiles.resolve(requestedProfileId)
            physicalTv = if (entity is WireGuideMissileEntity) TvPhysicalRocketFlight.fromProfile(resolvedProfile) else null
            physicalLaser = if (entity is WireGuideMissileEntity && physicalTv == null) {
                GuidedPhysicalRocketFlight.fromProfile(resolvedProfile)
            } else {
                null
            }

            if (entity !is WireGuideMissileEntity) {
                if (resolvedProfile?.extension(GuidedPhysicalRocketFlight.ID) != null) {
                    throw IllegalArgumentException("LASER motor requires a guided missile")
                }
                if (resolvedProfile?.extension(TvPhysicalRocketFlight.ID) != null) {
                    throw IllegalArgumentException("TV motor requires a guided missile")
                }
            }

            physicalRocket = if (entity is WireGuideMissileEntity) {
                null
            } else {
                val ext = resolvedProfile?.extension(PhysicalRocketFlight.ID)
                if (ext != null) {
                    if (entity !is SmallRocketEntity && entity !is MediumRocketEntity) {
                        throw IllegalArgumentException("Motor requires a supported rocket")
                    }
                    if (!ext.isJsonObject) {
                        throw IllegalArgumentException("Motor extension must be an object")
                    }
                    PhysicalRocketFlight.parseConfiguration(ext.asJsonObject)
                } else {
                    null
                }
            }

            rocketMotor = if (entity !is WireGuideMissileEntity && resolvedProfile != null) {
                val motor = RocketMotorFlight.parse(resolvedProfile)
                if (motor != null) {
                    if (entity !is SmallRocketEntity && entity !is MediumRocketEntity) {
                        throw IllegalArgumentException("Rocket motor requires a supported rocket")
                    }
                    if (physicalRocket != null) {
                        throw IllegalArgumentException("Rocket motor and physical rocket motor conflict")
                    }
                    motor
                } else {
                    null
                }
            } else {
                null
            }
        } catch (_: IllegalArgumentException) {
            VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                parameters,
                VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE,
                "INVALID_PHYSICAL_ROCKET_MOTOR"
            )
            return null
        }

        if (entity is WireGuideMissileEntity && physicalLaser == null && physicalTv == null) {
            val propulsion = ProjectileProfiles.guidedPropulsion(entity) ?: GuidedPropulsionProfile.DEFAULT
            velocity = propulsion.initialSpeed.toFloat()
        }

        return PreparedProjectile(entity, velocity, physicalRocket, physicalLaser, physicalTv, rocketMotor)
    }

    internal fun spawn(prepared: PreparedProjectile, parameters: ShootParameters): Boolean {
        val entity = prepared.entity
        entity.setPos(parameters.shootPosition)
        ProjectileProfiles.recordServerLaunchPosition(entity, entity.position())

        val physicalLaunchAxis: Vec3? = if (prepared.physicalRocket != null || prepared.physicalLaser != null || prepared.physicalTv != null) {
            try {
                require(finite(parameters.shootDirection) && parameters.shootDirection.lengthSqr() > 1.0e-12)
                applyTrajectory(entity, parameters.shootDirection, 1.0f, parameters.spread)
                val axis = entity.deltaMovement
                entity.deltaMovement = PhysicalRocketFlight.relativeLaunchMotion(axis, prepared.velocity.toDouble())
                axis
            } catch (_: IllegalArgumentException) {
                ProjectileProfiles.clearServerLaunchPosition(entity)
                VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                    parameters,
                    VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE,
                    "INVALID_PHYSICAL_ROCKET_LAUNCH_AXIS"
                )
                return false
            }
        } else if (prepared.rocketMotor != null) {
            if (!finite(parameters.shootDirection) || parameters.shootDirection.lengthSqr() <= 1.0e-12) {
                ProjectileProfiles.clearServerLaunchPosition(entity)
                VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                    parameters,
                    VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE,
                    "INVALID_ROCKET_MOTOR_LAUNCH_AXIS"
                )
                return false
            }
            applyTrajectory(
                entity,
                parameters.shootDirection.normalize(),
                (prepared.rocketMotor.exitSpeedMetresPerSecond * 0.32652 / 20.0).toFloat(),
                0.0
            )
            null
        } else {
            applyTrajectory(entity, parameters.shootDirection, prepared.velocity, parameters.spread)
            null
        }

        val projectileData = parameters.projectileData ?: parameters.data
        var shooterDelta = Vec3.ZERO
        if (projectileData.get(GunProp.ADD_SHOOTER_DELTA_MOVEMENT) && parameters.shooter != null) {
            val delta = parameters.shooter.rootVehicle?.deltaMovement
            if (delta != null) {
                shooterDelta = delta
                entity.deltaMovement = entity.deltaMovement.add(delta)
            }
        }

        if (entity is WireGuideMissileEntity && prepared.physicalLaser == null && prepared.physicalTv == null) {
            val propulsion = ProjectileProfiles.guidedPropulsion(entity) ?: GuidedPropulsionProfile.DEFAULT
            entity.initializeGuidedPropulsion(propulsion, entity.deltaMovement.subtract(shooterDelta), shooterDelta)
        }

        if (prepared.physicalLaser != null) {
            try {
                (entity as WireGuideMissileEntity).initializePhysicalLaserFlight(
                    prepared.physicalLaser,
                    requireNotNull(physicalLaunchAxis)
                )
            } catch (_: IllegalArgumentException) {
                ProjectileProfiles.clearServerLaunchPosition(entity)
                VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                    parameters,
                    VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE,
                    "INVALID_PHYSICAL_LASER_LAUNCH"
                )
                return false
            }
        }

        if (prepared.physicalTv != null) {
            try {
                (entity as WireGuideMissileEntity).initializePhysicalTvFlight(
                    prepared.physicalTv,
                    requireNotNull(physicalLaunchAxis)
                )
            } catch (_: IllegalArgumentException) {
                ProjectileProfiles.clearServerLaunchPosition(entity)
                VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                    parameters,
                    VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE,
                    "INVALID_PHYSICAL_TV_LAUNCH"
                )
                return false
            }
        }

        if (prepared.physicalRocket != null) {
            try {
                (entity as FastThrowableProjectile).initializePhysicalRocketFlight(
                    prepared.physicalRocket,
                    requireNotNull(physicalLaunchAxis)
                )
            } catch (_: IllegalArgumentException) {
                ProjectileProfiles.clearServerLaunchPosition(entity)
                VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                    parameters,
                    VehicleWeaponShotDiagnostics.Boundary.PROJECTILE_PROFILE,
                    "INVALID_PHYSICAL_ROCKET_LAUNCH_AXIS"
                )
                return false
            }
        }

        val motor = prepared.rocketMotor
        if (motor != null) {
            (entity as FastThrowableProjectile).initializeRocketMotorFlight(
                RocketMotorFlight.launch(motor, parameters.shootDirection, parameters.level.random)
            )
        }

        val groupSize = if (PairedGunImpact.supports(entity)) GunShotPairing.groupSize(parameters) else 1
        val stream = if (
            groupSize > 1 &&
            (parameters.shooter != null || (parameters.ammoSupplier is VehicleEntity && parameters.data.item is VehicleGun)) &&
            ProjectileVisualContinuation.supportsLaunch(entity)
        ) {
            GunShotPairing.stream(parameters)
        } else {
            null
        }

        if (stream != null) {
            val window = GunShotPairing.window(parameters.level)
            val group = window.lead(stream, groupSize)
            val leadEntity = group?.let { parameters.level.getEntity(it.id) }
            if (
                group != null &&
                leadEntity != null &&
                leadEntity.javaClass == entity.javaClass &&
                PairedGunImpact.canPairLead(leadEntity) &&
                ProjectileVisualContinuation.visualOnlyLaunch(entity, parameters)
            ) {
                PairedGunImpact.mark(leadEntity, entity)
                prepared.visualOnly = true
                ProjectileProfiles.clearServerLaunchPosition(entity)
                window.appended(stream, group)
                return true
            }
            PairedGunImpact.prepareLead(entity)
        }

        if (prepared.physicalRocket == null && prepared.physicalLaser == null && prepared.physicalTv == null && prepared.rocketMotor == null) {
            FlightRoundVisuals.prepare(entity, parameters)
        }

        val added = parameters.level.addFreshEntity(entity)
        if (added) {
            if (stream != null) {
                GunShotPairing.window(parameters.level).remember(stream, LeadWindow.Group(entity.uuid, groupSize))
            } else {
                GunShotPairing.closeIfOpen(parameters)
            }
        } else {
            FlightRoundVisuals.abort(entity)
            VehicleWeaponShotDiagnostics.recordProjectileBoundary(
                parameters,
                VehicleWeaponShotDiagnostics.Boundary.INSERTION,
                "LEVEL_REJECTED"
            )
            ProjectileProfiles.clearServerLaunchPosition(entity)
        }
        return added
    }

    private fun finite(value: Vec3): Boolean =
        value.x.isFinite() && value.y.isFinite() && value.z.isFinite()

    private fun adjustedVelocity(parameters: ShootParameters): Float {
        val data = parameters.projectileData ?: parameters.data
        return NominalProjectileMotion.launchSpeed(data, parameters.level, parameters.shootPosition).toFloat()
    }

    private fun configureCommon(entity: Entity, parameters: ShootParameters, data: GunData, velocity: Float) {
        val shooter = parameters.shooter
        if (entity is Projectile) {
            entity.owner = shooter
        }
        if (entity is ProjectileEntity) {
            entity.shooter(shooter)
                .damage(data.get(GunProp.DAMAGE).toFloat())
                .headShot(data.get(GunProp.HEADSHOT).toFloat())
                .zoom(parameters.zoom)
                .bypassArmorRate(data.get(GunProp.BYPASSES_ARMOR).toFloat())
                .setGunItemId(data.stack)
                .velocity(velocity)
        }
        if (entity is CustomDamageProjectile) {
            entity.setDamage(data.get(GunProp.DAMAGE).toFloat())
        }
        if (entity is CustomGravityEntity) {
            entity.setGravity(data.get(GunProp.GRAVITY).toFloat())
        }
        if (entity is ExplosiveProjectile) {
            entity.setExplosionDamage(data.get(GunProp.EXPLOSION_DAMAGE).toFloat())
            entity.setExplosionRadius(data.get(GunProp.EXPLOSION_RADIUS).toFloat())
            entity.setLife(
                VehicleShotPredictionService.effectiveBallisticLifetimeTicks(
                    data.vehicleWeaponIdentity != null ||
                        parameters.ammoSupplier is VehicleEntity ||
                        parameters.shooter?.rootVehicle is VehicleEntity,
                    EntityType.getKey(entity.type),
                    data.get(GunProp.PROJECTILE_LIFE),
                    velocity.toDouble()
                )
            )
        }
    }

    private fun configureTyped(entity: Entity, data: GunData) {
        val shellMode = ShellMode.parse(data.get(GunProp.SHELL_TYPE))
        if (entity is SmallCannonShellEntity) {
            if (shellMode === ShellMode.AA) {
                entity.antiAir(true)
            }
            val proxRadius = data.get(GunProp.PROXIMITY_FUZE_RADIUS)
            if (proxRadius.isFinite() && proxRadius > 0.0) {
                val proxArm = data.get(GunProp.PROXIMITY_ARM_DISTANCE)
                check(proxArm.isFinite() && proxArm >= 0.0) {
                    "[SBW ProximityFuze] ${data.id}: ProximityArmDistance must be finite and >= 0 when ProximityFuzeRadius > 0 (got $proxArm)"
                }
                entity.configureProximityFuze(proxRadius.toFloat(), proxArm.toFloat())
            }
        }
        if (entity is CannonShellEntity) {
            configureCannonShell(entity, data, shellMode)
        }
        if (entity is MediumRocketEntity) {
            configureMediumRocket(entity, data, shellMode)
        }
    }

    private fun configureCannonShell(entity: CannonShellEntity, data: GunData, mode: ShellMode) {
        when (mode) {
            ShellMode.AP -> {
                entity.setType(CannonShellEntity.Type.AP)
                entity.durability(data.get(GunProp.AP_DURABILITY))
            }
            ShellMode.HE -> entity.setType(CannonShellEntity.Type.HE)
            ShellMode.CM -> entity.setType(CannonShellEntity.Type.CM)
            ShellMode.WP -> entity.setType(CannonShellEntity.Type.WP)
            else -> return
        }
        if (mode === ShellMode.CM || mode === ShellMode.WP) {
            configureCannonSpread(entity, data)
        }
    }

    private fun configureMediumRocket(entity: MediumRocketEntity, data: GunData, mode: ShellMode) {
        when (mode) {
            ShellMode.AP -> {
                entity.setType(MediumRocketEntity.Type.AP)
                entity.durability(data.get(GunProp.AP_DURABILITY))
            }
            ShellMode.HE, ShellMode.HEAT -> entity.setType(MediumRocketEntity.Type.HE)
            ShellMode.CM -> entity.setType(MediumRocketEntity.Type.CM)
            else -> return
        }
        if (mode === ShellMode.CM) {
            entity.setSpreadAmount(data.get(GunProp.SPREAD_AMOUNT))
            entity.setSpreadAngle(data.get(GunProp.SPREAD_ANGLE))
        }
    }

    private fun configureCannonSpread(entity: CannonShellEntity, data: GunData) {
        entity.setSpreadAmount(data.get(GunProp.SPREAD_AMOUNT))
        entity.setSpreadAngle(data.get(GunProp.SPREAD_ANGLE))
    }

    @JvmStatic
    fun isLockTargetAllowed(parameters: ShootParameters, target: Entity): Boolean {
        val shooter = parameters.shooter ?: return true
        if (parameters.ammoSupplier !== shooter) return true
        val data = parameters.data
        var range = data.get(GunProp.SEEK_RANGE)
        if (data.get(GunProp.CAN_GUIDED_BY_RADAR)) {
            range = max(range, data.get(GunProp.MAX_GUIDED_RANGE))
        }
        if (target is VehicleEntity) {
            range *= max(1.0, target.computed().trackDistanceMultiply)
        }
        range += 16.0 + 8.0 * target.deltaMovement.length()
        return target.boundingBox.distanceToSqr(shooter.eyePosition) <= range * range
    }

    private fun configureGuidance(entity: Entity, parameters: ShootParameters) {
        val shooter = parameters.shooter
        if (entity is WireGuideMissileEntity && shooter?.vehicle != null) {
            entity.setLauncherVehicle(shooter.vehicle!!.uuid)
            parameters.weaponGuidanceContext?.let { entity.setLauncherWeaponGuidanceContext(it) }
        }
        if (entity is MissileProjectile && shooter != null) {
            val targetEntity = parameters.targetEntityUUID?.let { uuid ->
                EntityFindUtil.findEntity(shooter.level(), uuid.toString())?.takeIf { isLockTargetAllowed(parameters, it) }
            }
            if (targetEntity != null) {
                entity.setGuideType(ENTITY_GUIDANCE)
                entity.setTargetUuid(targetEntity.uuid.toString())
            } else if (parameters.targetPos != null) {
                entity.setGuideType(POSITION_GUIDANCE)
                entity.setTargetVec(parameters.targetPos)
            }
        }
        val vehicle = shooter?.vehicle as? VehicleEntity
        if (entity is SwarmDroneEntity && vehicle != null) {
            entity.setRotate(vehicle.getTurretVector(1.0f))
        }
    }

    private fun configureLaunchableData(
        entity: Entity,
        parameters: ShootParameters,
        gunData: GunData,
        projectileInfo: ProjectileInfo,
        projectileType: String
    ) {
        val info = if (projectileInfo.data != null) {
            projectileInfo
        } else {
            CustomData.LAUNCHABLE_ENTITY[projectileType]?.let { custom ->
                ProjectileInfo().apply {
                    itemId = projectileType
                    data = custom.data
                }
            } ?: return
        }

        val tag = LaunchableEntityTool.getModifiedTag(
            info,
            ShootData(
                parameters.shooter?.uuid,
                gunData.get(GunProp.DAMAGE),
                gunData.get(GunProp.EXPLOSION_DAMAGE),
                gunData.get(GunProp.EXPLOSION_RADIUS),
                gunData.get(GunProp.SPREAD)
            )
        )
        if (tag != null) {
            entity.load(tag)
        }
    }

    private fun applyPerks(entity: Entity, data: GunData) {
        for (type in Perk.Type.entries) {
            for (instance in data.perk.getInstances(type)) {
                instance.perk().modifyProjectile(data, instance, entity)
            }
        }
    }

    private fun applyTrajectory(entity: Entity, direction: Vec3, velocity: Float, spread: Double) {
        if (entity is Projectile) {
            entity.shoot(direction.x, direction.y, direction.z, velocity, spread.toFloat())
        } else {
            val random = RandomSource.create()
            val movement = direction.normalize()
                .add(
                    random.triangle(0.0, 0.0172275 * spread),
                    random.triangle(0.0, 0.0172275 * spread),
                    random.triangle(0.0, 0.0172275 * spread)
                )
                .scale(velocity.toDouble())
            entity.deltaMovement = movement
            entity.hasImpulse = true
            val horizontalDistance = movement.horizontalDistance()
            entity.yRot = (Mth.atan2(movement.x, movement.z) * 180.0 / Math.PI).toFloat()
            entity.xRot = (Mth.atan2(movement.y, horizontalDistance) * 180.0 / Math.PI).toFloat()
            entity.yRotO = entity.yRot
            entity.xRotO = entity.xRot
        }
    }

    private enum class ShellMode {
        AP,
        HE,
        HEAT,
        CM,
        WP,
        AA,
        UNKNOWN;

        companion object {
            fun parse(value: String): ShellMode {
                val normalized = value.trim().uppercase(Locale.ROOT)
                return entries.firstOrNull { it.name == normalized } ?: UNKNOWN
            }
        }
    }
}
