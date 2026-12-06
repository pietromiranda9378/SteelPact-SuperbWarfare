package com.atsuishio.superbwarfare.api.vehicle.render

data class FarFixedWingVisualState private constructor(
    val sequence: Int,
    val serverTick: Long,
    val elevator: Float,
    val aileron: Float,
    val rudder: Float,
    val throttle: Double,
    val airbrake: Float = 0.0f,
    val afterburner: Boolean = false,
    val wingSweep: Float = 0.0f
) {
    init {
        require(serverTick >= 0L)
        require(!elevator.isInfinite() && !elevator.isNaN() && elevator in -1.0f..1.0f)
        require(!aileron.isInfinite() && !aileron.isNaN() && aileron in -1.0f..1.0f)
        require(!rudder.isInfinite() && !rudder.isNaN() && rudder in -1.0f..1.0f)
        require(!throttle.isInfinite() && !throttle.isNaN() && throttle in 0.0..1.0)
        require(!airbrake.isInfinite() && !airbrake.isNaN() && airbrake in 0.0f..1.0f)
        require(!wingSweep.isInfinite() && !wingSweep.isNaN() && wingSweep in 0.0f..1.0f)
    }

    fun encode(): String =
        "4;$sequence;$serverTick;$elevator;$aileron;$rudder;$throttle;$airbrake;${if (afterburner) 1 else 0};$wingSweep"

    companion object {
        const val VISUAL_KEY: String = "fixed_wing_controls"
        const val MAX_TEXT_LENGTH: Int = 192

        @JvmOverloads
        fun create(
            sequence: Int,
            serverTick: Long,
            elevator: Float,
            aileron: Float,
            rudder: Float,
            throttle: Double,
            airbrake: Float = 0.0f,
            afterburner: Boolean = false,
            wingSweep: Float = 0.0f
        ): FarFixedWingVisualState? {
            if (serverTick < 0L ||
                elevator.isInfinite() || elevator.isNaN() || elevator !in -1.0f..1.0f ||
                aileron.isInfinite() || aileron.isNaN() || aileron !in -1.0f..1.0f ||
                rudder.isInfinite() || rudder.isNaN() || rudder !in -1.0f..1.0f ||
                throttle.isInfinite() || throttle.isNaN() || throttle !in 0.0..1.0 ||
                airbrake.isInfinite() || airbrake.isNaN() || airbrake !in 0.0f..1.0f ||
                wingSweep.isInfinite() || wingSweep.isNaN() || wingSweep !in 0.0f..1.0f
            ) {
                return null
            }
            return FarFixedWingVisualState(
                sequence = sequence,
                serverTick = serverTick,
                elevator = elevator,
                aileron = aileron,
                rudder = rudder,
                throttle = throttle,
                airbrake = airbrake,
                afterburner = afterburner,
                wingSweep = wingSweep
            )
        }

        fun decode(text: String?): FarFixedWingVisualState? {
            if (text == null || text.length > MAX_TEXT_LENGTH) return null
            val fields = text.split(';')
            val version = when {
                fields.size == 7 && fields[0] == "1" -> 1
                fields.size == 8 && fields[0] == "2" -> 2
                fields.size == 9 && fields[0] == "3" -> 3
                fields.size == 10 && fields[0] == "4" -> 4
                else -> return null
            }

            val afterburner = if (version < 3) {
                false
            } else {
                when (fields[8]) {
                    "0" -> false
                    "1" -> true
                    else -> return null
                }
            }

            val wingSweep = if (version < 4) {
                0.0f
            } else {
                fields[9].toFloatOrNull() ?: return null
            }

            val sequence = fields[1].toIntOrNull() ?: return null
            val serverTick = fields[2].toLongOrNull() ?: return null
            val elevator = fields[3].toFloatOrNull() ?: return null
            val aileron = fields[4].toFloatOrNull() ?: return null
            val rudder = fields[5].toFloatOrNull() ?: return null
            val throttle = fields[6].toDoubleOrNull() ?: return null
            val airbrake = if (version == 1) 0.0f else fields[7].toFloatOrNull() ?: return null

            return create(sequence, serverTick, elevator, aileron, rudder, throttle, airbrake, afterburner, wingSweep)
        }

        fun interpolate(
            previous: FarFixedWingVisualState?,
            current: FarFixedWingVisualState?,
            alpha: Float
        ): FarFixedWingVisualState? {
            if (current == null || alpha.isInfinite() || alpha.isNaN()) return null
            if (previous == null || current.serverTick <= previous.serverTick || current.sequence - previous.sequence <= 0) {
                return current
            }
            val a = alpha.coerceIn(0.0f, 1.0f)
            if (a == 0.0f) return previous
            if (a == 1.0f) return current

            fun linear(x: Float, y: Float): Float = x + a * (y - x)

            return create(
                sequence = current.sequence,
                serverTick = current.serverTick,
                elevator = linear(previous.elevator, current.elevator),
                aileron = linear(previous.aileron, current.aileron),
                rudder = linear(previous.rudder, current.rudder),
                throttle = previous.throttle + a.toDouble() * (current.throttle - previous.throttle),
                airbrake = linear(previous.airbrake, current.airbrake),
                afterburner = current.afterburner,
                wingSweep = linear(previous.wingSweep, current.wingSweep)
            )
        }
    }
}
