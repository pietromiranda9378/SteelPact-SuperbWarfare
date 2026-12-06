package com.atsuishio.superbwarfare.api.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.internal.OrderedProviderRegistry
import net.minecraft.resources.ResourceLocation
import java.util.UUID

fun interface FiredVisualProvider {
    fun handle(record: FiredVisualRecord): Boolean
}

object FiredVisualProviders {
    private const val MAX_DELIVERED_RECORDS: Int = 4096
    private val providers = OrderedProviderRegistry<ResourceLocation, FiredVisualProvider>()
    private val deliveredRecords = LinkedHashSet<RecordAddress>()

    @JvmStatic
    fun register(id: ResourceLocation, provider: FiredVisualProvider) {
        providers.register(id, provider)
    }

    @JvmStatic
    fun unregister(id: ResourceLocation): Boolean = providers.unregister(id)

    @JvmStatic
    fun dispatch(record: FiredVisualRecord): Boolean {
        synchronized(deliveredRecords) {
            if (!deliveredRecords.add(RecordAddress(record.serverSessionId, record.sequence))) {
                return true
            }
            while (deliveredRecords.size > MAX_DELIVERED_RECORDS) {
                val iterator = deliveredRecords.iterator()
                iterator.next()
                iterator.remove()
            }
        }

        for ((id, provider) in providers.snapshot()) {
            try {
                if (provider.handle(record)) {
                    return true
                }
            } catch (e: RuntimeException) {
                Mod.LOGGER.warn(
                    "Fired visual provider {} failed for sequence {}",
                    id,
                    record.sequence,
                    e
                )
            }
        }
        return false
    }

    private data class RecordAddress(val serverSessionId: UUID, val sequence: Long)
}
