package com.atsuishio.superbwarfare.config.server

import com.atsuishio.superbwarfare.config.buildServerConfig

object ProjectileConfig {
    @JvmField
    val PROJECTILE_DESTROY_BLOCKS = buildServerConfig {
        push("projectile")

        comment("Set true to allow projectiles to destroy certain blocks")
        comment("是否允许子弹破坏方块")
        define("allow_projectile_destroy_blocks", false)
    }

    @JvmField
    val CONTINUE_REDUCED_TRACERS = buildServerConfig {
        comment("Continue visible tracers on watching clients after Active Projectile Reduction discards a vehicle bullet.")
        comment("Enabling this sends an additional handoff to each tracking client for eligible visible rounds.")
        define("continue_reduced_tracers", false)
    }

    @JvmField
    val DETACHED_GUN_ROUNDS = buildServerConfig {
        comment("Set true to keep unguided gun rounds (machine guns, autocannons, SPAA) out of the level's entity storage")
        comment("Their own flight, hit and damage code is unchanged; they skip entity sections and the entity tracker")
        define("detached_gun_rounds", false)
            .also { pop() }
    }

    @JvmStatic
    fun projectilesBreakBlocks(): Boolean = ExplosionConfig.MUNITION_BLOCK_DAMAGE.get() && PROJECTILE_DESTROY_BLOCKS.get()
}
