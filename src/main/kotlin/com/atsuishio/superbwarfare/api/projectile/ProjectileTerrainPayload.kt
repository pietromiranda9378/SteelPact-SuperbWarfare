package com.atsuishio.superbwarfare.api.projectile

import com.atsuishio.superbwarfare.api.aircraft.AircraftBombPenetrator
import com.atsuishio.superbwarfare.api.aircraft.AircraftClusterBomb
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity
import com.atsuishio.superbwarfare.entity.projectile.CannonShellEntity
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.world.entity.Entity

data class ProjectileTerrainPayload(
    val tntKg: Double,
    val blastRadius: Float,
    val shell: Boolean
) {
    init {
        require(tntKg.isFinite() && tntKg >= 0.0 && blastRadius.isFinite() && blastRadius >= 0.0f) {
            "Invalid projectile terrain payload (TNT kg=$tntKg, radius=$blastRadius)"
        }
    }

    internal fun writeSpawn(buffer: FriendlyByteBuf) {
        val flags = (if (tntKg > 0.0) 1 else 0) or (if (blastRadius > 0.0f) 2 else 0) or (if (shell) 4 else 0)
        buffer.writeByte(flags)
        if (tntKg > 0.0) {
            buffer.writeDouble(tntKg)
        }
        if (blastRadius > 0.0f) {
            buffer.writeFloat(blastRadius)
        }
    }

    internal fun stampReplay(snapshot: CompoundTag) {
        if (this == EMPTY) {
            snapshot.remove(REPLAY_KEY)
        } else {
            val tag = CompoundTag().apply {
                putDouble("TntKg", tntKg)
                putFloat("BlastRadius", blastRadius)
                putBoolean("Shell", shell)
            }
            snapshot.put(REPLAY_KEY, tag)
        }
    }

    companion object {
        @JvmField
        val EMPTY = ProjectileTerrainPayload(0.0, 0.0f, false)
        private const val REPLAY_KEY = "SbwTerrainPayload"

        fun from(entity: Entity): ProjectileTerrainPayload {
            val radius = when (entity) {
                is ProjectileEntity -> {
                    if (entity.level().isClientSide) {
                        return entity.clientTerrainPayload
                    }
                    entity.terrainBlastRadius()
                }
                is FastThrowableProjectile -> {
                    if (entity.level().isClientSide) {
                        return entity.clientTerrainPayload
                    }
                    if (entity is AerialBombEntity && (
                            AircraftClusterBomb.configured(entity)
                                || AircraftClusterBomb.isTypedChild(entity)
                                || AircraftClusterBomb.isSensorDispenser(entity)
                                || AircraftBombPenetrator.direction(entity) != null
                            )
                    ) {
                        return EMPTY
                    }
                    entity.explosionRadiusValue
                }
                else -> return EMPTY
            }

            val shell = entity is SmallCannonShellEntity || entity is CannonShellEntity || entity is MortarShellEntity
            require(radius.isFinite() && radius >= 0.0f) {
                "Invalid terrain blast radius $radius on projectile ${entity.stringUUID}"
            }
            val kg = TntEquivalents.resolve(entity)
            return if (!shell && kg == 0.0 && radius == 0.0f) EMPTY else ProjectileTerrainPayload(kg, radius, shell)
        }

        internal fun readSpawn(buffer: FriendlyByteBuf): ProjectileTerrainPayload {
            val flags = buffer.readUnsignedByte().toInt()
            if (flags == 0) return EMPTY
            require(flags in 1..7) { "Invalid projectile terrain payload flags $flags" }
            return ProjectileTerrainPayload(
                tntKg = if ((flags and 1) != 0) buffer.readDouble() else 0.0,
                blastRadius = if ((flags and 2) != 0) buffer.readFloat() else 0.0f,
                shell = (flags and 4) != 0
            )
        }

        @JvmStatic
        fun readReplay(snapshot: CompoundTag): ProjectileTerrainPayload {
            if (!snapshot.contains(REPLAY_KEY)) return EMPTY
            val tag = snapshot.getCompound(REPLAY_KEY)
            require(
                tag.contains("TntKg", Tag.TAG_DOUBLE.toInt())
                    && tag.contains("BlastRadius", Tag.TAG_FLOAT.toInt())
                    && tag.contains("Shell", Tag.TAG_BYTE.toInt())
            ) {
                "Invalid replay projectile terrain payload in $REPLAY_KEY"
            }
            return ProjectileTerrainPayload(tag.getDouble("TntKg"), tag.getFloat("BlastRadius"), tag.getBoolean("Shell"))
        }
    }
}
