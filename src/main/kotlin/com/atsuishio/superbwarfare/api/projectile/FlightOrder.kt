package com.atsuishio.superbwarfare.api.projectile

internal class FlightOrder<T : FlightOrder.Entry<T>> {
    var first: T? = null
        private set

    private var last: T? = null

    var sequence: Long = 0L
        private set

    var size: Int = 0
        private set

    fun add(entry: T) {
        sequence++
        entry.sequence = sequence
        entry.linked = true
        entry.previous = last
        if (last == null) {
            first = entry
        } else {
            last!!.next = entry
        }
        last = entry
        size++
    }

    fun remove(entry: T) {
        if (!entry.linked) return
        val prev = entry.previous
        val nxt = entry.next
        if (prev == null) {
            first = nxt
        } else {
            prev.next = nxt
        }
        if (nxt == null) {
            last = prev
        } else {
            nxt.previous = prev
        }
        entry.previous = null
        entry.linked = false
        size--
    }

    inline fun visitThrough(end: Long, visit: (T) -> Unit) {
        var entry = first
        while (entry != null && entry.sequence <= end) {
            val next = entry.next
            if (entry.linked) {
                visit(entry)
            }
            entry = next
        }
    }

    open class Entry<T> {
        var previous: T? = null
            internal set

        var next: T? = null
            internal set

        var sequence: Long = 0L
            internal set

        var linked: Boolean = false
            internal set
    }
}
