package com.atsuishio.superbwarfare.data

data class SbwDataFileRefusal(
    val directory: String,
    val id: String,
    val location: String,
    val pack: String,
    val cause: Throwable
) {
    fun describe(): String {
        return "$location (id $id, directory $directory, pack $pack): ${causeChain(cause)}"
    }

    companion object {
        fun list(refusals: List<SbwDataFileRefusal>): String {
            return refusals.withIndex().joinToString("") { (i, r) -> "\n  ${i + 1}. ${r.describe()}" }
        }
    }
}

class SbwDataLoadException(val refusals: List<SbwDataFileRefusal>) : IllegalStateException(message(refusals)) {
    init {
        require(refusals.isNotEmpty()) { "SbwDataLoadException needs at least one refused file" }
        refusals.forEach { addSuppressed(it.cause) }
    }

    companion object {
        private fun message(refusals: List<SbwDataFileRefusal>): String {
            return "Superb Warfare refused ${refusals.size} data file${if (refusals.size == 1) "" else "s"}; the data load stops. Fix or remove each file:${SbwDataFileRefusal.list(refusals)}"
        }
    }
}

class MissingSbwDataException(
    val kind: String,
    val directory: String,
    val id: String,
    val loaded: Int
) : IllegalStateException(message(kind, directory, id, loaded)) {
    companion object {
        fun expectedFile(directory: String, id: String): String {
            val colon = id.indexOf(':')
            val namespace = if (colon < 0) "minecraft" else id.substring(0, colon)
            val path = id.substring(colon + 1)
            return "data/$namespace/$directory/$path.json"
        }

        private fun message(kind: String, directory: String, id: String, loaded: Int): String {
            return buildString {
                append("No Superb Warfare $kind data for '$id' (expected file ${expectedFile(directory, id)}); ")
                if (loaded == 0) {
                    append("no $kind data is loaded on this side at all: the data packs have not loaded, or the server's ")
                    append("data sync has not reached this client")
                } else {
                    append("$loaded other $kind entries are loaded")
                }
            }
        }
    }
}

internal fun causeChain(t: Throwable): String {
    return generateSequence(t) { c -> c.cause?.takeIf { it !== c } }
        .take(8)
        .joinToString(" <- ") { c -> "${c::class.java.simpleName}: ${c.message ?: "(no message)"}" }
}
