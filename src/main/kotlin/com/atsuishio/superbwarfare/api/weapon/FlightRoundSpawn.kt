package com.atsuishio.superbwarfare.api.weapon

import com.atsuishio.superbwarfare.network.message.receive.FlightRoundStateMessage
import kotlinx.serialization.Serializable

@Serializable
data class FlightRoundSpawn(
    val sourceEntityId: Int,
    val frame: FiredVisualFrameReference,
    val launch: FlightRoundLaunch,
    val states: List<FlightRoundStateMessage> = emptyList()
) {
    init {
        require(sourceEntityId >= 0 && states.size <= 64)
        require(states.all { it.projectileId == launch.projectileId && it.sourceId == launch.sourceId })
    }
}
