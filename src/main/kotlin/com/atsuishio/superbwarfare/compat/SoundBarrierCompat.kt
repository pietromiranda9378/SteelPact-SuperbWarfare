package com.atsuishio.superbwarfare.compat

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.SonicParticleBurst
import java.lang.reflect.Method
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.common.util.FakePlayerFactory
import net.minecraftforge.event.TickEvent
import net.minecraftforge.fml.ModList
import net.minecraftforge.fml.loading.FMLEnvironment
import net.minecraftforge.registries.ForgeRegistries
import org.apache.logging.log4j.LogManager

object SoundBarrierCompat {

    private var unavailable = false
    private val capture = ThreadLocal<Capture>()
    private val nativeTick: Method by lazy {
        Class.forName("com.example.examplemod.SonicEvents")
            .getMethod("onPlayerTick", TickEvent.PlayerTickEvent::class.java)
    }

    fun commonSetup() {
        if (ModList.get().isLoaded("supersonic") && FMLEnvironment.dist == Dist.DEDICATED_SERVER) {
            Class.forName("com.example.examplemod.network.PacketHandler")
                .getMethod("register")
                .invoke(null)
        }
    }

    @JvmStatic
    fun dispatching(): Boolean = capture.get() != null

    @JvmStatic
    fun effectVehicle(original: Entity): Entity = capture.get()?.vehicle ?: original

    @JvmStatic
    fun effectSpeed(original: Double): Double = if (dispatching()) 111.12111111111112 else original

    @JvmStatic
    fun suppressAutomatic(event: TickEvent.PlayerTickEvent): Boolean {
        return !dispatching() && (event.player.vehicle as? VehicleEntity)?.isFixedWingFlightVehicle == true
    }

    @JvmStatic
    fun collect(
        type: ParticleOptions,
        x: Double,
        y: Double,
        z: Double,
        count: Int,
        dx: Double,
        dy: Double,
        dz: Double,
        speed: Double,
    ): Boolean {
        val active = capture.get() ?: return false
        if (type !is SimpleParticleType) return true
        val id = ForgeRegistries.PARTICLE_TYPES.getKey(type.type)?.toString() ?: return true
        val burst = SonicParticleBurst(id, x, y, z, count, dx, dy, dz, speed)
        val same = if (count > 0) {
            active.bursts.indexOfFirst { it.copy(count = count) == burst && it.count > 0 }
        } else {
            -1
        }
        if (same >= 0) {
            active.bursts[same] = burst.copy(count = active.bursts[same].count + count)
        } else {
            active.bursts.add(burst)
        }
        check(active.bursts.size <= 64 && active.bursts.sumOf { maxOf(1, it.count) } <= 512) {
            "Unsupported SoundBarrier particle layout"
        }
        return true
    }

    fun particles(vehicle: VehicleEntity): List<SonicParticleBurst> {
        if (unavailable || !ModList.get().isLoaded("supersonic")) return emptyList()
        val level = vehicle.level() as? ServerLevel ?: return emptyList()
        check(!dispatching())
        val active = Capture(vehicle)
        val data = vehicle.persistentData
        val oldState = data.get("is_supersonic")?.copy()
        val oldTime = data.get("last_sonic_boom")?.copy()
        return try {
            capture.set(active)
            data.putBoolean("is_supersonic", false)
            data.putLong("last_sonic_boom", level.gameTime - 100L)
            nativeTick.invoke(null, TickEvent.PlayerTickEvent(TickEvent.Phase.END, FakePlayerFactory.getMinecraft(level)))
            check(active.bursts.isNotEmpty()) { "SoundBarrier did not supply its sonic effect" }
            active.bursts.toList()
        } catch (e: ReflectiveOperationException) {
            unavailable = true
            LogManager.getLogger("SBW SoundBarrier compatibility")
                .error("SoundBarrier effect dispatch failed; retaining the SBW fallback", e)
            emptyList()
        } catch (e: IllegalStateException) {
            unavailable = true
            LogManager.getLogger("SBW SoundBarrier compatibility")
                .error("Unsupported SoundBarrier effect; retaining the SBW fallback", e)
            emptyList()
        } finally {
            if (oldState == null) {
                data.remove("is_supersonic")
            } else {
                data.put("is_supersonic", oldState)
            }
            if (oldTime == null) {
                data.remove("last_sonic_boom")
            } else {
                data.put("last_sonic_boom", oldTime)
            }
            capture.remove()
        }
    }

    private data class Capture(
        val vehicle: VehicleEntity,
        val bursts: MutableList<SonicParticleBurst> = ArrayList(),
    )
}
