package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleIndex
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolutionStatus
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.OBB
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.LevelResource
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.RegisterCommandsEvent
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.server.ServerStoppingEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import java.nio.file.Files
import java.util.UUID
import kotlin.math.cos
import kotlin.math.sin

@Mod.EventBusSubscriber(modid = com.atsuishio.superbwarfare.Mod.MODID)
object FarProjectileTestScenario {
    private const val X = 4104
    private const val Z = 6152
    private const val Y = 220
    private const val DISTANCE = 512

    private val identity: UUID = UUID.nameUUIDFromBytes("OfflinePlayer:BvpDiagnostics".toByteArray(Charsets.UTF_8))
    private var active: Run? = null

    private fun allowed(player: ServerPlayer): Boolean {
        val server = player.server
        return DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios") &&
            server.isDedicatedServer &&
            !server.usesAuthentication() &&
            server.localIp == "127.0.0.1" &&
            server.port == 25579 &&
            server.playerCount == 1 &&
            player.gameProfile.name == "BvpDiagnostics" &&
            player.uuid == identity &&
            player.abilities.instabuild &&
            !player.isSpectator &&
            player.level().dimension() == Level.OVERWORLD &&
            Files.isRegularFile(server.getWorldPath(LevelResource.ROOT).resolve("sbw-disposable-tests.marker"))
    }

    @SubscribeEvent
    fun register(event: RegisterCommandsEvent) {
        val command: LiteralArgumentBuilder<CommandSourceStack> = Commands.literal("sbw_far_projectile_test")
            .requires { it.hasPermission(2) }

        for (kind in listOf("cannon", "bullet", "rocket", "aircraft_cannon", "aircraft_tracer", "aircraft_tracer_remote", "aircraft_tracer_pause")) {
            val branch = Commands.literal(kind)
            for (cover in listOf("clear", "wall", "denied")) {
                branch.then(Commands.literal(cover).executes { ctx ->
                    start(ctx.source.playerOrException, kind, cover == "wall", cover == "denied")
                })
            }
            if (kind == "bullet") {
                branch.then(Commands.literal("aircraft").executes { ctx ->
                    start(ctx.source.playerOrException, kind, wall = false, denied = false, aircraft = true)
                })
            }
            command.then(branch)
        }

        command.then(Commands.literal("cancel").executes { ctx ->
            val player = ctx.source.playerOrException
            if (allowed(player) && active?.player === player) {
                active?.finish("CANCELLED")
                1
            } else {
                0
            }
        })

        event.dispatcher.register(command)
    }

    @JvmOverloads
    @JvmStatic
    fun start(
        player: ServerPlayer,
        kind: String,
        wall: Boolean,
        denied: Boolean = false,
        aircraft: Boolean = false
    ): Int {
        if (!allowed(player) ||
            kind !in listOf("cannon", "bullet", "rocket", "aircraft_cannon", "aircraft_tracer", "aircraft_tracer_remote", "aircraft_tracer_pause")
        ) {
            return 0
        }
        if (active != null || EliteDiagnostics.isServerEnabled()) {
            player.sendSystemMessage(Component.literal("FAR_PROJECTILE refused: another fixture or capture is active"))
            return 0
        }
        if (FarTerrainServer.radius(player) < 536) {
            player.sendSystemMessage(Component.literal("FAR_PROJECTILE requires far radius>=536 (client/server view distance>=12); settings unchanged"))
            return 0
        }
        val run = Run(player, kind, wall, denied, aircraft)
        active = run
        try {
            run.prepare()
        } catch (e: Exception) {
            run.finish("PREPARE_FAILED: ${e.message}")
        }
        return if (active === run) 1 else 0
    }

    @SubscribeEvent
    fun tick(event: TickEvent.ServerTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val run = active ?: return
        try {
            run.tick()
        } catch (e: Exception) {
            active?.finish("FAILED: ${e.message}")
        }
    }

    @SubscribeEvent
    fun joined(event: EntityJoinLevelEvent) {
        active?.joined(event)
    }

    @SubscribeEvent
    fun stopping(@Suppress("unused") event: ServerStoppingEvent) {
        val run = active ?: return
        run.finish("SERVER_STOPPING")
        run.cleanup(true)
    }

    private class Run(
        val player: ServerPlayer,
        val kind: String,
        val wall: Boolean,
        val denied: Boolean,
        val aircraft: Boolean
    ) {
        val level: ServerLevel = player.serverLevel()
        private val oldPosition: Vec3 = player.position()
        private val oldYaw: Float = player.yRot
        private val oldPitch: Float = player.xRot
        private val oldFlying: Boolean = player.abilities.flying
        private val oldVelocity: Vec3 = player.deltaMovement
        private val saved = LinkedHashMap<BlockPos, BlockState>()
        private val owned = mutableListOf<Entity>()
        private val shots = mutableListOf<Projectile>()
        private lateinit var target: VehicleEntity
        private lateinit var weapon: VehicleEntity
        private var capture = false
        private var ticks = 0
        private var firedAt = -1
        private var terminalTicks = 0
        private var forcedPauseAt = -1
        private var hullBefore = 0.0f
        private var farSamples = 0
        private val diskLoaded = linkedSetOf<UUID>()
        private var preconditionState = ""
        private var finishReason: String? = null
        private var cleanupTicks = 0
        private var cleanupPending = mutableListOf<Entity>()
        private var terminalHull: Float? = null
        private var terminalTargetRemoved: Boolean? = null
        private val muzzle = Vec3(X + 0.5, Y + 1.25, Z + 0.5)

        private fun record(event: String, vararg fields: Any?) {
            EliteDiagnostics.record(
                player,
                "far_projectile_test",
                event,
                "kind", kind,
                "wall", wall,
                "denied", denied,
                "target_aircraft", aircraft,
                *fields
            )
        }

        fun joined(event: EntityJoinLevelEvent) {
            val entity = event.entity
            if (entity.level() !== level) return
            if (owned.none { it.uuid == entity.uuid }) return
            if (event.loadedFromDisk()) {
                diskLoaded.add(entity.uuid)
            }
            record(
                "OWNED_ENTITY_LOADED",
                "entity", entity.uuid,
                "from_disk", event.loadedFromDisk(),
                "age", entity.tickCount,
                "position", entity.position()
            )
        }

        private fun resolveVehicle(previous: VehicleEntity, role: String): VehicleEntity? {
            val found = level.getEntity(previous.uuid) as? VehicleEntity ?: return null
            check(found.tags.contains("sbw_far_projectile_test")) { "Owned $role UUID lost fixture tag" }
            if (found.isRemoved) return null
            if (found !== previous) {
                owned.add(found)
                record(
                    "OWNED_ENTITY_REBOUND",
                    "role", role,
                    "entity", found.uuid,
                    "from_disk_observed", diskLoaded.contains(found.uuid),
                    "age", found.tickCount,
                    "previous_removed", previous.isRemoved,
                    "previous_removal_reason", previous.removalReason
                )
            }
            return found
        }

        private fun vehicle(id: String): VehicleEntity {
            val key = if (':' in id) ResourceLocation(id) else ResourceLocation("superbwarfare", id)
            val entity = BuiltInRegistries.ENTITY_TYPE.getOptional(key).orElseThrow().create(level)
            return entity as? VehicleEntity ?: throw IllegalStateException("$id is not a vehicle")
        }

        private fun put(pos: BlockPos, state: BlockState) {
            check(level.getBlockEntity(pos) == null) { "Fixture refuses block entities at $pos" }
            saved.putIfAbsent(pos.immutable(), level.getBlockState(pos))
            check(level.setBlock(pos, state, 3) || level.getBlockState(pos) == state)
        }

        fun prepare() {
            player.sendSystemMessage(Component.literal(EliteDiagnostics.startForEntities(player.server, setOf(player.uuid))))
            capture = EliteDiagnostics.isServerEnabled()
            check(capture) { "Diagnostic capture unavailable" }

            for (dz in listOf(0, 384, DISTANCE)) {
                level.getChunk(X shr 4, (Z + dz) shr 4)
            }
            check(!level.isPositionEntityTicking(BlockPos(X, Y, Z + DISTANCE))) { "Target is in native simulation" }

            for (dz in listOf(0, DISTANCE)) {
                for (dx in -5..5) {
                    for (zOff in -5..5) {
                        put(BlockPos(X + dx, Y - 1, Z + dz + zOff), Blocks.BEDROCK.defaultBlockState())
                    }
                }
            }

            if (wall) {
                for (dx in -5..5) {
                    for (dy in -1..32) {
                        put(BlockPos(X + dx, Y + dy, Z + 384), Blocks.BEDROCK.defaultBlockState())
                    }
                }
            }

            val prototype = vehicle(if (aircraft) "berts_vehicle_pack:mig_19s" else "t_90a")
            check(!aircraft || prototype.isFixedWingFlightVehicle()) { "Aircraft wake test requires the fixed-wing provider" }
            prototype.moveTo(X + 0.5, Y.toDouble(), Z + DISTANCE + 0.5, 180.0f, 0.0f)
            prototype.isNoGravity = true
            val tag = CompoundTag()
            check(prototype.save(tag)) { "Cannot serialize target" }
            target = EntityType.loadEntityRecursive(tag, level) { it } as? VehicleEntity
                ?: throw IllegalStateException("Cannot deserialize target")
            target.addTag("sbw_far_projectile_test")
            owned.add(target)
            EliteDiagnostics.includeServerEntity(target.uuid)
            check(level.addFreshEntity(target)) { "Target rejected" }

            val weaponType = when (kind) {
                "rocket" -> "ah_6"
                "aircraft_cannon", "aircraft_tracer", "aircraft_tracer_remote", "aircraft_tracer_pause" -> "berts_vehicle_pack:yak_3"
                else -> "t_90a"
            }
            weapon = vehicle(weaponType)
            weapon.moveTo(X + 4.5, Y.toDouble(), Z + 0.5, 0.0f, 0.0f)
            weapon.isNoGravity = true
            weapon.addTag("sbw_far_projectile_test")
            owned.add(weapon)
            EliteDiagnostics.includeServerEntity(weapon.uuid)
            check(level.addFreshEntity(weapon)) { "Weapon rejected" }

            player.teleportTo(level, X + 0.5, Y.toDouble(), Z - 2.0 + 0.5, 0.0f, 0.0f)
            player.deltaMovement = Vec3.ZERO
            player.abilities.flying = true
            player.onUpdateAbilities()

            record(
                "PREPARED",
                "target", target.uuid,
                "weapon", weapon.uuid,
                "distance", DISTANCE,
                "cold_method", "NBT_RECREATED_FULL",
                "target_age", target.tickCount,
                "native_ticking", level.isPositionEntityTicking(target.blockPosition()),
                "target_position", target.position(),
                "muzzle", muzzle
            )
        }

        fun tick() {
            if (finishReason != null) {
                cleanup()
                return
            }
            ticks++
            if (!allowed(player) || player.serverLevel() !== level) {
                finish("GATE_LOST")
                return
            }
            if (ticks > 1800) {
                finish("TIMEOUT")
                return
            }
            if (firedAt < 0) {
                val previousAge = target.tickCount
                val resolvedTarget = resolveVehicle(target, "target")?.also { target = it }
                val resolvedWeapon = resolveVehicle(weapon, "weapon")?.also { weapon = it }
                val chunkPos = target.chunkPosition()
                val full = level.chunkSource.getChunkNow(chunkPos.x, chunkPos.z) != null
                val entitiesLoaded = level.areEntitiesLoaded(chunkPos.toLong())
                val leased = FarTerrainServer.ownsTerrainTicket(level, chunkPos.toLong())
                val nativeTicking = level.isPositionEntityTicking(target.blockPosition())
                val terrainReady = resolvedTarget != null && FarTerrainServer.ready(player, target)

                val state = listOf(
                    target.isRemoved,
                    previousAge,
                    target.tickCount,
                    nativeTicking,
                    full,
                    entitiesLoaded,
                    leased,
                    resolvedTarget != null,
                    resolvedWeapon != null,
                    terrainReady
                ).joinToString()

                if (state != preconditionState || ticks % 100 == 0) {
                    preconditionState = state
                    record(
                        "PREFIRE_PRECONDITIONS",
                        "tick", ticks,
                        "target", target.uuid,
                        "target_removed", target.isRemoved,
                        "removal_reason", target.removalReason,
                        "previous_age", previousAge,
                        "target_age", target.tickCount,
                        "native_ticking", nativeTicking,
                        "full", full,
                        "entities_loaded", entitiesLoaded,
                        "terrain_ticket", leased,
                        "target_accessible", resolvedTarget != null,
                        "weapon_accessible", resolvedWeapon != null,
                        "terrain_ready", terrainReady,
                        "from_disk_observed", diskLoaded.contains(target.uuid)
                    )
                }

                check(previousAge == 0 && target.tickCount == 0) { "Cold target ticked before first shot" }
                check(!nativeTicking) { "Cold target chunk entered native simulation before first shot" }
                if (!full || !entitiesLoaded || !leased || resolvedTarget == null || resolvedWeapon == null || !terrainReady) {
                    return
                }
                if (kind.startsWith("aircraft_tracer")) {
                    val wc = weapon.chunkPosition()
                    val weaponNeighborhoodReady = level.isPositionEntityTicking(weapon.blockPosition()) &&
                        (-2..2).all { dx ->
                            (-2..2).all { dz ->
                                val x = wc.x + dx
                                val z = wc.z + dz
                                level.chunkSource.getChunkNow(x, z) != null && level.areEntitiesLoaded(ChunkPos.asLong(x, z))
                            }
                        }
                    if (!weaponNeighborhoodReady) return
                }
                fire()
            } else {
                for (shot in shots) {
                    if (kind == "aircraft_tracer_pause" && !shot.isRemoved) {
                        if (forcedPauseAt < 0 && shot.tickCount >= 4) {
                            forcedPauseAt = ticks
                            shot.canUpdate(false)
                            record("FORCED_PAUSE", "projectile", shot.uuid)
                        } else if (forcedPauseAt >= 0 && ticks == forcedPauseAt + 20) {
                            shot.canUpdate(true)
                            record("FORCED_RESUME", "projectile", shot.uuid)
                        }
                    }
                    val notTicking = !level.isPositionEntityTicking(shot.blockPosition())
                    if (!shot.isRemoved && notTicking && shot.position().distanceToSqr(muzzle) > 16384.0) {
                        farSamples++
                    }
                    record(
                        "SHOT_STATE",
                        "projectile", shot.uuid,
                        "position", shot.position(),
                        "age", shot.tickCount,
                        "flight_elapsed_ticks", ticks - firedAt,
                        "simulation_lag_ticks", ticks - firedAt - shot.tickCount,
                        "velocity", shot.deltaMovement,
                        "native_ticking", !notTicking,
                        "removed", shot.isRemoved,
                        "removal_reason", shot.removalReason,
                        "hull", target.health,
                        "target_removed", target.isRemoved,
                        "target_age", target.tickCount,
                        "target_native_ticking", level.isPositionEntityTicking(target.blockPosition())
                    )
                }

                if (shots.all { it.isRemoved }) {
                    terminalTicks++
                }
                if (terminalTicks >= (if (aircraft) 20 else 5) || ticks - firedAt > 2500) {
                    finish("OBSERVED")
                }
            }
        }

        private fun fire() {
            check(
                !target.isRemoved &&
                    target.tickCount == 0 &&
                    level.getEntity(target.uuid) === target &&
                    !level.isPositionEntityTicking(target.blockPosition())
            ) { "Cold target changed at first-shot boundary" }

            val bodyObb = target.getOBBs().firstOrNull { it.part == OBB.Part.BODY }
                ?: throw IllegalStateException("No BODY OBB")
            val aim = OBB.vector3dToVec3(bodyObb.center)
            check(aim.distanceToSqr(target.position()) < 100.0) { "Cold target OBB was not initialized in world space" }

            record(
                "FIRST_SHOT_GEOMETRY",
                "target", target.uuid,
                "target_age", target.tickCount,
                "cold_method", if (diskLoaded.contains(target.uuid)) "DISK_RELOADED_FULL" else "NBT_RECREATED_FULL",
                "position", target.position(),
                "body_center", aim,
                "obb_count", target.getOBBs().size,
                "full", level.chunkSource.getChunkNow(target.chunkPosition().x, target.chunkPosition().z) != null,
                "native_ticking", level.isPositionEntityTicking(target.blockPosition())
            )

            val weaponName = when (kind) {
                "bullet" -> "MachineGun"
                "cannon", "aircraft_cannon", "aircraft_tracer", "aircraft_tracer_remote", "aircraft_tracer_pause" -> "Cannon"
                else -> "Rocket"
            }
            weapon.modifyGunData(weaponName) { data ->
                data.resetStatus()
                data.reload.setPendingProgressPercent(0)
                data.ammo.set(10)
                data.selectedAmmoType.set(0)
                data.projectileBeltPhase.set(if (kind.startsWith("aircraft_tracer")) 3 else 0)
                data.fireIndex.reset()
                data.virtualAmmo.set(if (data.useBackpackAmmo()) data.get(GunProp.AMMO_COST_PER_SHOOT) else 0)
                data.heat.set(0.0)
                data.overHeat.set(false)
            }
            val gunData = weapon.getGunData(weaponName) ?: throw IllegalStateException("Missing native weapon $weaponName")
            val belt = gunData.resolveProjectileBelt()
            check(belt.status != ProjectileBeltResolutionStatus.INVALID) { "Invalid authored belt: ${belt.failure}" }

            record(
                "WEAPON_READINESS",
                "weapon", weapon.uuid,
                "weapon_name", weaponName,
                "uses_reserve_ammo", gunData.useBackpackAmmo(),
                "magazine", gunData.get(GunProp.MAGAZINE),
                "magazine_ammo", gunData.ammo.get(),
                "virtual_ammo", gunData.virtualAmmo.get(),
                "available_ammo", gunData.currentAvailableAmmo(weapon),
                "ammo_cost", gunData.get(GunProp.AMMO_COST_PER_SHOOT),
                "projectile_amount", gunData.get(GunProp.PROJECTILE_AMOUNT),
                "reloading", gunData.reloading(),
                "charging", gunData.charging(),
                "bolt_needed", gunData.bolt.needed.get(),
                "overheated", gunData.overHeat.get(),
                "heat", gunData.heat.get(),
                "can_shoot", gunData.canShoot(weapon)
            )

            val projectileData = belt.projectileData ?: gunData
            val direction = solveAim(
                aim,
                NominalProjectileMotion.launchSpeed(projectileData, level, muzzle),
                projectileData.get(GunProp.GRAVITY).toFloat().toDouble()
            )
            hullBefore = target.health
            val frame = weapon.resolveMuzzleFrame(weaponName, 1.0f)
                ?: throw IllegalStateException("No muzzle frame for weapon $weaponName")
            val result = gunData.shootWithResult(
                ShootParameters(
                    weapon,
                    player,
                    level,
                    muzzle,
                    direction,
                    gunData,
                    0.0,
                    true,
                    null,
                    null,
                    false,
                    null,
                    null,
                    frame.frameReference,
                    null,
                    belt.projectileData,
                    belt.round?.tracer
                )
            )
            record(
                "WEAPON_AFTER_SHOT",
                "weapon", weapon.uuid,
                "weapon_name", weaponName,
                "accepted", result.accepted,
                "rejection_reason", result.reason,
                "magazine_ammo", gunData.ammo.get(),
                "virtual_ammo", gunData.virtualAmmo.get(),
                "available_ammo", gunData.currentAvailableAmmo(weapon)
            )
            check(result.accepted) { "Native gun factory rejected: ${result.reason}" }

            for (id in result.spawnedProjectileIds) {
                val projectile = level.getEntity(id) as? Projectile
                    ?: throw IllegalStateException("Factory projectile unavailable: $id")
                owned.add(projectile)
                shots.add(projectile)
                EliteDiagnostics.includeServerEntity(id)
                if (denied) {
                    projectile.canUpdate(false)
                    record("UPDATE_DENIED", "projectile", id, "game_time", level.gameTime)
                }
                record(
                    "SHOT",
                    "projectile", id,
                    "type", BuiltInRegistries.ENTITY_TYPE.getKey(projectile.type),
                    "position", projectile.position(),
                    "velocity", projectile.deltaMovement,
                    "aim", aim,
                    "target", target.uuid,
                    "hull_before", hullBefore,
                    "lifetime", (projectile as? FarProjectileAccess)?.farProjectileLifetimeTicks()
                )
                check(
                    projectile.position().distanceToSqr(muzzle) < 0.0025 &&
                        projectile.deltaMovement.normalize().dot(direction) > 0.999
                ) { "Actual launch differs from planned native factory launch" }
            }

            if (kind == "aircraft_tracer_remote") {
                player.teleportTo(level, muzzle.x + 400.0, muzzle.y + 4.0, muzzle.z + 256.0, 90.0f, 0.0f)
                player.deltaMovement = Vec3.ZERO
                record("REMOTE_OBSERVER", "position", player.position(), "muzzle", muzzle)
            }

            check(shots.size == gunData.get(GunProp.PROJECTILE_AMOUNT)) {
                "Factory count differs from authored projectile amount: ${shots.size}"
            }
            firedAt = ticks
        }

        private fun solveAim(aim: Vec3, speed: Double, gravity: Double): Vec3 {
            check(speed.isFinite() && speed > 0.0 && gravity.isFinite() && gravity >= 0.0)
            val flat = Vec3(aim.x - muzzle.x, 0.0, aim.z - muzzle.z).normalize()
            val range = aim.subtract(muzzle).horizontalDistance()

            fun direction(angle: Double): Vec3 = flat.scale(cos(angle)).add(0.0, sin(angle), 0.0)

            fun arrival(angle: Double): Double {
                var pos = Vec3.ZERO
                var vel = direction(angle).scale(speed)
                repeat(2400) {
                    val next = pos.add(vel)
                    if (next.horizontalDistance() >= range) {
                        return muzzle.y + pos.y + (next.y - pos.y) * ((range - pos.horizontalDistance()) / (next.horizontalDistance() - pos.horizontalDistance()))
                    }
                    pos = next
                    vel = if (kind == "bullet") {
                        NominalProjectileMotion.afterStep(vel, gravity)
                    } else {
                        NominalProjectileMotion.afterFastThrowableAirStep(vel, gravity)
                    }
                }
                throw IllegalStateException("Native trajectory cannot reach fixture")
            }

            var low = -0.4
            var high = 0.7
            check(arrival(low) < aim.y && arrival(high) > aim.y) { "Target outside bounded low trajectory" }
            repeat(40) {
                val mid = (low + high) / 2.0
                if (arrival(mid) < aim.y) {
                    low = mid
                } else {
                    high = mid
                }
            }
            return direction((low + high) / 2.0)
        }

        fun finish(reason: String) {
            if (active !== this) return
            if (finishReason != null) {
                record("CLEANUP_FAILED", "reason", reason)
                cleanup(true)
                return
            }
            finishReason = reason
            terminalHull = if (::target.isInitialized) target.health else null
            terminalTargetRemoved = if (::target.isInitialized) target.isRemoved else null
            cleanupPending = owned.distinctBy { it.uuid }.toMutableList()
            record("CLEANUP_STARTED", "reason", reason, "owned_entities", cleanupPending.size)
            cleanup()
        }

        fun cleanup(force: Boolean = false) {
            if (active !== this || finishReason == null) return
            cleanupTicks++
            val iterator = cleanupPending.iterator()
            while (iterator.hasNext()) {
                val previous = iterator.next()
                var current: Entity? = level.getEntity(previous.uuid) ?: previous.takeIf { !it.isRemoved }
                if (current == null && previous.removalReason?.shouldDestroy() != true) {
                    if (force) continue
                    val chunk = previous.chunkPosition()
                    level.getChunk(chunk.x, chunk.z)
                    current = level.getEntity(previous.uuid)
                    if (current == null) {
                        if (cleanupTicks < 3 || !level.areEntitiesLoaded(chunk.toLong())) continue
                        if (previous is VehicleEntity && FarVehicleIndex.get(level).positions.containsKey(previous.uuid)) continue
                    }
                }
                if (current != null) {
                    if (current is VehicleEntity && !current.tags.contains("sbw_far_projectile_test")) {
                        record("CLEANUP_REFUSED", "entity", current.uuid, "reason", "fixture_tag_missing")
                        continue
                    }
                    if (!current.isRemoved) {
                        current.discard()
                    }
                }
                iterator.remove()
            }

            if (cleanupPending.isEmpty() || cleanupTicks >= 200 || force) {
                active = null
                val finalReason = finishReason
                record(
                    "FINISHED",
                    "reason", finalReason,
                    "ticks", ticks,
                    "shots", shots.size,
                    "far_samples", farSamples,
                    "hull_before", hullBefore,
                    "hull_after", terminalHull,
                    "target_removed", terminalTargetRemoved,
                    "wall_unchanged_hull", if (wall && firedAt >= 0) terminalHull == hullBefore else null,
                    "cleanup_complete", cleanupPending.isEmpty(),
                    "cleanup_ticks", cleanupTicks,
                    "cleanup_pending_uuids", cleanupPending.map { it.uuid }.joinToString(","),
                    "review_required", "Verify far_projectile SIMULATED + native impact/contact/dispatch and wall block event; OBSERVED is not PASS"
                )
                try {
                    for ((pos, state) in saved) {
                        level.setBlock(pos, state, 3)
                    }
                    player.teleportTo(level, oldPosition.x, oldPosition.y, oldPosition.z, oldYaw, oldPitch)
                    player.deltaMovement = oldVelocity
                    player.abilities.flying = oldFlying
                    player.onUpdateAbilities()
                } finally {
                    if (capture) {
                        player.sendSystemMessage(Component.literal(EliteDiagnostics.stop(player.server)))
                    }
                    player.sendSystemMessage(
                        Component.literal(
                            "FAR_PROJECTILE finished=$finalReason; inspect capture for actual impact and traversal; far_samples=$farSamples; cleanup_pending=${cleanupPending.map { it.uuid }}"
                        )
                    )
                }
            }
        }
    }
}
