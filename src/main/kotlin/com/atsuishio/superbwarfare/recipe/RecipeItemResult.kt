package com.atsuishio.superbwarfare.recipe

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.tools.TagDataParser
import com.google.gson.JsonObject
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.ItemStack
import net.minecraftforge.registries.ForgeRegistries

internal object RecipeItemResult {
    fun create(itemId: String, count: Int, nbt: JsonObject?): ItemStack {
        val item = ForgeRegistries.ITEMS.getValue(ResourceLocation(itemId))
        if (item == null) {
            Mod.LOGGER.warn("invalid item: {}", itemId)
            return ItemStack.EMPTY
        }
        if (nbt == null) {
            return ItemStack(item, count)
        }
        val itemTag = TagDataParser.parse(nbt)
        val stackTag = CompoundTag()
        if (itemTag.contains("ForgeCaps")) {
            stackTag.put("ForgeCaps", itemTag.get("ForgeCaps"))
            itemTag.remove("ForgeCaps")
        }
        stackTag.put("tag", itemTag)
        stackTag.putString("id", itemId)
        stackTag.putInt("Count", count)
        return ItemStack.of(stackTag)
    }
}
