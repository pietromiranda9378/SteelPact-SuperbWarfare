package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.ArrayDeque
import java.util.Collections
import java.util.Locale
import kotlin.math.abs

class AircraftLoadoutRules private constructor(
    private val sides: SideMass?,
    private val requires: List<Rule>,
    private val excludes: List<Rule>,
) {
    fun sideMassStatus(massPerMount: Map<String, Double>): SideMassStatus? {
        val s = sides ?: return null
        val leftKg = s.left.sumOf { mount ->
            (massPerMount[mount] ?: 0.0).takeIf { it.isFinite() }?.coerceAtLeast(0.0) ?: 0.0
        }
        val rightKg = s.right.sumOf { mount ->
            (massPerMount[mount] ?: 0.0).takeIf { it.isFinite() }?.coerceAtLeast(0.0) ?: 0.0
        }
        return SideMassStatus(leftKg, rightKg, s.maxKg, s.differenceKg)
    }

    fun evaluate(selections: Map<String, String>, massPerMount: Map<String, Double>): List<String> {
        val errors = ArrayList<String>()
        sideMassStatus(massPerMount)?.let { status ->
            if (status.leftKg > status.maxSideKg + MASS_EPSILON) {
                errors.add(java.lang.String.format(Locale.ROOT, "Left wing load (%.0f kg) exceeds %.0f kg limit.", status.leftKg, status.maxSideKg))
            }
            if (status.rightKg > status.maxSideKg + MASS_EPSILON) {
                errors.add(java.lang.String.format(Locale.ROOT, "Right wing load (%.0f kg) exceeds %.0f kg limit.", status.rightKg, status.maxSideKg))
            }
            if (status.differenceKg > status.maxDifferenceKg + MASS_EPSILON) {
                errors.add(java.lang.String.format(Locale.ROOT, "Wing mass imbalance (%.0f kg) exceeds %.0f kg limit.", status.differenceKg, status.maxDifferenceKg))
            }
        }
        for (rule in requires) {
            if (!rule.whenSelected.matches(selections)) continue
            for (required in rule.others) {
                if (!required.matches(selections)) {
                    errors.add("${rule.whenSelected.describe()} requires ${required.describe()}.")
                }
            }
        }
        for (rule in excludes) {
            if (!rule.whenSelected.matches(selections)) continue
            for (other in rule.others) {
                if (other.matches(selections)) {
                    errors.add("${rule.whenSelected.describe()} cannot be fitted with ${other.describe()}.")
                }
            }
        }
        return Collections.unmodifiableList(errors)
    }

    fun planChange(current: Map<String, String>, changedMount: String, chosenStore: String?): Map<String, String> {
        require(!changedMount.isBlank()) { "A changed mount is required." }
        val proposed = LinkedHashMap(current.filterValues { it.isNotEmpty() })
        if (chosenStore.isNullOrEmpty()) {
            proposed.remove(changedMount)
        } else {
            proposed[changedMount] = chosenStore
        }

        val protectedMounts = linkedSetOf(changedMount)
        val pending = ArrayDeque<String>()
        if (!chosenStore.isNullOrEmpty()) {
            pending.add(changedMount)
        }
        val visited = HashSet<Pair<String, String>>()

        while (pending.isNotEmpty()) {
            val mount = pending.removeFirst()
            val store = proposed[mount] ?: continue
            if (!visited.add(mount to store)) continue
            require(visited.size <= 32) { "Equipment dependency closure exceeds 32 mounts." }

            for (rule in requires) {
                if (rule.whenSelected.mount != mount || !rule.whenSelected.matches(proposed)) continue
                for (required in rule.others) {
                    val existing = proposed[required.mount]
                    val targetStore = if (existing in required.stores) {
                        existing!!
                    } else {
                        require(required.stores.size == 1) {
                            "Choose equipment for ${required.describe()}: dependency alternatives are ambiguous."
                        }
                        required.stores.single()
                    }
                    if (required.mount in protectedMounts && proposed[required.mount] != targetStore) {
                        throw IllegalArgumentException(
                            "Conflicting equipment requirements at ${required.mount}; requested choice is preserved."
                        )
                    }
                    proposed[required.mount] = targetStore
                    protectedMounts.add(required.mount)
                    pending.add(required.mount)
                }
            }
        }

        do {
            var changed = false
            for (rule in excludes) {
                if (!rule.whenSelected.matches(proposed)) continue
                for (other in rule.others) {
                    if (rule.whenSelected.matches(proposed) && other.matches(proposed)) {
                        val triggerProtected = rule.whenSelected.mount in protectedMounts
                        val otherProtected = other.mount in protectedMounts
                        if (triggerProtected && otherProtected) {
                            throw IllegalArgumentException(
                                "Required equipment conflicts: ${rule.whenSelected.describe()} and ${other.describe()}."
                            )
                        }
                        proposed.remove(if (otherProtected) rule.whenSelected.mount else other.mount)
                        changed = true
                    }
                }
            }
            for (rule in requires) {
                if (!rule.whenSelected.matches(proposed)) continue
                if (!rule.others.all { it.matches(proposed) }) {
                    if (rule.whenSelected.mount in protectedMounts) {
                        throw IllegalArgumentException(
                            "Required equipment for ${rule.whenSelected.describe()} conflicts with the requested choice."
                        )
                    }
                    proposed.remove(rule.whenSelected.mount)
                    changed = true
                }
            }
        } while (changed)

        return Collections.unmodifiableMap(proposed)
    }

    companion object {
        val EMPTY: AircraftLoadoutRules = AircraftLoadoutRules(null, emptyList(), emptyList())
        private const val MASS_EPSILON: Double = 1.0E-6
        private val STORE_ID: Regex = Regex("[a-z0-9_.-]+:[a-z0-9/._-]+")

        fun parse(definition: JsonObject, mountIds: Set<String>): AircraftLoadoutRules {
            val raw = definition.get("LoadoutRules") ?: return EMPTY
            val root = obj(raw, setOf("SideMass", "Requires", "Excludes"), "LoadoutRules")

            fun mount(value: JsonElement?): String {
                val id = string(value, "Mount")
                require(id.length <= 64 && id in mountIds) { "Unknown loadout-rule mount: $id" }
                return id
            }

            fun match(value: JsonElement?): Match {
                val item = obj(value ?: throw IllegalArgumentException("equipment condition must be an object"), setOf("Mount", "Stores"), "equipment condition")
                val mountId = mount(item.get("Mount"))
                val stores = array(item.get("Stores"), 1, 96, "Stores").map { element ->
                    val id = string(element, "store ID")
                    require(id.length <= 128 && STORE_ID.matches(id)) { "Invalid loadout-rule store ID: $id" }
                    id
                }
                require(stores.distinct().size == stores.size) { "Duplicate loadout-rule store" }
                return Match(mountId, stores.toSet())
            }

            fun rules(key: String, targets: String): List<Rule> {
                val rawRules = root.get(key) ?: return emptyList()
                return array(rawRules, 0, 1024, key).map { element ->
                    val item = obj(element, setOf("When", targets), key)
                    val whenEl = item.get("When") ?: throw IllegalArgumentException("Missing When")
                    val trigger = match(whenEl)
                    val others = array(item.get(targets), 1, 32, targets).map { match(it) }
                    require(others.distinct().size == others.size) { "Duplicate $targets condition" }
                    Rule(trigger, others)
                }
            }

            val sideMass = root.get("SideMass")?.let { rawSideMass ->
                val item = obj(rawSideMass, setOf("Left", "Right", "MaxKg", "MaxDifferenceKg"), "SideMass")
                val left = array(item.get("Left"), 1, 32, "Left").map { mount(it) }
                val right = array(item.get("Right"), 1, 32, "Right").map { mount(it) }
                require((left + right).distinct().size == left.size + right.size) {
                    "SideMass mounts must be distinct and disjoint"
                }
                SideMass(
                    left,
                    right,
                    number(item.get("MaxKg"), "MaxKg"),
                    number(item.get("MaxDifferenceKg"), "MaxDifferenceKg"),
                )
            }

            return AircraftLoadoutRules(sideMass, rules("Requires", "AllOf"), rules("Excludes", "With"))
        }

        private fun obj(value: JsonElement, keys: Set<String>, name: String): JsonObject {
            require(value.isJsonObject) { "$name must be an object" }
            val result = value.asJsonObject
            require(result.keySet().all { it in keys }) { "Unknown $name field" }
            return result
        }

        private fun string(value: JsonElement?, name: String): String {
            require(value != null && value.isJsonPrimitive && value.asJsonPrimitive.isString) { "$name must be a string" }
            return value.asString
        }

        private fun array(value: JsonElement?, min: Int, max: Int, name: String): List<JsonElement> {
            require(value != null && value.isJsonArray && value.asJsonArray.size() in min..max) {
                "$name requires $min..$max entries"
            }
            return value.asJsonArray.toList()
        }

        private fun number(value: JsonElement?, name: String): Double {
            require(value != null && value.isJsonPrimitive && value.asJsonPrimitive.isNumber) { "$name must be numeric" }
            val result = value.asDouble
            require(result.isFinite() && result in 0.0..100000.0) { "Invalid $name" }
            return result
        }
    }

    private data class Match(val mount: String, val stores: Set<String>) {
        fun matches(selections: Map<String, String>): Boolean = selections[mount] in stores
        fun describe(): String = "$mount (${stores.joinToString(" or ")})"
    }

    private data class Rule(val whenSelected: Match, val others: List<Match>)

    private data class SideMass(
        val left: List<String>,
        val right: List<String>,
        val maxKg: Double,
        val differenceKg: Double,
    )

    data class SideMassStatus(
        val leftKg: Double,
        val rightKg: Double,
        val maxSideKg: Double,
        val maxDifferenceKg: Double,
    ) {
        val differenceKg: Double
            get() = abs(leftKg - rightKg)

        val balanced: Boolean
            get() = leftKg <= maxSideKg + MASS_EPSILON &&
                rightKg <= maxSideKg + MASS_EPSILON &&
                differenceKg <= maxDifferenceKg + MASS_EPSILON
    }
}
