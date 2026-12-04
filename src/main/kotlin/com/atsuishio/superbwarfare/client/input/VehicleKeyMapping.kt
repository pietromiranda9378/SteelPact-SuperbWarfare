package com.atsuishio.superbwarfare.client.input

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.KeyMapping
import net.minecraftforge.client.settings.IKeyConflictContext
import net.minecraftforge.client.settings.KeyModifier

class VehicleKeyMapping @JvmOverloads constructor(
    description: String,
    modifier: KeyModifier,
    type: InputConstants.Type,
    defaultKey: Int,
    category: String,
    private val inputContext: IKeyConflictContext = VehicleKeyConflictContext
) : KeyMapping(description, inputContext, modifier, type, defaultKey, category) {

    private fun modifierIsActive(): Boolean {
        return keyModifier === KeyModifier.NONE || keyModifier.isActive(inputContext)
    }

    override fun isActiveAndMatches(keyCode: InputConstants.Key): Boolean {
        return keyCode != InputConstants.UNKNOWN &&
            keyCode == key &&
            inputContext.isActive &&
            modifierIsActive()
    }

    override fun isConflictContextAndModifierActive(): Boolean {
        return inputContext.isActive && modifierIsActive()
    }

    fun claims(keyCode: InputConstants.Key): Boolean = isActiveAndMatches(keyCode)
}
