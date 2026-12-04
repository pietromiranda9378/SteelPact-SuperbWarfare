package com.atsuishio.superbwarfare.client.model.block

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.block.entity.LuckyContainerBlockEntity
import software.bernie.geckolib.model.GeoModel

class LuckyContainerBlockModel : GeoModel<LuckyContainerBlockEntity>() {
    override fun getAnimationResource(animatable: LuckyContainerBlockEntity) =
        Mod.loc("animations/container.animation.json")

    override fun getModelResource(animatable: LuckyContainerBlockEntity) = Mod.loc("geo/container.geo.json")

    override fun getTextureResource(animatable: LuckyContainerBlockEntity) = Mod.loc("textures/block/lucky_container.png")
}
