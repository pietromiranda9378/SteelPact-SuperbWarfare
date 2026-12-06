package com.atsuishio.superbwarfare.api.effect

import com.atsuishio.superbwarfare.network.message.receive.RicochetTracerMessage

fun interface RicochetTracerEmitter {
    fun emit(message: RicochetTracerMessage)
}

object RicochetTracerPresentations {
    private var emitter: RicochetTracerEmitter = RicochetTracerEmitter { }

    @JvmStatic
    fun registerClientEmitter(emitter: RicochetTracerEmitter) {
        this.emitter = emitter
    }

    @JvmStatic
    fun emit(message: RicochetTracerMessage) {
        emitter.emit(message)
    }
}
