package com.atsuishio.superbwarfare.network

import kotlinx.serialization.Serializable

@Serializable
enum class VehicleGeometricZeroWireStatus {
    MANUAL,
    INACTIVE,
    UNSUPPORTED,
    NO_BLOCK_HIT,
    NO_SOLUTION,
    SOLUTION,
}
