package com.atsuishio.superbwarfare.api.effect

import com.atsuishio.superbwarfare.network.message.receive.ShockwaveMessage

fun interface ShockwaveEmitter {
    fun emit(message: ShockwaveMessage)
}

object ShockwavePresentations {
    private var emitter: ShockwaveEmitter = ShockwaveEmitter { }

    @JvmStatic
    fun registerClientEmitter(emitter: ShockwaveEmitter) {
        this.emitter = emitter
    }

    @JvmStatic
    fun emit(message: ShockwaveMessage) {
        emitter.emit(message)
    }
}
