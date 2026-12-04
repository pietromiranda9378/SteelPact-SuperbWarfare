package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainPolicy
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d

object AircraftCombatEffects {
    @JvmStatic
    fun missileBurst(missile: Entity, target: Entity?): Boolean {
        return burst(missile, target as? VehicleEntity, ExplosionBurstMessage.Recipe.AIR_MISSILE)
    }

    @JvmStatic
    fun aircraftBreakup(vehicle: VehicleEntity): Boolean {
        return burst(vehicle, vehicle, ExplosionBurstMessage.Recipe.AIRCRAFT_BREAKUP)
    }

    private fun burst(source: Entity, retained: VehicleEntity?, recipe: ExplosionBurstMessage.Recipe): Boolean {
        val level = source.level() as? ServerLevel ?: return false
        val fuselage = if (recipe === ExplosionBurstMessage.Recipe.AIRCRAFT_BREAKUP) {
            retained?.computed()?.aircraftTerrainContact?.fuselage
        } else {
            null
        }
        val point = if (fuselage != null && retained != null) {
            val center = fuselage.minimum.add(fuselage.maximum).scale(0.5)
            val world = retained.getVehicleTransform(1.0f).transformPosition(Vector3d(center.x, center.y, center.z))
            Vec3(world.x, world.y, world.z)
        } else {
            source.boundingBox.center
        }
        if (!point.x.isFinite() || !point.y.isFinite() || !point.z.isFinite()) return false

        val message = ExplosionBurstMessage(recipe, point, false, level.random.nextLong(), source.stringUUID)
        for (player in level.players()) {
            val radius = FarTerrainServer.radius(player)
            if (player.distanceToSqr(point) <= 262144.0 ||
                (radius > 0 && FarTerrainPolicy.inside(player.x, player.z, point.x, point.z, radius)) ||
                (retained != null && retained.level() === level && FarTerrainServer.selected(player, retained))
            ) {
                MinecraftUtil.sendPacketTo(player, message)
            }
        }
        return true
    }
}
