package com.atsuishio.superbwarfare.api.effect

import com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage

fun interface ExplosionBurstEmitter {
    fun emit(message: ExplosionBurstMessage)
}

object ExplosionBurstPresentations {
    private var emitter: ExplosionBurstEmitter = ExplosionBurstEmitter { }

    @JvmStatic
    fun registerClientEmitter(emitter: ExplosionBurstEmitter) {
        this.emitter = emitter
    }

    @JvmStatic
    fun emit(message: ExplosionBurstMessage) {
        emitter.emit(message)
    }
}
