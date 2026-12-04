package com.atsuishio.superbwarfare.client.input

class FixedWingHeldControls<K> {
    private val pressed = LinkedHashMap<Int, K>(5)
    private var center: K? = null

    fun press(slot: Int, key: K): Boolean {
        if (slot !in 0 until 5 || pressed.containsKey(slot)) {
            return false
        }
        pressed[slot] = key
        if (slot == 4) {
            center = key
        }
        return true
    }

    fun release(key: K) {
        pressed.entries.removeIf { it.value == key }
    }

    fun retain(slot: Int, expected: K) {
        if (pressed[slot] != expected) {
            pressed.remove(slot)
        }
        if (slot == 4 && center != null && center != expected) {
            center = null
        }
    }

    fun clear() {
        pressed.clear()
        center = null
    }

    fun mask(): Int {
        return (0..3).fold(0) { acc, slot ->
            if (pressed.containsKey(slot)) acc or (1 shl slot) else acc
        }
    }

    fun takeCenter(): Boolean {
        val hadCenter = center != null
        center = null
        return hadCenter
    }
}
