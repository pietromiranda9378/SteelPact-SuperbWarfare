package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.saveddata.SavedData
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Vector3d
import java.util.UUID
import kotlin.math.max

class AircraftDesignationData : SavedData() {
    private val points: MutableMap<UUID, Point> = LinkedHashMap()

    fun get(aircraft: UUID): Point? = points[aircraft]

    fun put(aircraft: UUID, position: Vec3?, target: VehicleEntity? = null): Boolean {
        if (!points.containsKey(aircraft) && points.size >= MAX_POINTS) return false
        val offset = if (target != null && position != null) localPoint(target, position) else null
        val old = points[aircraft]
        val next = if (position == null) {
            Point(
                revision = (old?.revision ?: 0L) + 1L,
                position = null,
                nextId = old?.nextId ?: 1L,
            )
        } else {
            Point(
                revision = (old?.revision ?: 0L) + 1L,
                position = position,
                target = if (offset != null) target?.uuid else null,
                offset = offset,
                extras = old?.extras ?: emptyList(),
                nextId = old?.nextId ?: 1L,
                fired = old?.fired ?: 0,
            )
        }
        points[aircraft] = next
        setDirty()
        return true
    }

    fun add(aircraft: UUID, position: Vec3, target: VehicleEntity? = null): Int? {
        val old = points[aircraft]
        if (old?.position == null) {
            return if (put(aircraft, position, target)) 1 else null
        }
        if (old.extras.size + 1 >= MAX_MARKS) return null
        val offset = target?.let { localPoint(it, position) }
        val mark = Mark(
            id = old.nextId,
            position = position,
            target = if (offset != null) target?.uuid else null,
            offset = offset,
        )
        points[aircraft] = old.copy(
            revision = old.revision + 1L,
            extras = old.extras + mark,
            nextId = old.nextId + 1L,
        )
        setDirty()
        return old.extras.size + 2
    }

    fun clearExtras(aircraft: UUID): Boolean {
        val old = points[aircraft] ?: return false
        if (old.extras.isEmpty()) return false
        points[aircraft] = old.copy(revision = old.revision + 1L, extras = emptyList())
        setDirty()
        return true
    }

    fun assign(aircraft: UUID): Long {
        val old = points[aircraft] ?: return PRIMARY
        val marks = old.marks
        if (marks.size < 2) return PRIMARY
        points[aircraft] = old.copy(fired = old.fired + 1)
        setDirty()
        return marks[Math.floorMod(old.fired, marks.size)].id
    }

    fun follow(aircraft: UUID, position: Vec3): Point? = follow(aircraft, PRIMARY, position)

    fun follow(aircraft: UUID, id: Long, position: Vec3): Point? {
        val old = points[aircraft] ?: return null
        val updated = if (id == PRIMARY) {
            if (old.target == null || old.position == null) return null
            old.copy(revision = old.revision + 1L, position = position)
        } else {
            val index = old.extras.indexOfFirst { it.id == id }
            if (index < 0 || old.extras[index].target == null) return null
            val extras = old.extras.toMutableList()
            extras[index] = extras[index].copy(position = position)
            old.copy(revision = old.revision + 1L, extras = extras)
        }
        points[aircraft] = updated
        setDirty()
        return updated
    }

    override fun save(tag: CompoundTag): CompoundTag {
        val list = ListTag()
        for ((id, point) in points) {
            val entry = CompoundTag()
            entry.putUUID("Aircraft", id)
            entry.putLong("Revision", point.revision)
            point.position?.let {
                entry.putDouble("X", it.x)
                entry.putDouble("Y", it.y)
                entry.putDouble("Z", it.z)
            }
            if (point.target != null && point.offset != null) {
                entry.putUUID("Target", point.target)
                entry.putDouble("OX", point.offset.x)
                entry.putDouble("OY", point.offset.y)
                entry.putDouble("OZ", point.offset.z)
            }
            if (point.extras.isNotEmpty()) {
                val extras = ListTag()
                for (mark in point.extras) {
                    val m = CompoundTag()
                    m.putLong("Id", mark.id)
                    m.putDouble("X", mark.position.x)
                    m.putDouble("Y", mark.position.y)
                    m.putDouble("Z", mark.position.z)
                    if (mark.target != null && mark.offset != null) {
                        m.putUUID("Target", mark.target)
                        m.putDouble("OX", mark.offset.x)
                        m.putDouble("OY", mark.offset.y)
                        m.putDouble("OZ", mark.offset.z)
                    }
                    extras.add(m)
                }
                entry.put("Extras", extras)
            }
            if (point.nextId != 1L) entry.putLong("NextId", point.nextId)
            if (point.fired != 0) entry.putInt("Fired", point.fired)
            list.add(entry)
        }
        tag.put("Points", list)
        return tag
    }

    companion object {
        const val PRIMARY: Long = 0L
        const val MAX_POINTS: Int = 4096
        private const val MAX_MARKS: Int = 8

        fun get(level: ServerLevel): AircraftDesignationData {
            return level.dataStorage.computeIfAbsent(::load, ::AircraftDesignationData, "bvp_aircraft_designations")
        }

        internal fun load(tag: CompoundTag): AircraftDesignationData {
            val data = AircraftDesignationData()
            val list = tag.getList("Points", 10)
            for (entry in list.take(MAX_POINTS)) {
                val n = entry as CompoundTag
                if (!n.hasUUID("Aircraft")) continue
                val p = position(n)
                if (n.contains("X") && p == null) continue
                val offset = offset(n)
                val extras = if (p == null) {
                    emptyList()
                } else {
                    n.getList("Extras", 10).mapNotNull { raw ->
                        val e = raw as CompoundTag
                        val ep = position(e) ?: return@mapNotNull null
                        val id = e.getLong("Id").takeIf { it > 0L } ?: return@mapNotNull null
                        val eo = offset(e)
                        Mark(id, ep, if (eo != null) e.getUUID("Target") else null, eo)
                    }.distinctBy { it.id }.take(MAX_MARKS - 1)
                }
                val maxMarkId = extras.maxOfOrNull { it.id } ?: 0L
                data.points[n.getUUID("Aircraft")] = Point(
                    revision = n.getLong("Revision"),
                    position = p,
                    target = if (offset != null) n.getUUID("Target") else null,
                    offset = offset,
                    extras = extras,
                    nextId = max(n.getLong("NextId"), max(maxMarkId + 1L, 1L)),
                    fired = n.getInt("Fired").coerceAtLeast(0),
                )
            }
            return data
        }

        private fun position(n: CompoundTag): Vec3? {
            if (!n.contains("X")) return null
            val v = Vec3(n.getDouble("X"), n.getDouble("Y"), n.getDouble("Z"))
            return v.takeIf { it.x.isFinite() && it.y.isFinite() && it.z.isFinite() }
        }

        private fun offset(n: CompoundTag): Vec3? {
            if (!n.hasUUID("Target")) return null
            val v = Vec3(n.getDouble("OX"), n.getDouble("OY"), n.getDouble("OZ"))
            return v.takeIf { it.x.isFinite() && it.y.isFinite() && it.z.isFinite() }
        }

        private fun liveSpot(level: ServerLevel, position: Vec3?, target: UUID?, offset: Vec3?): Vec3? {
            val vehicle = target?.let { level.getEntity(it) } as? VehicleEntity
            return if (vehicle != null && offset != null && !vehicle.isRemoved && vehicle.isAlive) {
                worldPoint(vehicle, offset) ?: position
            } else {
                position
            }
        }

        internal fun localPoint(vehicle: VehicleEntity, world: Vec3): Vec3? {
            val local = Matrix4d(vehicle.getVehicleTransform(1.0f)).invert()
                .transformPosition(Vector3d(world.x, world.y, world.z))
            return Vec3(local.x, local.y, local.z).takeIf {
                it.x.isFinite() && it.y.isFinite() && it.z.isFinite()
            }
        }

        internal fun worldPoint(vehicle: VehicleEntity, local: Vec3): Vec3? {
            val w = vehicle.getVehicleTransform(1.0f).transformPosition(Vector3d(local.x, local.y, local.z))
            return Vec3(w.x, w.y, w.z).takeIf {
                it.x.isFinite() && it.y.isFinite() && it.z.isFinite()
            }
        }
    }

    data class Mark(
        val id: Long,
        val position: Vec3,
        val target: UUID? = null,
        val offset: Vec3? = null,
    ) {
        fun live(level: ServerLevel): Vec3 {
            return liveSpot(level, position, target, offset) ?: position
        }
    }

    data class Point(
        val revision: Long,
        val position: Vec3?,
        val target: UUID? = null,
        val offset: Vec3? = null,
        val extras: List<Mark> = emptyList(),
        val nextId: Long = 1L,
        val fired: Int = 0,
    ) {
        val marks: List<Mark>
            get() = if (position == null) emptyList() else listOf(Mark(PRIMARY, position, target, offset)) + extras

        fun live(level: ServerLevel): Vec3? {
            return liveSpot(level, position, target, offset) ?: position
        }

        fun live(level: ServerLevel, id: Long): Vec3? {
            return extras.firstOrNull { it.id == id && id != PRIMARY }?.live(level) ?: live(level)
        }
    }
}
