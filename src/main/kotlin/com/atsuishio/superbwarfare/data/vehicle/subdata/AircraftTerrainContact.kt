package com.atsuishio.superbwarfare.data.vehicle.subdata

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelContactGroup
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
class AircraftTerrainContact {
    @SerialName("Fuselage")
    var fuselage: AircraftTerrainBox = AircraftTerrainBox()

    @SerialName("LandingGear")
    var landingGear: AircraftTerrainBox = AircraftTerrainBox()

    @SerialName("RetractableGear")
    var retractableGear: Boolean = false

    @SerialName("WheelContacts")
    var wheelContacts: List<AircraftWheelContact> = emptyList()

    @SerialName("BodyParts")
    var bodyParts: List<AircraftTerrainBox> = emptyList()

    @SerialName("WreckSections")
    var wreckSections: List<AircraftTerrainBox> = emptyList()

    fun valid(): Boolean {
        if (!fuselage.valid() || !landingGear.valid() || bodyParts.size > 24) return false
        if (!bodyParts.all { it.valid() }) return false
        if (wreckSections.isNotEmpty()) {
            if (wreckSections.size != 4 || !wreckSections.all { it.valid() }) return false
        }
        return wheelContacts.isEmpty() || validWheelContacts()
    }

    fun bodyVolumes(): List<AircraftTerrainBox> = bodyParts.ifEmpty { listOf(fuselage) }

    fun collisionObbs(): MutableList<OBBInfo> {
        fun info(box: AircraftTerrainBox, isGear: Boolean) = OBBInfo().apply {
            position = box.minimum.add(box.maximum).scale(0.5)
            size = box.maximum.subtract(box.minimum).scale(0.5)
            landingGear = isGear
        }

        val gearVolumes = if (hasWheelVolumes()) {
            wheelContacts.map { it.bounds!! }
        } else {
            listOf(landingGear)
        }
        return (bodyVolumes().map { info(it, false) } + gearVolumes.map { info(it, true) }).toMutableList()
    }

    fun hasWheelVolumes(): Boolean = validWheelContacts() && wheelContacts.all { it.bounds != null }

    fun gearDeployed(fraction: Float): Boolean =
        !retractableGear || (fraction.isFinite() && fraction in 0.0f..0.25f)

    fun tailClearanceDegrees(): Double? {
        val mains = wheelContacts.filter { it.group === AircraftWheelContactGroup.MAIN }
        if (mains.isEmpty()) return null
        val pivotY = mains.minOf { it.bounds?.minimum?.y ?: it.position.y }
        val pivotZ = mains.minOf { it.bounds?.minimum?.z ?: it.position.z }
        return bodyVolumes()
            .filter { it.minimum.z < pivotZ - 1.0e-6 }
            .minOfOrNull { Math.toDegrees(Math.atan2(it.minimum.y - pivotY, pivotZ - it.minimum.z)) }
    }

    fun groundPitchLimitDegrees(): Double =
        tailClearanceDegrees()?.let { (it - 1.5).coerceIn(4.0, 18.0) } ?: 18.0

    fun validWheelContacts(): Boolean {
        if (wheelContacts.isEmpty() || wheelContacts.size > 32) return false
        if (!wheelContacts.all { it.valid() }) return false
        if (wheelContacts.map { it.id }.distinct().size != wheelContacts.size) return false
        if (!wheelContacts.all { it.bounds == null } && !wheelContacts.all { it.bounds != null }) return false
        return wheelContacts.any { it.group === AircraftWheelContactGroup.MAIN }
    }
}
