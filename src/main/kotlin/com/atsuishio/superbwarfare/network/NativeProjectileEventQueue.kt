package com.atsuishio.superbwarfare.network

import com.atsuishio.superbwarfare.network.message.receive.NativeProjectileEventBatchMessage
import java.util.function.Consumer

class NativeProjectileEventQueue(
    private val send: Consumer<ClientPacketPayload>,
) {
    private var records: ArrayList<ClientPacketPayload>? = null

    @Volatile
    private var active = false

    @Synchronized
    fun append(record: ClientPacketPayload) {
        val pending = records ?: ArrayList<ClientPacketPayload>(8).also { records = it }
        pending.add(record)
        active = true
        if (pending.size == 64) {
            drain()
        }
    }

    fun beforeSend() {
        if (!active) return
        synchronized(this) {
            drain()
        }
    }

    private fun drain() {
        val pending = records ?: return
        records = null
        try {
            send.accept(if (pending.size == 1) pending[0] else NativeProjectileEventBatchMessage(pending))
        } finally {
            active = records != null
        }
    }
}
