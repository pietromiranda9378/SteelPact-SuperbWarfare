package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageSurface
import net.minecraft.resources.ResourceLocation

object AircraftTailMount {
    const val FUSELAGE: String = "FUSELAGE"
    const val FIN: String = "FIN"
    private const val ELEVATOR: String = "ELEVATOR"

    @JvmStatic
    fun finMounted(surface: AircraftDamageSurface): Boolean {
        return surface.kind == ELEVATOR && surface.mount == FIN
    }

    @JvmStatic
    fun carriers(surface: AircraftDamageSurface): List<ResourceLocation> {
        if (!finMounted(surface)) return emptyList()
        return (surface.carriers ?: emptyList()).map { ResourceLocation("superbwarfare", "sec_$it") }
    }

    private fun sections(surface: AircraftDamageSurface): List<ResourceLocation> {
        return surface.sections.indices.map { AircraftDamageSections.moduleId(surface.id, it) }
    }

    @JvmStatic
    fun brokenCarrier(surface: AircraftDamageSurface, gone: (ResourceLocation) -> Boolean): ResourceLocation? {
        return carriers(surface).firstOrNull(gone)
    }

    @JvmStatic
    fun isCarrier(layout: AircraftDamageLayout, id: ResourceLocation): Boolean {
        return layout.surfaces.any { surface -> carriers(surface).any { it == id } }
    }

    @JvmStatic
    fun heldBy(
        layout: AircraftDamageLayout,
        id: ResourceLocation,
        gone: (ResourceLocation) -> Boolean
    ): ResourceLocation? {
        for (surface in layout.surfaces) {
            if (finMounted(surface) && sections(surface).any { it == id }) {
                return brokenCarrier(surface, gone)
            }
        }
        return null
    }

    @JvmStatic
    fun owed(layout: AircraftDamageLayout, gone: (ResourceLocation) -> Boolean): List<ResourceLocation> {
        return layout.surfaces
            .filter { brokenCarrier(it, gone) != null }
            .flatMap { sections(it).filterNot(gone) }
    }

    @JvmStatic
    fun repairOrder(layout: AircraftDamageLayout?, ids: List<ResourceLocation>): List<ResourceLocation> {
        if (layout == null) return ids
        val carried = layout.surfaces
            .filter(::finMounted)
            .flatMap { sections(it) }
            .toSet()
        if (carried.isEmpty()) return ids
        return ids.filterNot { it in carried } + ids.filter { it in carried }
    }

    fun write(
        layout: AircraftDamageLayout?,
        id: ResourceLocation,
        health: Double,
        destroyed: Boolean,
        gone: (ResourceLocation) -> Boolean,
        write: (Double, Boolean) -> VehicleModuleState?,
        destroy: (ResourceLocation) -> Unit,
        report: (Event) -> Unit
    ): VehicleModuleState? {
        if (layout != null && layout.surfaces.any(::finMounted)) {
            val holder = heldBy(layout, id, gone)
            if (holder != null && (health > 0.0 || !destroyed)) {
                report(Event.Refused(id, holder, health, destroyed))
                return write(0.0, true)
            }
            val result = write(health, destroyed)
            if (result?.destroyed == true && isCarrier(layout, id)) {
                val elevators = owed(layout, gone)
                if (elevators.isNotEmpty()) {
                    elevators.forEach(destroy)
                    report(Event.Carried(id, elevators))
                }
            }
            return result
        }
        return write(health, destroyed)
    }

    sealed interface Event {
        data class Carried(val carrier: ResourceLocation, val elevators: List<ResourceLocation>) : Event
        data class Refused(
            val module: ResourceLocation,
            val carrier: ResourceLocation,
            val health: Double,
            val destroyed: Boolean
        ) : Event
    }
}
