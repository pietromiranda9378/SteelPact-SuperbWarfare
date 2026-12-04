package com.atsuishio.superbwarfare.api.weapon

import com.atsuishio.superbwarfare.network.message.receive.FlightRoundStateMessage
import java.util.UUID

class FlightRoundReplayInbox @JvmOverloads constructor(private val capacity: Int = 4096) {
    private val active = LinkedHashMap<UUID, Entry>()
    private val pending = LinkedHashMap<UUID, MutableList<FlightRoundStateMessage>>()

    init {
        require(capacity in 1..4096)
    }

    fun launch(launch: FlightRoundLaunch): FlightRoundReplay {
        val existing = active[launch.projectileId]
        if (existing != null) {
            return existing.replay
        }

        val replay = FlightRoundReplay(
            launch.launchServerTick,
            launch.position,
            launch.velocity,
            launch.gravity,
            launch.lifetime,
            launch.fastThrowable
        )
        replay.setClipSource(launch.sourceId)
        val entry = Entry(launch.sourceId, replay)
        active[launch.projectileId] = entry
        pending.remove(launch.projectileId)?.forEach { apply(entry, it) }
        trim(active)
        return replay
    }

    fun accept(state: FlightRoundStateMessage) {
        val existing = active[state.projectileId]
        if (existing != null) {
            apply(existing, state)
            return
        }

        val list = pending.getOrPut(state.projectileId) { ArrayList() }
        if (list.size < 64) {
            list.add(state)
        } else if (state.terminal) {
            list.clear()
            list.add(state)
        }
        trim(pending)
    }

    fun remove(id: UUID) {
        active.remove(id)
        pending.remove(id)
    }

    fun clear() {
        active.clear()
        pending.clear()
    }

    fun activeCount(): Int = active.size

    fun pendingCount(): Int = pending.size

    private fun apply(entry: Entry, state: FlightRoundStateMessage) {
        if (entry.source == state.sourceId) {
            entry.replay.accept(
                state.serverTime,
                state.position,
                state.velocity,
                state.terminal,
                state.held,
                state.simulationAge,
                state.impact
            )
        }
    }

    private fun trim(map: MutableMap<*, *>) {
        while (map.size > capacity) {
            val iterator = map.keys.iterator()
            iterator.next()
            iterator.remove()
        }
    }

    private data class Entry(val source: UUID, val replay: FlightRoundReplay)
}
