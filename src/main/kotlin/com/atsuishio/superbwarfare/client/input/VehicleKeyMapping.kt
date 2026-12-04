package com.atsuishio.superbwarfare.client.input

import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.InputConstants.Key
import com.mojang.blaze3d.platform.InputConstants.Type
import net.minecraft.client.KeyMapping
import net.minecraftforge.client.settings.IKeyConflictContext
import net.minecraftforge.client.settings.KeyModifier

public class VehicleKeyMapping @JvmOverloads  public constructor(description: String,
   modifier: KeyModifier,
   type: Type,
   defaultKey: Int,
   category: String,
   inputContext: IKeyConflictContext = VehicleKeyConflictContext.INSTANCE as IKeyConflictContext
) : KeyMapping(description, inputContext, modifier, type, defaultKey, category) {
   private final val inputContext: IKeyConflictContext

   init {
      this.inputContext = inputContext
   }

   private fun modifierIsActive(): Boolean {
      return this.getKeyModifier() === KeyModifier.NONE || this.getKeyModifier().isActive(this.inputContext)
   }

   public open fun isActiveAndMatches(keyCode: Key): Boolean {
      return !(keyCode == InputConstants.UNKNOWN) && keyCode == this.getKey() && this.inputContext.isActive() && this.modifierIsActive()
   }

   public open fun isConflictContextAndModifierActive(): Boolean {
      return this.inputContext.isActive() && this.modifierIsActive()
   }

   public fun claims(keyCode: Key): Boolean {
      return this.isActiveAndMatches(keyCode)
   }

   @JvmOverloads
   fun VehicleKeyMapping(description: java.lang.String, modifier: KeyModifier, type: Type, defaultKey: Int, category: java.lang.String) {
      this(description, modifier, type, defaultKey, category, null, 32, null)
   }
}
