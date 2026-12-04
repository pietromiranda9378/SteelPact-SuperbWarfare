package com.atsuishio.superbwarfare.tools

import net.minecraft.world.level.Level

fun interface ExplosionFxHandler {
    fun handle(level: Level, context: ExplosionFxContext): Boolean
}
