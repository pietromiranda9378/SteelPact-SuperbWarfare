package com.atsuishio.superbwarfare.api.vehicle.render

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.GameRules
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object VehicleChunkTicketPolicy {
    const val TICKING_MARGIN = 2
    const val LOADED_MARGIN = 2

    fun coverage(level: ServerLevel, chunk: ChunkPos): Coverage {
        val server = level.server
        val spectatorsLoad = level.gameRules.getBoolean(GameRules.RULE_SPECTATORSGENERATECHUNKS)
        var nearest = Int.MAX_VALUE
        var best = Coverage.UNCOVERED

        for (player in level.players()) {
            if (!player.isSpectator || spectatorsLoad) {
                val fast = FastFlightChunks.radius(player)
                val centre = FastFlightChunks.centre(player)
                if (fast != null && centre != null) {
                    best = better(best, coverage(chebyshev(chunk.x, chunk.z, centre.x, centre.z), fast - TICKING_MARGIN, fast))
                } else {
                    val at = player.chunkPosition()
                    nearest = min(nearest, chebyshev(chunk.x, chunk.z, at.x, at.z))
                }
            }
        }

        return better(best, coverage(nearest, server.playerList.simulationDistance, server.playerList.viewDistance))
    }

    internal fun better(a: Coverage, b: Coverage): Coverage {
        return if (a.ordinal <= b.ordinal) a else b
    }

    internal fun coverage(nearest: Int, simulationDistance: Int, viewDistance: Int): Coverage {
        return when {
            nearest <= min(simulationDistance, viewDistance) - TICKING_MARGIN -> Coverage.PLAYER_TICKING
            nearest <= viewDistance - LOADED_MARGIN -> Coverage.PLAYER_LOADED
            else -> Coverage.UNCOVERED
        }
    }

    internal fun chebyshev(x: Int, z: Int, otherX: Int, otherZ: Int): Int {
        return max(abs(x.toLong() - otherX.toLong()), abs(z.toLong() - otherZ.toLong()))
            .coerceAtMost(Int.MAX_VALUE.toLong())
            .toInt()
    }

    enum class Coverage {
        PLAYER_TICKING,
        PLAYER_LOADED,
        UNCOVERED,
    }
}
