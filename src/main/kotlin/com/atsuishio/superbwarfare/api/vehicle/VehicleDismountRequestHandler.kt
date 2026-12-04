package com.atsuishio.superbwarfare.api.vehicle

import net.minecraft.server.level.ServerPlayer

fun interface VehicleDismountRequestHandler {
    fun handlePlayerDismountRequest(player: ServerPlayer): Boolean
}
