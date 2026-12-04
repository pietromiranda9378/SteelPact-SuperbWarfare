package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.item.gun.vehicle.VehicleGun
import java.util.concurrent.ConcurrentHashMap
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity

object ProjectileReductionEligibility {
    private const val ORIGIN = "SBWVehicleBulletReductionKind"
    private val munitions = ConcurrentHashMap<ResourceLocation, Kind>()

    @JvmStatic
    fun registerMunition(id: ResourceLocation, kind: Kind) {
        val previous = munitions.putIfAbsent(id, kind)
        require(previous == null || previous == kind) {
            "Conflicting vehicle bullet reduction kinds for $id"
        }
    }

    private fun nativeGunRound(entity: Entity): Boolean {
        if (entity !is ProjectileEntity && entity !is SmallCannonShellEntity) return false
        return entity.type === ModEntities.PROJECTILE.get() || entity.type === ModEntities.SMALL_CANNON_SHELL.get()
    }

    @JvmStatic
    fun capture(entity: Entity, parameters: ShootParameters) {
        if (!nativeGunRound(entity)) return
        val kind = if (parameters.data.item is VehicleGun && parameters.ammoSupplier is VehicleEntity) {
            registeredKind(ProjectileProfiles.combatDescriptor(entity)?.munitionType)
        } else {
            null
        }
        writeOrigin(entity.persistentData, kind)
    }

    internal fun registeredKind(id: ResourceLocation?): Kind? {
        return id?.let { munitions[it] }
    }

    @JvmStatic
    fun classify(entity: Entity): Kind? {
        return if (nativeGunRound(entity)) readOrigin(entity.persistentData) else null
    }

    internal fun writeOrigin(tag: CompoundTag, kind: Kind?) {
        if (kind == null) {
            tag.remove(ORIGIN)
        } else {
            tag.putByte(ORIGIN, kind.savedId)
        }
    }

    internal fun readOrigin(tag: CompoundTag): Kind? {
        if (!tag.contains(ORIGIN, Tag.TAG_BYTE.toInt())) return null
        return when (tag.getByte(ORIGIN)) {
            Kind.AUTOCANNON.savedId -> Kind.AUTOCANNON
            Kind.MACHINE_GUN.savedId -> Kind.MACHINE_GUN
            else -> null
        }
    }

    enum class Kind(val savedId: Byte) {
        AUTOCANNON(1),
        MACHINE_GUN(2)
    }
}
