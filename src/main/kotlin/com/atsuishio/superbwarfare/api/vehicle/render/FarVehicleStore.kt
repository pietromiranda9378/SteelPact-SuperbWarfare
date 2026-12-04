package com.atsuishio.superbwarfare.api.vehicle.render

import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseSnapshot
import net.minecraft.util.Mth
import java.util.UUID
import kotlin.math.max
import kotlin.math.min

class FarVehicleStore {
    private val entries = LinkedHashMap<Int, Entry>()
    private var pending: Pending? = null
    private var session: String? = null
    private var sequence = -1L

    var rangeBlocks = 2048
        private set

    var revision = 0L
        private set

    fun values(): Collection<Entry> = entries.values

    operator fun contains(id: Int): Boolean = entries.containsKey(id)

    operator fun get(id: Int): Entry? = entries[id]

    fun clear() {
        entries.clear()
        revision++
        pending = null
        session = null
        sequence = -1L
    }

    fun expire(now: Long) {
        val currentPending = pending
        if (currentPending != null && now - currentPending.startedTick > EXPIRY_TICKS) {
            pending = null
        }
    }

    fun accept(
        sessionId: String,
        frame: Long,
        serverTick: Long,
        interval: Int,
        range: Int,
        index: Int,
        count: Int,
        snapshots: List<FarVehicleSnapshot>,
        now: Long,
    ): Boolean {
        if (sessionId.length != 36 ||
            frame < 0L ||
            serverTick < 0L ||
            interval !in 2..20 ||
            range !in 64..8192 ||
            count !in 1..MAX_PARTS ||
            index !in 0 until count ||
            snapshots.size > PER_PACKET
        ) {
            return false
        }
        if (snapshots.any { !it.valid() }) return false
        val parsedSession = runCatching { UUID.fromString(sessionId).toString() }.getOrNull()
        if (parsedSession != sessionId) return false
        if (snapshots.map { it.id }.toSet().size != snapshots.size) return false
        if (snapshots.map { it.uuid }.toSet().size != snapshots.size) return false
        if (session != null && session != sessionId) return false
        if (frame <= sequence) return false

        session = sessionId
        val oldPending = pending
        if (oldPending != null && frame < oldPending.sequence) return false

        val currentPending = if (oldPending != null && oldPending.sequence == frame) {
            oldPending
        } else {
            Pending(frame, count, now, serverTick, interval, range).also { pending = it }
        }

        if (currentPending.partCount != count ||
            currentPending.serverTick != serverTick ||
            currentPending.interval != interval ||
            currentPending.range != range
        ) {
            return false
        }
        if (currentPending.parts.containsKey(index)) return false

        currentPending.parts[index] = snapshots.map {
            it.copy(
                flaps = it.flaps.toList(),
                selectedWeapons = it.selectedWeapons.toList(),
                visualData = it.visualData.toMap()
            )
        }
        if (currentPending.parts.size != count) return false

        val complete = (0 until count).flatMap { currentPending.parts.getValue(it) }
        if (complete.size > MAX_VEHICLES ||
            complete.map { it.id }.toSet().size != complete.size ||
            complete.map { it.uuid }.toSet().size != complete.size
        ) {
            pending = null
            return false
        }

        val next = LinkedHashMap<Int, Entry>()
        for (snapshot in complete) {
            val old = entries[snapshot.id]
            val discontinuity = old == null ||
                !old.current.sameIdentity(snapshot) ||
                snapshot.distanceSquared(old.current.x, old.current.y, old.current.z) > 4096.0 ||
                old.interval != interval ||
                serverTick <= old.sourceTick ||
                serverTick - old.sourceTick > EXPIRY_TICKS ||
                now - old.receivedTick > EXPIRY_TICKS
            val previous = if (discontinuity) snapshot else old!!.current
            val delay = BUFFER_INTERVALS.toDouble() * interval
            val depleted = !discontinuity && old!!.endTick < now
            val observedOffset = now.toDouble() - serverTick
            val offset = if (!discontinuity && !depleted) {
                min(old!!.clockOffset, observedOffset)
            } else {
                observedOffset
            }
            val start = if (discontinuity) {
                now + delay
            } else {
                max(old!!.endTick, now.toDouble())
            }
            val span = if (discontinuity) 0.0 else (serverTick - old!!.sourceTick).toDouble()
            val expectedEnd = start + span
            val correction = if (!discontinuity && !depleted) {
                (serverTick + offset + delay - expectedEnd).coerceIn(-span * MAX_CLOCK_ADJUSTMENT, span * MAX_CLOCK_ADJUSTMENT)
            } else {
                0.0
            }

            val earlier = ArrayList<Entry>(MAX_SEGMENTS)
            var segmentPrevious = previous
            var segmentStart = start
            if (!discontinuity) {
                for (entry in old!!.earlierSegments) {
                    if (entry.endTick > now) {
                        earlier.add(entry)
                    }
                }
                if (old.endTick > now) {
                    earlier.add(old.copy(earlierSegments = emptyList()))
                }
                if (earlier.size == MAX_SEGMENTS) {
                    val future = earlier.removeAt(earlier.lastIndex)
                    segmentPrevious = future.previous
                    segmentStart = future.startTick
                }
            }

            next[snapshot.id] = Entry(
                previous = segmentPrevious,
                current = snapshot,
                previousPose = VehiclePoseSnapshot.decode(segmentPrevious.pose)!!,
                currentPose = VehiclePoseSnapshot.decode(snapshot.pose)!!,
                receivedTick = now,
                interval = interval,
                sourceTick = serverTick,
                startTick = segmentStart,
                endTick = expectedEnd + correction,
                clockOffset = offset,
                earlierSegments = earlier.toList()
            )
        }

        entries.clear()
        entries.putAll(next)
        revision++
        rangeBlocks = range
        sequence = frame
        pending = null
        return true
    }

    companion object {
        const val PER_PACKET = 16
        const val MAX_VEHICLES = 256
        const val MAX_PARTS = 16
        const val EXPIRY_TICKS = 60L
        const val MAX_SEGMENTS = 4
        const val BUFFER_INTERVALS = 2
        private const val MAX_CLOCK_ADJUSTMENT = 0.125

        fun segment(entry: Entry, tick: Double): Entry {
            var index = 0
            while (index < entry.earlierSegments.size) {
                val earlier = entry.earlierSegments[index++]
                if (tick <= earlier.endTick) {
                    return earlier
                }
            }
            return entry
        }

        fun alpha(entry: Entry, tick: Double): Float {
            return if (tick.isFinite() && entry.endTick > entry.startTick) {
                ((tick - entry.startTick) / (entry.endTick - entry.startTick)).toFloat().coerceIn(0.0F, 1.0F)
            } else {
                1.0F
            }
        }

        fun fixedWingControls(entry: Entry, segment: Entry, alpha: Float): FarFixedWingVisualState? {
            val latest = entry.currentFixedWingControls ?: return null
            val sampled = segment.currentFixedWingControls ?: return null
            return if (latest.serverTick >= sampled.serverTick && latest.sequence - sampled.sequence >= 0) {
                FarFixedWingVisualState.interpolate(segment.previousFixedWingControls, sampled, alpha)
            } else {
                latest
            }
        }

        @JvmOverloads
        fun interpolate(entry: Entry, alpha: Float, latest: FarVehicleSnapshot = entry.current): FarVehicleSnapshot {
            fun linear(a: Float, x: Float, y: Float): Float = Mth.lerp(a, x, y)
            fun angle(a: Float, x: Float, y: Float): Float = Mth.rotLerp(a, x, y)

            val a = alpha.coerceIn(0.0F, 1.0F)
            val old = entry.previous
            val value = entry.current
            val p = old.parts
            val q = value.parts
            val g = old.runningGear
            val h = value.runningGear

            val propeller = if (old.propeller in 0.0F..360.0F && value.propeller in 0.0F..360.0F && value.propeller - old.propeller < -180.0F) {
                Mth.positiveModulo(linear(a, old.propeller, value.propeller + 360.0F), 360.0F)
            } else {
                linear(a, old.propeller, value.propeller)
            }

            return latest.copy(
                x = Mth.lerp(a.toDouble(), old.x, value.x),
                y = Mth.lerp(a.toDouble(), old.y, value.y),
                z = Mth.lerp(a.toDouble(), old.z, value.z),
                yaw = angle(a, old.yaw, value.yaw),
                pitch = angle(a, old.pitch, value.pitch),
                roll = angle(a, old.roll, value.roll),
                parts = latest.parts.copy(
                    interpolatedHullYawDegrees = angle(a, p.interpolatedHullYawDegrees, q.interpolatedHullYawDegrees),
                    hullPitchDegrees = angle(a, p.hullPitchDegrees, q.hullPitchDegrees),
                    hullRollDegrees = angle(a, p.hullRollDegrees, q.hullRollDegrees),
                    turretWorldYawDegrees = angle(a, p.turretWorldYawDegrees, q.turretWorldYawDegrees),
                    turretPitchDegrees = linear(a, p.turretPitchDegrees, q.turretPitchDegrees),
                    turretYawFromRenderedHullDegrees = angle(a, p.turretYawFromRenderedHullDegrees, q.turretYawFromRenderedHullDegrees),
                    barrelPitchDegrees = linear(a, p.barrelPitchDegrees, q.barrelPitchDegrees),
                    stationYawRelativeToTurretDegrees = angle(a, p.stationYawRelativeToTurretDegrees, q.stationYawRelativeToTurretDegrees),
                    stationYawFromRenderedHullDegrees = angle(a, p.stationYawFromRenderedHullDegrees, q.stationYawFromRenderedHullDegrees),
                    stationPitchDegrees = linear(a, p.stationPitchDegrees, q.stationPitchDegrees),
                    stationPitchRadians = linear(a, p.stationPitchRadians, q.stationPitchRadians),
                    ags30PitchDegrees = if (latest.parts.ags30PitchDegrees == null) {
                        null
                    } else if (p.ags30PitchDegrees != null && q.ags30PitchDegrees != null) {
                        linear(a, p.ags30PitchDegrees, q.ags30PitchDegrees)
                    } else {
                        q.ags30PitchDegrees
                    },
                    recoilShake = linear(a, p.recoilShake, q.recoilShake)
                ),
                runningGear = latest.runningGear.copy(
                    leftWheelRotation = linear(a, g.leftWheelRotation, h.leftWheelRotation),
                    rightWheelRotation = linear(a, g.rightWheelRotation, h.rightWheelRotation),
                    leftTrackPhase = linear(a, g.leftTrackPhase, h.leftTrackPhase),
                    rightTrackPhase = linear(a, g.rightTrackPhase, h.rightTrackPhase),
                    rudderRotation = linear(a, g.rudderRotation, h.rudderRotation)
                ),
                propeller = propeller,
                gear = linear(a, old.gear, value.gear),
                flaps = value.flaps.mapIndexed { index, flap -> linear(a, old.flaps[index], flap) }
            )
        }
    }

    data class Entry @JvmOverloads constructor(
        val previous: FarVehicleSnapshot,
        val current: FarVehicleSnapshot,
        val previousPose: VehiclePoseSnapshot,
        val currentPose: VehiclePoseSnapshot,
        val receivedTick: Long,
        val interval: Int,
        val sourceTick: Long = 0L,
        val startTick: Double = receivedTick.toDouble(),
        val endTick: Double = receivedTick.toDouble() + interval.toDouble(),
        internal val clockOffset: Double = 0.0,
        internal val earlierSegments: List<Entry> = emptyList(),
    ) {
        val previousFixedWingControls: FarFixedWingVisualState? = if (previous.wreck) {
            null
        } else {
            FarFixedWingVisualState.decode(previous.visualData["sbw.fixed_wing_controls_v1"])
        }

        val currentFixedWingControls: FarFixedWingVisualState? = if (current.wreck) {
            null
        } else {
            FarFixedWingVisualState.decode(current.visualData["sbw.fixed_wing_controls_v1"])
        }
    }

    private data class Pending(
        val sequence: Long,
        val partCount: Int,
        val startedTick: Long,
        val serverTick: Long,
        val interval: Int,
        val range: Int,
        val parts: MutableMap<Int, List<FarVehicleSnapshot>> = HashMap(),
    )
}
