package com.atsuishio.superbwarfare.api.projectile

import kotlinx.serialization.Serializable

@Serializable
enum class ProjectileHullDamageClass {
    DEFAULT,
    ATGM,
    HEAT,
    HEAT_FS,
    HE,
    APHE,
    APCR,
    APDS,
    APFSDS
}
