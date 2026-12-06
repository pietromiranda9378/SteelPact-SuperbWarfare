package com.atsuishio.superbwarfare.api.vehicle.render

import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.TicketType
import net.minecraft.world.level.ChunkPos
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.ServerTickEvent
import net.minecraftforge.event.server.ServerStoppingEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.util.UUID
import kotlin.math.min
import kotlin.math.sqrt

@EventBusSubscriber(modid = "superbwarfare")
object FastFlightChunks {
    const val ENTER_SPEED = 2.0
    const val EXIT_SPEED = 1.2
    const val MIN_RADIUS = 3
    const val LEAD_TICKS = 10.0
    private const val TICKET_TICKS = 100
    private const val REFRESH_TICKS = 20L

    private val ticket: TicketType<UUID> = TicketType.create("sbw_fast_flight", UUID::compareTo, TICKET_TICKS)
    val AHEAD_TICKS: Int = Integer.getInteger("sbw.fastFlightAheadTicks", 40)
    private val AHEAD_LIFETIME: Int
        get() = AHEAD_TICKS + 40
    private val ahead: TicketType<UUID> by lazy {
        TicketType.create("sbw_fast_flight_ahead", UUID::compareTo, AHEAD_LIFETIME)
    }
    private val holds = HashMap<UUID, Hold>()

    @JvmStatic
    fun limited(player: ServerPlayer): Boolean = holds.containsKey(player.uuid)

    fun radius(player: ServerPlayer): Int? = holds[player.uuid]?.radius

    fun centre(player: ServerPlayer): ChunkPos? = holds[player.uuid]?.chunk

    internal fun effectiveRadius(configured: Int): Int {
        return if (configured <= 0) 0 else configured.coerceAtLeast(MIN_RADIUS)
    }

    internal fun nextLimited(
        wasLimited: Boolean,
        radius: Int,
        aircraft: Boolean,
        airborne: Boolean,
        speed: Double,
    ): Boolean {
        return radius > 0 &&
            aircraft &&
            airborne &&
            speed.isFinite() &&
            speed >= (if (wasLimited) EXIT_SPEED else ENTER_SPEED)
    }

    internal fun leadBlocks(vx: Double, vz: Double, radius: Int): Pair<Double, Double> {
        val speed = sqrt(vx * vx + vz * vz)
        if (!speed.isFinite() || speed < 1.0E-6) {
            return 0.0 to 0.0
        }
        val lead = min(speed * LEAD_TICKS, 16.0 * (radius - MIN_RADIUS).coerceAtLeast(0).toDouble())
        return (vx / speed * lead) to (vz / speed * lead)
    }

    @SubscribeEvent
    fun tick(event: ServerTickEvent) {
        if (event.phase !== Phase.END) return
        val radius = effectiveRadius(VehicleConfig.FAST_FLIGHT_CHUNK_RADIUS.get())
        val online = HashSet<UUID>()

        for (player in event.server.playerList.players) {
            online.add(player.uuid)
            val hold = holds[player.uuid]
            val vehicle = player.rootVehicle as? VehicleEntity
            val aircraft = vehicle != null &&
                (vehicle.isFixedWingFlightVehicle() || vehicle.vehicleType === VehicleType.HELICOPTER)
            val motion = vehicle?.deltaMovement
            val speed = motion?.length() ?: 0.0
            val level = player.serverLevel()

            if (!nextLimited(hold != null, radius, aircraft, vehicle != null && !vehicle.onGround(), speed)) {
                if (hold != null) {
                    holds.remove(player.uuid)
                    level.chunkSource.move(player)
                }
            } else {
                val (dx, dz) = leadBlocks(motion!!.x, motion.z, radius)
                val centre = ChunkPos(BlockPos.containing(player.x + dx, player.y, player.z + dz))
                val now = level.gameTime
                if (hold == null) {
                    level.chunkSource.addRegionTicket(ticket, centre, radius, player.uuid)
                    holds[player.uuid] = Hold(level, centre, radius, now)
                    level.chunkSource.move(player)
                } else if (hold.level != level || hold.chunk != centre) {
                    level.chunkSource.addRegionTicket(ticket, centre, hold.radius, player.uuid)
                    hold.level.chunkSource.removeRegionTicket(ticket, hold.chunk, hold.radius, player.uuid)
                    hold.level = level
                    hold.chunk = centre
                    hold.refreshedAt = now
                } else if (now - hold.refreshedAt >= REFRESH_TICKS) {
                    level.chunkSource.addRegionTicket(ticket, centre, hold.radius, player.uuid)
                    hold.refreshedAt = now
                }

                if (AHEAD_TICKS > 0) {
                    val held = holds.getValue(player.uuid)
                    val target = ChunkPos(
                        BlockPos.containing(
                            player.x + motion.x * AHEAD_TICKS.toDouble(),
                            player.y,
                            player.z + motion.z * AHEAD_TICKS.toDouble()
                        )
                    )
                    if (target != held.ahead) {
                        level.chunkSource.addRegionTicket(ahead, target, 1, player.uuid)
                        held.ahead = target
                    }
                }
            }
        }

        holds.keys.retainAll(online)
    }

    @SubscribeEvent
    fun stopping(event: ServerStoppingEvent) {
        holds.clear()
    }

    private class Hold(
        var level: ServerLevel,
        var chunk: ChunkPos,
        val radius: Int,
        var refreshedAt: Long,
    ) {
        var ahead: ChunkPos? = null
    }
}
