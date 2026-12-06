package com.atsuishio.superbwarfare.client.model.block

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.block.entity.SmallContainerBlockEntity
import software.bernie.geckolib.model.GeoModel

class SmallContainerBlockModel : GeoModel<SmallContainerBlockEntity>() {
    override fun getAnimationResource(animatable: SmallContainerBlockEntity) =
        Mod.loc("animations/small_container.animation.json")

    override fun getModelResource(animatable: SmallContainerBlockEntity) = Mod.loc("geo/small_container.geo.json")

    override fun getTextureResource(animatable: SmallContainerBlockEntity) =
        if (animatable.lootTableSeed != 0L && animatable.lootTableSeed % 205 == 0L) {
            Mod.loc("textures/block/small_container_sui.png")
        } else {
            Mod.loc("textures/block/small_container.png")
        }
}
