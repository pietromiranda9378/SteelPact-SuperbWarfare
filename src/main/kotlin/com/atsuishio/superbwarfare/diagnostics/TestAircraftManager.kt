package com.atsuishio.superbwarfare.diagnostics

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingExternalPilot
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.render.VehicleChunkTicketPolicy
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.diagnostics.TestAircraftRoster.Era
import com.atsuishio.superbwarfare.diagnostics.TestAircraftRoster.Role
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.commands.CommandSourceStack
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.TicketType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.server.ServerStoppingEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.registries.ForgeRegistries
import java.util.IdentityHashMap
import java.util.Random
import java.util.UUID

@EventBusSubscriber(modid = "superbwarfare")
object TestAircraftManager {
    const val TAG: String = "sbw_test_aircraft"
    private const val DATA: String = "SbwTestAircraft"
    private const val WRECK_TICKS: Long = 600L
    private const val STUCK_SPEED: Double = 0.2
    private const val STUCK_TICKS: Int = 100
    private val TICKET_AHEAD: IntArray = intArrayOf(0, 1, 2, 5)
    private val ticket: TicketType<UUID> = TicketType.create("sbw_test_aircraft", UUID::compareTo, 40)
    private val runs = IdentityHashMap<VehicleEntity, Run>()
    private val random = Random()

    fun live(): Int = runs.values.count { it.wreckedAt == null }

    fun spawn(source: CommandSourceStack, era: Era, role: Role, distance: Int, amount: Int): String {
        require(TestAircraftPlacement.validDistance(distance)) { "Distance must be 0..1000 blocks." }
        require(TestAircraftPlacement.validAmount(amount)) { "Amount must be 1..5." }
        require(live() + amount <= TestAircraftPlacement.MAX_LIVE) {
            "${live()} test aircraft are flying; the limit is 20. Wait for them to expire or use /sbw test terminate."
        }

        val level = source.level
        val player = source.entity as? ServerPlayer
        val origin = player?.position() ?: source.position
        val notes = ArrayList<String>()
        val candidates = TestAircraftRoster.ids(era, role)
            .filter { id ->
                val key = ResourceLocation.tryParse(id)
                val valid = key != null && ForgeRegistries.ENTITY_TYPES.containsKey(key)
                if (!valid) notes.add("$id is not registered")
                valid
            }
            .toMutableList()

        require(candidates.isNotEmpty()) {
            "No ${era.id} ${role.id} is registered (${notes.joinToString()})."
        }

        val bearings = TestAircraftPlacement.bearings(amount, random)
        val direction = if (random.nextBoolean()) 1 else -1
        val picks = TestAircraftPlacement.picks(candidates.toList(), amount, random).toMutableList()
        val spawned = ArrayList<String>()

        for (index in 0 until amount) {
            var vehicle: VehicleEntity? = null
            var strategy: FixedWingFlightStrategy? = null

            while (vehicle == null && candidates.isNotEmpty()) {
                val id = picks.getOrNull(index)?.takeIf { it in candidates }
                    ?: candidates[random.nextInt(candidates.size)]
                val created = ForgeRegistries.ENTITY_TYPES.getValue(ResourceLocation(id))?.create(level) as? VehicleEntity
                val flight = created?.takeIf { it.vehicleType == VehicleType.AIRPLANE }
                    ?.resolveVehicleFlightStrategy() as? FixedWingFlightStrategy
                if (created != null && flight != null) {
                    vehicle = created
                    strategy = flight
                } else {
                    created?.discard()
                    candidates.remove(id)
                    notes.add("$id has no fixed-wing flight model")
                    if (index < picks.size) {
                        picks[index] = ""
                    }
                }
            }

            if (vehicle == null || strategy == null) break

            val result = place(
                source,
                level,
                player,
                origin,
                vehicle,
                strategy,
                era,
                role,
                distance,
                bearings[index],
                direction,
                index,
                amount
            )
            if (result == null) {
                notes.add("slot ${index + 1}: no airspace there")
            } else {
                spawned.add(result)
            }
        }

        require(spawned.isNotEmpty()) {
            "No test aircraft spawned${if (notes.isEmpty()) "" else " (${notes.joinToString("; ")})"}."
        }

        return buildString {
            append("Spawned ${spawned.size} ${era.id} ${role.id}${if (spawned.size == 1) "" else "s"}: ")
            append(spawned.joinToString(", "))
            append(if (distance == 0) ", right above you." else ", $distance blocks out.")
            append(" They despawn in 5:00, or use /sbw test terminate.")
            if (notes.isNotEmpty()) {
                append(" Skipped: ${notes.distinct().joinToString("; ")}.")
            }
        }
    }

    private fun place(
        source: CommandSourceStack,
        level: ServerLevel,
        player: ServerPlayer?,
        origin: Vec3,
        vehicle: VehicleEntity,
        strategy: FixedWingFlightStrategy,
        era: Era,
        role: Role,
        distance: Int,
        bearing: Double,
        direction: Int,
        index: Int,
        amount: Int
    ): String? {
        val (dx, dz) = TestAircraftPlacement.offset(distance.toDouble(), bearing)
        val x = origin.x + dx
        val z = origin.z + dz
        val column = BlockPos.containing(x, origin.y, z)
        if (!level.worldBorder.isWithinBounds(column)) {
            vehicle.discard()
            return null
        }

        val terrain = level.getHeight(Types.MOTION_BLOCKING, column.x, column.z).toDouble()
        val y = TestAircraftPlacement.altitude(origin.y, terrain, role == Role.BOMBER, index, amount, level.maxBuildHeight)
            ?: run {
                vehicle.discard()
                return null
            }

        val heading = TestAircraftPlacement.heading(bearing, distance, direction).toFloat()
        val speed = TestAircraftPilotLogic.cruiseSpeed(strategy.handling)
        vehicle.moveTo(x, y, z, heading, 0.0f)
        vehicle.applyVehicleFlightAttitude(heading, 0.0f, 0.0f)
        vehicle.deltaMovement = Vec3.directionFromRotation(0.0f, heading).scale(speed / 20.0)
        vehicle.setOnGround(false)
        vehicle.setLastDriverUUID("")
        vehicle.isInvulnerable = false
        runCatching { vehicle.setEnergy(vehicle.getMaxEnergy()) }
        if (vehicle.hasFixedWingLandingGear()) {
            vehicle.setGearUp(true)
            vehicle.setSynchedGearRot(1.0f)
        }

        vehicle.addTag(TAG)
        vehicle.persistentData.put(
            DATA,
            CompoundTag().apply {
                putLong("SpawnTick", level.gameTime)
                putString("Anchor", player?.uuid?.toString() ?: "")
                putString("Era", era.id)
                putString("Role", role.id)
            }
        )

        val stagger = TestAircraftPlacement.STAGGER * index
        val area = area(origin, distance, stagger, level)
        val pilot = TestAircraftPilot(role == Role.FIGHTER, random.nextLong(), direction, area)
        val run = Run(vehicle, level, pilot, player?.uuid, origin, level.gameTime, distance, stagger)
        runs[vehicle] = run
        FixedWingExternalPilot.register(vehicle, pilot)

        try {
            updateTickets(run)
            require(level.addFreshEntity(vehicle)) {
                "The server rejected the aircraft spawn."
            }
            vehicle.health = vehicle.maxHealth
        } catch (e: Exception) {
            remove(run, true)
            throw e
        }

        Mod.LOGGER.info(
            "Test aircraft {} spawned by {} at {} {} {}",
            vehicle.type.descriptionId,
            source.textName,
            x.toInt(),
            y.toInt(),
            z.toInt()
        )
        return vehicle.type.description.string
    }

    private fun area(anchor: Vec3, distance: Int, stagger: Double, level: ServerLevel): TestAircraftArea {
        return TestAircraftArea(
            anchor.x,
            anchor.y,
            anchor.z,
            TestAircraftPlacement.orbitRadius(distance),
            TestAircraftPlacement.leashRadius(distance),
            TestAircraftPilotLogic.ceiling(anchor.y, level.maxBuildHeight.toDouble()),
            stagger
        )
    }

    fun terminate(server: MinecraftServer): String {
        val removed = HashSet<UUID>()
        for (run in runs.values.toList()) {
            if (!run.vehicle.isRemoved) {
                removed.add(run.vehicle.uuid)
            }
            remove(run, true)
        }
        for (level in server.allLevels) {
            for (entity in level.allEntities.toList()) {
                if (TAG in entity.tags && !entity.isRemoved) {
                    removed.add(entity.uuid)
                    entity.discard()
                }
            }
        }
        return "Removed ${removed.size} test aircraft."
    }

    private fun updateTickets(run: Run) {
        val vehicle = run.vehicle
        val motion = vehicle.deltaMovement
        val covered = VehicleChunkTicketPolicy.coverage(run.level, vehicle.chunkPosition()) ==
            VehicleChunkTicketPolicy.Coverage.PLAYER_TICKING
        val needed = if (covered) {
            LinkedHashSet()
        } else {
            TICKET_AHEAD.mapTo(LinkedHashSet()) { ahead ->
                ChunkPos(BlockPos.containing(vehicle.position().add(motion.scale(ahead.toDouble()))))
            }
        }

        for (old in run.tickets - needed) {
            run.level.chunkSource.removeRegionTicket(ticket, old, 2, vehicle.uuid)
        }
        for (pos in needed) {
            if (pos !in run.tickets || run.level.gameTime % 20L == 0L) {
                run.level.chunkSource.addRegionTicket(ticket, pos, 2, vehicle.uuid)
            }
        }
        run.tickets.clear()
        run.tickets.addAll(needed)
    }

    private fun remove(run: Run, discard: Boolean) {
        runs.remove(run.vehicle)
        FixedWingExternalPilot.unregister(run.vehicle)
        for (pos in run.tickets) {
            run.level.chunkSource.removeRegionTicket(ticket, pos, 2, run.vehicle.uuid)
        }
        run.tickets.clear()
        if (discard && !run.vehicle.isRemoved) {
            run.vehicle.discard()
        }
    }

    private fun anchorPlayer(run: Run): ServerPlayer? {
        val id = run.anchorPlayer ?: return null
        return run.level.server.playerList.getPlayer(id)?.takeIf { it.level() == run.level }
    }

    @SubscribeEvent
    fun tick(event: ServerTickEvent) {
        if (event.phase != Phase.START || runs.isEmpty()) return
        for (run in runs.values.toList()) {
            val vehicle = run.vehicle
            val now = run.level.gameTime
            if (vehicle.isRemoved) {
                remove(run, false)
                continue
            }
            if (vehicle.isWreck || vehicle.health <= 0.0f) {
                val since = run.wreckedAt ?: now.also {
                    run.wreckedAt = it
                    FixedWingExternalPilot.unregister(vehicle)
                }
                if (now - since >= WRECK_TICKS) {
                    remove(run, true)
                } else {
                    updateTickets(run)
                }
                continue
            }
            if (TestAircraftPlacement.expired(run.spawnTick, now)) {
                remove(run, true)
                continue
            }
            if (vehicle.passengers.any { it is Player }) {
                vehicle.removeTag(TAG)
                vehicle.persistentData.remove(DATA)
                remove(run, false)
                anchorPlayer(run)?.sendSystemMessage(
                    Component.literal("${vehicle.type.description.string} was boarded and is no longer a test aircraft.")
                )
                continue
            }
            if (run.pilot.faulted) {
                Mod.LOGGER.warn("Test aircraft {} removed: its pilot produced a non-finite command", vehicle.uuid)
                remove(run, true)
                continue
            }
            run.slowTicks = if (!vehicle.onGround() && vehicle.deltaMovement.length() < STUCK_SPEED) run.slowTicks + 1 else 0
            if (run.slowTicks >= STUCK_TICKS) {
                Mod.LOGGER.warn("Test aircraft {} removed: stuck below {} blocks per tick for 5 s", vehicle.uuid, STUCK_SPEED)
                remove(run, true)
                continue
            }
            anchorPlayer(run)?.let { run.anchor = it.position() }
            run.pilot.area = area(run.anchor, run.distance, run.stagger, run.level)
            updateTickets(run)
        }
    }

    @SubscribeEvent
    fun joined(event: EntityJoinLevelEvent) {
        if (event.level is ServerLevel && TAG in event.entity.tags && event.entity !in runs) {
            event.isCanceled = true
            event.entity.discard()
        }
    }

    @SubscribeEvent
    fun stopping(event: ServerStoppingEvent) {
        runs.values.toList().forEach { remove(it, true) }
        runs.clear()
        FixedWingExternalPilot.clear()
    }

    private class Run(
        val vehicle: VehicleEntity,
        val level: ServerLevel,
        val pilot: TestAircraftPilot,
        val anchorPlayer: UUID?,
        var anchor: Vec3,
        val spawnTick: Long,
        val distance: Int,
        val stagger: Double
    ) {
        val tickets = LinkedHashSet<ChunkPos>()
        var wreckedAt: Long? = null
        var slowTicks: Int = 0
    }
}
