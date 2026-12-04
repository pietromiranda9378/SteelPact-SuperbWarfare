package com.atsuishio.superbwarfare.api.weapon

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.ProjectileTerrainPayload
import com.atsuishio.superbwarfare.api.vehicle.weapon.AircraftRoundConsolidation
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.PacketLimitProfiles
import com.atsuishio.superbwarfare.network.message.receive.FlightRoundStateMessage
import com.atsuishio.superbwarfare.serialization.ByteBufDecoder
import com.atsuishio.superbwarfare.serialization.ByteBufEncoder
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.network.PacketDistributor
import java.util.UUID
import java.util.WeakHashMap
import java.util.function.Consumer
import java.util.function.Predicate

@EventBusSubscriber(modid = "superbwarfare")
object FlightRoundVisuals {
    private val active = WeakHashMap<Entity, Active>()
    private var receiver: Consumer<FlightRoundStateMessage>? = null
    private var sampleProvider: FlightRoundSampleProvider? = null
    private var replayOwner: Predicate<UUID>? = null
    private var previousSampleProvider: FlightRoundSampleProvider? = null
    private var spawnReceiver: Consumer<FlightRoundSpawn>? = null
    private val awaitingClient = LinkedHashSet<UUID>()
    private val nativeClient = LinkedHashSet<UUID>()
    private var ageSampleProvider: FlightRoundAgeSampleProvider? = null

    @SubscribeEvent
    fun stopped(event: ServerStoppedEvent) {
        active.clear()
    }

    @JvmStatic
    fun setAgeSampleProvider(provider: FlightRoundAgeSampleProvider) {
        ageSampleProvider = provider
    }

    @JvmStatic
    fun clientAgeSample(id: UUID, partial: Float, age: Double): FlightRoundClientSample {
        if (!age.isFinite() || age < 0.0 || age > 12000.0) {
            return FlightRoundClientSample.WAITING
        }
        return ageSampleProvider?.sample(id, partial, age) ?: FlightRoundClientSample.UNOWNED
    }

    @JvmStatic
    fun usesNativeClientPresentation(id: UUID): Boolean = nativeClient.contains(id)

    @JvmStatic
    fun useNativeClientPresentation(id: UUID) {
        awaitingClient.remove(id)
        nativeClient.add(id)
        while (nativeClient.size > 4096) {
            val iterator = nativeClient.iterator()
            iterator.next()
            iterator.remove()
        }
    }

    @JvmStatic
    fun setSpawnReceiver(receiver: Consumer<FlightRoundSpawn>) {
        spawnReceiver = receiver
    }

    @JvmStatic
    fun clearClientMarkers() {
        awaitingClient.clear()
        nativeClient.clear()
    }

    @JvmStatic
    fun writeSpawn(round: Entity, buffer: FriendlyByteBuf) {
        val state = active[round]
        buffer.writeBoolean(state != null)
        if (state != null) {
            ByteBufEncoder(buffer, PacketLimitProfiles.FIRED_VISUAL).encodeSerializableValue(
                FlightRoundSpawn.serializer(),
                FlightRoundSpawn(state.source.id, state.frame, state.launch, state.states.toList())
            )
        }
    }

    @JvmStatic
    fun readSpawn(round: Entity, buffer: FriendlyByteBuf) {
        if (!buffer.readBoolean()) return
        val spawn = ByteBufDecoder(buffer, PacketLimitProfiles.FIRED_VISUAL)
            .decodeSerializableValue(FlightRoundSpawn.serializer())
        require(spawn.launch.projectileId == round.uuid) { "Stamped projectile spawn identity mismatch" }

        spawnReceiver?.accept(spawn)
        if (!nativeClient.contains(round.uuid)) {
            awaitingClient.add(round.uuid)
        }
        while (awaitingClient.size > 4096) {
            val iterator = awaitingClient.iterator()
            iterator.next()
            iterator.remove()
        }
    }

    @JvmStatic
    fun setPreviousSampleProvider(provider: FlightRoundSampleProvider) {
        previousSampleProvider = provider
    }

    @JvmStatic
    fun clientPreviousSample(projectileId: UUID, partialTicks: Float): FlightRoundClientSample {
        val current = clientSample(projectileId, partialTicks)
        if (current.status != FlightRoundSampleStatus.ACTIVE) {
            return current
        }
        return previousSampleProvider?.sample(projectileId, partialTicks) ?: FlightRoundClientSample.WAITING
    }

    @JvmStatic
    fun setSampleProvider(provider: FlightRoundSampleProvider) {
        sampleProvider = provider
    }

    @JvmStatic
    fun setReplayOwner(provider: Predicate<UUID>) {
        replayOwner = provider
    }

    @JvmStatic
    fun ownsClientPresentation(id: UUID): Boolean {
        return !nativeClient.contains(id) && (awaitingClient.contains(id) || replayOwner?.test(id) == true)
    }

    @JvmStatic
    fun clientSample(projectileId: UUID, partialTicks: Float): FlightRoundClientSample {
        if (nativeClient.contains(projectileId)) {
            return FlightRoundClientSample.UNOWNED
        }
        val sample = sampleProvider?.sample(projectileId, partialTicks) ?: FlightRoundClientSample.UNOWNED
        if (sample.status === FlightRoundSampleStatus.ACTIVE || sample.status === FlightRoundSampleStatus.ENDED) {
            awaitingClient.remove(projectileId)
        }
        return if (sample.status === FlightRoundSampleStatus.UNOWNED && awaitingClient.contains(projectileId)) {
            FlightRoundClientSample.WAITING
        } else {
            sample
        }
    }

    @JvmStatic
    fun setReceiver(value: Consumer<FlightRoundStateMessage>) {
        receiver = value
    }

    @JvmStatic
    fun receive(message: FlightRoundStateMessage) {
        receiver?.accept(message)
    }

    @JvmStatic
    fun prepare(round: Entity, parameters: ShootParameters) {
        val source = (parameters.ammoSupplier ?: parameters.shooter?.rootVehicle) as? VehicleEntity ?: return
        if (!source.usesStampedFlightPresentation() || source.level() !is ServerLevel || active.size >= 4096) return
        if (round !is ProjectileEntity && round !is SmallCannonShellEntity && round !is SmallRocketEntity && round !is MediumRocketEntity) return

        val frame = FiredVisualFrameReference.from(parameters.frameReference) ?: return
        val profile = ProjectileProfiles.resolve(round) ?: return
        val fast = round as? FastThrowableProjectile
        val projectile = round as? ProjectileEntity
        val gravity = projectile?.gravityPerTick() ?: fast!!.gravityValue
        val lifetime = projectile?.presentationLifetime() ?: (fast!!.lifeValue + 1).coerceIn(1, 12000)

        val tick = source.level().gameTime
        val snapshot = ProjectileProfiles.presentationSnapshot(profile)
        ProjectileTerrainPayload.from(round).stampReplay(snapshot)

        val launch = FlightRoundLaunch(
            round.uuid,
            source.uuid,
            tick,
            tick + 1L,
            round.position(),
            round.deltaMovement,
            gravity,
            fast != null,
            lifetime,
            profile.id,
            snapshot,
            ProjectileProfiles.shotSequence(round),
            AircraftRoundConsolidation.weight(round)
        )
        active[round] = Active(
            source = source,
            launch = launch,
            frame = frame,
            stepStart = launch.position,
            stepVelocity = launch.velocity,
            stepTime = tick.toDouble()
        )
    }

    @JvmStatic
    fun isEnrolled(round: Entity): Boolean = active.containsKey(round)

    @JvmStatic
    fun abort(round: Entity) {
        active.remove(round)
    }

    fun capture(source: VehicleEntity?, ids: List<UUID>): List<FlightRoundLaunch> {
        val level = source?.level() as? ServerLevel ?: return emptyList()
        if (!source.usesStampedFlightPresentation() || ids.size > 64) return emptyList()
        return ids.mapNotNull { id ->
            level.getEntity(id)?.let { active[it]?.launch }
        }
    }

    @JvmStatic
    fun pause(round: Entity, held: Boolean) {
        val state = active[round] ?: return
        if (state.held == held) return
        state.held = held
        send(
            state,
            FlightRoundStateMessage(
                round.uuid,
                state.source.uuid,
                (round.level().gameTime.toDouble() - 1.0).coerceAtLeast(state.launch.launchServerTick.toDouble()),
                round.position(),
                round.deltaMovement,
                false,
                round.tickCount.toDouble(),
                held
            )
        )
    }

    @JvmStatic
    fun beginStep(round: Entity) {
        val state = active[round] ?: return
        val position = round.position()
        val velocity = round.deltaMovement
        val now = round.level().gameTime
        val time = if (state.lastStepWorldEnd == now) now.toDouble() else (now - 1L).toDouble()
        val age = (round.tickCount - 1).coerceAtLeast(0).toDouble()

        if (state.held || state.boundary.changedBeforeStep(position, velocity)) {
            send(
                state,
                FlightRoundStateMessage(
                    round.uuid,
                    state.source.uuid,
                    time,
                    position,
                    velocity,
                    false,
                    age
                )
            )
        }

        state.held = false
        state.stepStart = position
        state.stepVelocity = velocity
        state.stepTime = time
        state.stepAge = age
    }

    @JvmStatic
    fun endStep(round: Entity) {
        val state = active[round] ?: return
        if (round.isRemoved) return

        val expectedVelocity = if (state.launch.fastThrowable) {
            NominalProjectileMotion.afterFastThrowableAirStep(state.stepVelocity, state.launch.gravity)
        } else {
            NominalProjectileMotion.afterStep(state.stepVelocity, state.launch.gravity)
        }
        if (state.stepStart.add(state.stepVelocity).distanceToSqr(round.position()) > 1.0E-12 ||
            expectedVelocity.distanceToSqr(round.deltaMovement) > 1.0E-12 ||
            round.tickCount % 12 == 0 ||
            state.stepTime == round.level().gameTime.toDouble()
        ) {
            send(
                state,
                FlightRoundStateMessage(
                    round.uuid,
                    state.source.uuid,
                    round.level().gameTime.toDouble(),
                    round.position(),
                    round.deltaMovement,
                    false,
                    round.tickCount.toDouble()
                )
            )
        }

        state.boundary.complete(round.position(), round.deltaMovement)
        state.lastStepWorldEnd = round.level().gameTime
    }

    @JvmStatic
    fun end(round: Entity, impact: Vec3?) {
        val state = active.remove(round) ?: return
        val endPosition = impact ?: round.position()
        val length = state.stepVelocity.lengthSqr()
        val fraction = if (impact != null && length > 1.0E-12) {
            (impact.subtract(state.stepStart).dot(state.stepVelocity) / length).coerceIn(0.0, 1.0)
        } else {
            1.0
        }
        val time = if (impact != null && state.stepTime < round.level().gameTime) {
            state.stepTime + fraction
        } else {
            round.level().gameTime.toDouble()
        }
        send(
            state,
            FlightRoundStateMessage(
                round.uuid,
                state.source.uuid,
                time.coerceAtLeast(state.launch.launchServerTick.toDouble()),
                endPosition,
                state.stepVelocity,
                true,
                if (impact != null) state.stepAge + fraction else round.tickCount.toDouble(),
                false,
                impact != null
            )
        )
    }

    private fun send(state: Active, message: FlightRoundStateMessage) {
        state.states.add(message)
        while (state.states.size > 64) {
            state.states.removeAt(0)
        }
        val target = PacketDistributor.TRACKING_ENTITY_AND_SELF.with { state.source }
        MinecraftUtil.sendPacketTo(target, message)
    }

    private data class Active(
        val source: VehicleEntity,
        val launch: FlightRoundLaunch,
        val frame: FiredVisualFrameReference,
        val states: MutableList<FlightRoundStateMessage> = ArrayList(),
        var stepStart: Vec3,
        var stepVelocity: Vec3,
        var stepTime: Double,
        var held: Boolean = false,
        var lastStepWorldEnd: Long = Long.MIN_VALUE,
        var stepAge: Double = 0.0,
        val boundary: FlightRoundStepBoundary = FlightRoundStepBoundary(launch.position, launch.velocity)
    )
}
