package com.atsuishio.superbwarfare.data.projectile

import com.atsuishio.superbwarfare.api.projectile.GuidedMissileGuidance
import com.google.gson.JsonParser
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

object ProjectileProfileDataValidator {
    const val REMOVED_AMMO_RACK_DAMAGE: String = "AmmoRackDamage"

    private val json = Json {
        isLenient = true
        allowTrailingComma = true
        allowSpecialFloatingPointValues = true
    }

    @JvmStatic
    fun validate(id: String, text: String) {
        val element = json.parseToJsonElement(text)
        val root = element as? JsonObject
            ?: throw IllegalArgumentException("Projectile profile $id is not a JSON object")
        val removed = removedKeys(root)
        require(removed.isEmpty()) {
            "Projectile profile $id still sets ${removed.joinToString()}. AmmoRackDamage was removed by the module damage redo (2026-11-13): ammo racks are ordinary 150 HP modules that take the round's ModuleDamage. Delete the key."
        }
        validateGuidanceExtensions(id, root)
    }

    private fun validateGuidanceExtensions(id: String, root: JsonObject) {
        val extensionsEl = root["Extensions"] ?: return
        val extensions = extensionsEl as? JsonObject
            ?: throw IllegalArgumentException("Projectile profile $id: Extensions must be a JSON object")

        val guidedEl = extensions["superbwarfare:guided_target_v1"]
        val loftEl = extensions["superbwarfare:top_attack_loft_v1"]

        val guidedMode = guidedEl?.let {
            GuidedMissileGuidance.GuidedTargetMode.parse(id, JsonParser.parseString(it.toString()))
        }
        val loftSpec = loftEl?.let {
            GuidedMissileGuidance.TopAttackLoftSpec.parse(id, JsonParser.parseString(it.toString()))
        }

        if (guidedMode == GuidedMissileGuidance.GuidedTargetMode.TOP_ATTACK && (loftSpec == null || !loftSpec.enabled)) {
            throw IllegalStateException("[SBW Top Attack] $id: guided_target_v1 Mode=TOP_ATTACK requires enabled superbwarfare:top_attack_loft_v1")
        }
    }

    @JvmStatic
    fun removedKeys(root: JsonObject): List<String> {
        val combat = root["Combat"] as? JsonObject ?: return emptyList()
        val found = ArrayList<String>(2)
        if ("AmmoRackDamage" in combat) {
            found.add("Combat.AmmoRackDamage")
        }
        val heAspect = combat["HeAspect"] as? JsonObject
        if (heAspect != null && "AmmoRackDamage" in heAspect) {
            found.add("Combat.HeAspect.AmmoRackDamage")
        }
        return found
    }
}
