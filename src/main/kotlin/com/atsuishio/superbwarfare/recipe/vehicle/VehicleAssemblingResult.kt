package com.atsuishio.superbwarfare.recipe.vehicle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.item.container.ContainerBlockItem.Companion.createInstance
import com.atsuishio.superbwarfare.recipe.RecipeItemResult
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.ItemStack

class VehicleAssemblingResult {
    @JvmField
    @SerializedName("item")
    var itemString: String = ""

    @JvmField
    @SerializedName("entity")
    var entityTypeString: String = ""

    @JvmField
    @SerializedName("count")
    var count: Int = 1

    @JvmField
    @SerializedName("nbt")
    var nbt: JsonObject? = null

    @Transient
    @get:JvmName("result")
    var result: ItemStack? = null

    fun getResult(): ItemStack {
        this.result?.let { return it }

        val resolved = if (entityTypeString.isNotEmpty()) {
            val type = EntityType.byString(entityTypeString).orElse(null)
            if (type == null) {
                Mod.LOGGER.warn("invalid entity type: {}", entityTypeString)
                ItemStack.EMPTY
            } else {
                createInstance(type).copyWithCount(count)
            }
        } else if (itemString.isNotEmpty()) {
            RecipeItemResult.create(itemString, count, nbt)
        } else {
            ItemStack.EMPTY
        }

        this.result = resolved
        return resolved
    }
}
