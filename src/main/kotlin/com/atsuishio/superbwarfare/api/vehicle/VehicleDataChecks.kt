package com.atsuishio.superbwarfare.api.vehicle

import java.util.concurrent.CopyOnWriteArrayList
import java.util.function.Consumer

object VehicleDataChecks {
    private val checks = CopyOnWriteArrayList<Consumer<Map<String, Any>>>()

    @JvmStatic
    fun register(check: Consumer<Map<String, Any>>) {
        checks.add(check)
    }

    @JvmStatic
    fun run(loaded: Map<String, Any>) {
        for (check in checks) {
            check.accept(loaded)
        }
    }
}
