package com.atsuishio.superbwarfare.api.vehicle.action

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation

class VehicleActionTransactionJournal {
    private var hullGain: Float = 0.0f
    private val moduleGains = LinkedHashMap<ResourceLocation, ModuleGain>()

    fun recordHullGain(gain: Float) {
        if (!gain.isInfinite() && !gain.isNaN() && gain > 0.0f) {
            hullGain += gain
        }
    }

    fun recordModuleGain(id: ResourceLocation, gain: Float, destroyedBefore: Boolean) {
        val boundedGain = gain.takeIf { !it.isInfinite() && !it.isNaN() && it > 0.0f } ?: 0.0f
        val existing = moduleGains[id]
        if (existing == null) {
            moduleGains[id] = ModuleGain(boundedGain, destroyedBefore)
        } else {
            existing.gain += boundedGain
            existing.destroyedBefore = existing.destroyedBefore || destroyedBefore
        }
    }

    fun isEmpty(): Boolean = hullGain <= 0.0f && moduleGains.isEmpty()

    fun commit() {
        hullGain = 0.0f
        moduleGains.clear()
    }

    fun rollback(vehicle: VehicleEntity) {
        if (!vehicle.level().isClientSide) {
            if (hullGain > 0.0f) {
                vehicle.health = (vehicle.health - hullGain).coerceAtLeast(0.0f)
            }
            for ((id, repair) in moduleGains) {
                val state = vehicle.getVehicleModuleState(id) ?: continue
                vehicle.setVehicleModuleState(
                    id,
                    (state.health - repair.gain).coerceAtLeast(0.0f).toDouble(),
                    state.destroyed || repair.destroyedBefore
                )
            }
        }
        commit()
    }

    fun save(): CompoundTag {
        val tag = CompoundTag()
        tag.putFloat(HULL_GAIN_TAG, hullGain.coerceAtLeast(0.0f))
        if (moduleGains.isNotEmpty()) {
            val modules = CompoundTag()
            for ((id, repair) in moduleGains) {
                val entry = CompoundTag()
                entry.putFloat(GAIN_TAG, repair.gain.coerceAtLeast(0.0f))
                entry.putBoolean(DESTROYED_BEFORE_TAG, repair.destroyedBefore)
                modules.put(id.toString(), entry)
            }
            tag.put(MODULE_GAINS_TAG, modules)
        }
        return tag
    }

    companion object {
        private const val HULL_GAIN_TAG = "HullGain"
        private const val MODULE_GAINS_TAG = "ModuleGains"
        private const val GAIN_TAG = "Gain"
        private const val DESTROYED_BEFORE_TAG = "DestroyedBefore"

        @JvmStatic
        fun load(tag: CompoundTag): VehicleActionTransactionJournal {
            val journal = VehicleActionTransactionJournal()
            journal.hullGain = tag.getFloat(HULL_GAIN_TAG).takeIf { !it.isInfinite() && !it.isNaN() && it > 0.0f } ?: 0.0f
            if (!tag.contains(MODULE_GAINS_TAG)) {
                return journal
            }
            val modules = tag.getCompound(MODULE_GAINS_TAG)
            for (rawId in modules.allKeys) {
                val id = ResourceLocation.tryParse(rawId) ?: continue
                val entry = modules.getCompound(rawId)
                journal.recordModuleGain(id, entry.getFloat(GAIN_TAG), entry.getBoolean(DESTROYED_BEFORE_TAG))
            }
            return journal
        }
    }

    private data class ModuleGain(
        var gain: Float,
        var destroyedBefore: Boolean
    )
}
