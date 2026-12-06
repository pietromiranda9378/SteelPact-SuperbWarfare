package com.atsuishio.superbwarfare.api.effect

import com.atsuishio.superbwarfare.network.message.receive.FireballMessage

fun interface FireballEmitter {
    fun emit(message: FireballMessage)
}

object FireballPresentations {
    private var emitter: FireballEmitter = FireballEmitter { }

    @JvmStatic
    fun registerClientEmitter(emitter: FireballEmitter) {
        this.emitter = emitter
    }

    @JvmStatic
    fun emit(message: FireballMessage) {
        emitter.emit(message)
    }
}
