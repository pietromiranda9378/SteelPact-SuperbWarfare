package com.atsuishio.superbwarfare.client.model.block

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.block.entity.ContainerBlockEntity
import software.bernie.geckolib.model.GeoModel

class ContainerBlockModel : GeoModel<ContainerBlockEntity>() {
    override fun getAnimationResource(animatable: ContainerBlockEntity) = Mod.loc("animations/container.animation.json")

    override fun getModelResource(animatable: ContainerBlockEntity) = Mod.loc("geo/container.geo.json")

    override fun getTextureResource(animatable: ContainerBlockEntity) = Mod.loc("textures/block/container.png")
}
