package com.atsuishio.superbwarfare.tools.blast

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import net.minecraft.world.entity.Entity

object TntEquivalents {
    const val NBT_KEY = "SbwTntEquivalentKg"

    @JvmStatic
    fun sanitize(kg: Double): Double =
        if (kg.isFinite() && kg > 0.0) kg.coerceAtMost(TntDefaultTable.MAX_KG) else 0.0

    @JvmStatic
    fun set(entity: Entity, kg: Double) {
        entity.persistentData.putDouble(NBT_KEY, sanitize(kg))
        (entity as? FastThrowableProjectile)?.farQueryRadiusChanged()
    }

    @JvmStatic
    fun explicit(entity: Entity): Double? {
        val data = entity.persistentData
        return if (data.contains(NBT_KEY, 99)) sanitize(data.getDouble(NBT_KEY)) else null
    }

    @JvmStatic
    fun resolve(entity: Entity?): Double {
        if (entity == null) return 0.0
        return explicit(entity) ?: TntDefaults.forEntity(entity) ?: 0.0
    }

    @JvmStatic
    fun copy(from: Entity, to: Entity) {
        explicit(from)?.let { set(to, it) }
    }

    @JvmStatic
    fun stamp(entity: Entity, data: GunData) {
        set(entity, data.get(GunProp.TNT_EQUIVALENT_KG))
    }
}
