package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.projectile.Projectile
import java.util.concurrent.ConcurrentSkipListMap

object ProjectileCalibers {
    private const val AUTHORED_CALIBER: String = "SBWAuthoredCaliberMm"
    private val providers = ConcurrentSkipListMap<String, ProjectileCaliberProvider>()

    @JvmStatic
    fun capture(projectile: Projectile, caliber: Double?) {
        capture(projectile.persistentData, caliber)
    }

    internal fun capture(data: CompoundTag, caliber: Double?) {
        if (caliber == null) {
            data.remove(AUTHORED_CALIBER)
        } else {
            val value = if (caliber.isFinite() && caliber in 1.0..1000.0) caliber else Double.NaN
            data.putDouble(AUTHORED_CALIBER, value)
        }
    }

    internal fun authored(data: CompoundTag): Double? {
        return if (data.contains(AUTHORED_CALIBER, 6)) data.getDouble(AUTHORED_CALIBER) else null
    }

    @JvmStatic
    fun register(id: ResourceLocation, provider: ProjectileCaliberProvider) {
        if (providers.putIfAbsent(id.toString(), provider) != null) {
            throw IllegalStateException("Duplicate projectile caliber provider: $id")
        }
    }

    @JvmStatic
    fun resolveMillimetres(projectile: Projectile): Double? {
        if (projectile.level().isClientSide) {
            return null
        }
        val combat = ProjectileProfiles.combatDescriptor(projectile)
        if (combat != null) {
            return combat.diameterMm ?: combat.caliberMm
        }
        authored(projectile.persistentData)?.let { return it }
        for ((id, provider) in providers) {
            val result = try {
                provider.caliberMillimetres(projectile)
            } catch (e: RuntimeException) {
                val level = projectile.level()
                if (EliteDiagnostics.isEnabled(level)) {
                    EliteDiagnostics.record(
                        projectile,
                        "aircraft_damage",
                        "CALIBER_PROVIDER_FAILED",
                        "provider",
                        id,
                        "error",
                        e.javaClass.simpleName
                    )
                }
                return Double.NaN
            }
            if (result != null) {
                return result
            }
        }
        return null
    }
}
