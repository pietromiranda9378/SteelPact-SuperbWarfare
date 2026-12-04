package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonObject
import net.minecraft.world.item.Item
import net.minecraftforge.items.IItemHandler
import java.util.SortedMap
import kotlin.math.max
import kotlin.math.min

object AircraftLoadoutCost {
    private val guidedCategories: Set<String> = setOf("AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION", "CRUISE")

    @JvmStatic
    fun releasedStore(store: JsonObject): Boolean {
        val category = store.get("Category")?.takeIf { it.isJsonPrimitive }?.asString ?: return false
        return category == "LASER_GUIDED" ||
            category == "COMMAND_GUIDED" ||
            (category in guidedCategories && store.has("Guidance")) ||
            (category == "BOMB" && store.has("Bomb")) ||
            (category == "CRUISE" && store.has("Flight"))
    }

    @JvmStatic
    fun ammoId(store: JsonObject): String? {
        if (!releasedStore(store)) return null
        return store.get("AmmoItem")?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { it.isNotBlank() }
    }

    @JvmStatic
    fun exempt(creative: Boolean, playerBox: Boolean, vehicleBox: Boolean): Boolean {
        return creative || playerBox || vehicleBox
    }

    @JvmStatic
    fun rounds(perPosition: Int, positions: Int, copies: Int): Int {
        return max(perPosition, 1) * max(positions, 0) * max(copies, 1)
    }

    @JvmStatic
    fun attached(capacity: Int, fired: Int, detached: (Int) -> Boolean): Int {
        val cap = max(capacity, 0)
        return (fired.coerceIn(0, cap) until cap).count { !detached(it) }
    }

    @JvmStatic
    fun change(old: Rack?, new: Rack?, exempt: Boolean): Change {
        if (old != null && new != null && old.store == new.store) {
            val ammo = new.ammo ?: return Change(emptyMap(), emptyMap(), 0)
            val paid = min(old.paid, old.rounds)
            if (new.rounds < old.rounds) {
                val refundCount = max(0, paid - new.rounds)
                return Change(emptyMap(), if (exempt) emptyMap() else positive(ammo, refundCount), paid - refundCount)
            }
            val added = new.rounds - old.rounds
            return if (!exempt && added != 0) {
                Change(mapOf(ammo to added), emptyMap(), paid + added)
            } else {
                Change(emptyMap(), emptyMap(), paid)
            }
        }
        val refund = if (!exempt && old?.ammo != null) {
            positive(old.ammo, min(old.paid, old.rounds))
        } else {
            emptyMap()
        }
        val charge = if (!exempt && new?.ammo != null) {
            positive(new.ammo, new.rounds)
        } else {
            emptyMap()
        }
        return Change(charge, refund, charge.values.sum())
    }

    @JvmStatic
    fun plan(old: Map<String, Rack>, new: Map<String, Rack>, exempt: Boolean): Plan {
        val changes = (old.keys + new.keys).associateWith { mount ->
            change(old[mount], new[mount], exempt)
        }
        val net: SortedMap<String, Int> = sortedMapOf()
        for (change in changes.values) {
            for ((ammo, count) in change.charge) {
                net.merge(ammo, count, Int::plus)
            }
            for ((ammo, count) in change.refund) {
                net.merge(ammo, -count, Int::plus)
            }
        }
        return Plan(changes, net.filterValues { it != 0 })
    }

    @JvmStatic
    fun shortfalls(net: Map<String, Int>, have: (String) -> Int): List<Shortfall> {
        return net.filterValues { it > 0 }.mapNotNull { (ammo, need) ->
            val owned = have(ammo)
            if (owned >= need) null else Shortfall(ammo, need, owned)
        }
    }

    @JvmStatic
    fun describe(shortfalls: List<Shortfall>, name: (String) -> String): String {
        return shortfalls.joinToString("; ") { "Need ${it.need} × ${name(it.ammo)} (have ${it.have})" }
    }

    @JvmStatic
    fun list(counts: Map<String, Int>, name: (String) -> String): String {
        return counts.entries.joinToString(", ") { "${it.value} × ${name(it.key)}" }
    }

    @JvmStatic
    fun summary(net: Map<String, Int>, name: (String) -> String): String {
        val plan = Plan(emptyMap(), net)
        val parts = listOfNotNull(
            plan.charges.takeIf { it.isNotEmpty() }?.let { "Cost ${list(it, name)}" },
            plan.refunds.takeIf { it.isNotEmpty() }?.let { "Refund ${list(it, name)}" },
        )
        return if (parts.isEmpty()) "No ammunition change" else parts.joinToString(" · ")
    }

    @JvmStatic
    fun count(inventory: IItemHandler, item: Item): Int {
        return (0 until inventory.slots).sumOf { slot ->
            val stack = inventory.getStackInSlot(slot)
            if (stack.`is`(item)) stack.count else 0
        }
    }

    @JvmStatic
    fun settle(inventory: IItemHandler, net: Map<Item, Int>, name: (Item) -> String, give: (Item, Int) -> Unit) {
        val charges = net.filterValues { it > 0 }
        val missing = charges.mapNotNull { (item, need) ->
            val owned = count(inventory, item)
            if (owned >= need) null else Triple(item, need, owned)
        }
        require(missing.isEmpty()) {
            missing.joinToString("; ") { (item, need, have) -> "Need $need × ${name(item)} (have $have)" }
        }

        val taken = LinkedHashMap<Item, Int>()
        for ((item, need) in charges) {
            var remaining = need
            for (slot in 0 until inventory.slots) {
                if (remaining == 0) break
                if (inventory.getStackInSlot(slot).`is`(item)) {
                    val extracted = inventory.extractItem(slot, remaining, false)
                    if (!extracted.isEmpty) {
                        remaining -= extracted.count
                        taken.merge(item, extracted.count, Int::plus)
                    }
                }
            }
            if (remaining > 0) {
                for ((refundItem, count) in taken) {
                    give(refundItem, count)
                }
                throw IllegalArgumentException("Need $need × ${name(item)} (have ${need - remaining})")
            }
        }
        for ((item, delta) in net) {
            if (delta < 0) {
                give(item, -delta)
            }
        }
    }

    private fun positive(ammo: String, count: Int): Map<String, Int> {
        return if (count > 0) mapOf(ammo to count) else emptyMap()
    }

    data class Change(val charge: Map<String, Int>, val refund: Map<String, Int>, val paid: Int)

    data class Plan(val changes: Map<String, Change>, val net: Map<String, Int>) {
        val charges: Map<String, Int>
            get() = net.filterValues { it > 0 }

        val refunds: Map<String, Int>
            get() = net.filterValues { it < 0 }.mapValues { -it.value }

        fun paid(mount: String): Int = changes[mount]?.paid ?: 0

        companion object {
            val FREE: Plan = Plan(emptyMap(), emptyMap())
        }
    }

    data class Rack(val store: String, val ammo: String?, val rounds: Int, val paid: Int = rounds) {
        init {
            require(rounds >= 0 && paid in 0..rounds) { "Invalid rack contents." }
        }
    }

    data class Shortfall(val ammo: String, val need: Int, val have: Int)
}
