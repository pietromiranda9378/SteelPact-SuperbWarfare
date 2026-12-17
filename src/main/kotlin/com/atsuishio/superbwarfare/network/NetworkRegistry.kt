package com.atsuishio.superbwarfare.network


import com.atsuishio.superbwarfare.network.message.receive.*
import com.atsuishio.superbwarfare.network.message.send.*
import com.atsuishio.superbwarfare.client.faractor.FarActorFrameMessage
import com.atsuishio.superbwarfare.serialization.ByteBufDecoder
import com.atsuishio.superbwarfare.serialization.ByteBufEncoder
import kotlinx.serialization.serializer
import net.minecraft.network.FriendlyByteBuf
import java.util.function.BiConsumer
import java.util.function.Function

private typealias PayloadContext = java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context>

private inline fun <reified T> encodeTo(registered: RegisteredPacketSchema, output: FriendlyByteBuf, value: T) {
    val startIndex = output.writerIndex()
    val startedAt = if (NetworkTelemetry.INSTANCE.isEnabled()) System.nanoTime() else 0L
    try {
        ByteBufEncoder(output, registered.schema.limits).encodeSerializableValue(serializer(), value)
        val encodedBytes = output.writerIndex() - startIndex
        require(encodedBytes <= registered.schema.limits.maxWireBytes) {
            "${registered.type.simpleName} encoded $encodedBytes bytes; limit=${registered.schema.limits.maxWireBytes}"
        }
        if (startedAt != 0L) {
            NetworkTelemetry.INSTANCE.recordEncode(registered, encodedBytes, System.nanoTime() - startedAt)
        }
    } catch (e: RuntimeException) {
        NetworkTelemetry.INSTANCE.recordReject(registered, PacketRejectReason.MALFORMED)
        throw e
    }
}

private inline fun <reified T> decodeFrom(registered: RegisteredPacketSchema, input: FriendlyByteBuf): T {
    val wireBytes = input.readableBytes()
    val startedAt = if (NetworkTelemetry.INSTANCE.isEnabled()) System.nanoTime() else 0L
    try {
        require(wireBytes <= registered.schema.limits.maxWireBytes) {
            "${registered.type.simpleName} declared $wireBytes bytes; limit=${registered.schema.limits.maxWireBytes}"
        }
        return ByteBufDecoder(input, registered.schema.limits).decodeSerializableValue(serializer<T>()).also {
            if (startedAt != 0L) {
                NetworkTelemetry.INSTANCE.recordDecode(registered, wireBytes, System.nanoTime() - startedAt)
            }
        }
    } catch (e: RuntimeException) {
        NetworkTelemetry.INSTANCE.recordReject(registered, PacketRejectReason.MALFORMED)
        throw e
    }
}

private inline fun <reified T : PacketPayload> playTo(
    schema: PacketSchema,
    expectedDirection: PacketDirection,
    reg: (Int, BiConsumer<T, FriendlyByteBuf>, Function<FriendlyByteBuf, T>, BiConsumer<T, PayloadContext>) -> Unit,
) {
    require(schema.direction == expectedDirection) {
        "Wrong direction for ${T::class.java.name}: ${schema.direction}, expected $expectedDirection"
    }
    NetworkPacketManifest.register(schema, T::class.java)
    val registered = NetworkPacketManifest.schemaFor(T::class.java)
    val instance = T::class.objectInstance ?: runCatching {
        T::class.java.getDeclaredField("INSTANCE").get(null) as? T
    }.getOrNull()
    if (instance != null) {
        reg(
            schema.id,
            { _, _ -> NetworkTelemetry.INSTANCE.recordEncode(registered, 0, 0L) },
            { input ->
                try {
                    require(input.readableBytes() == 0) {
                        "${registered.type.simpleName} must not contain a payload"
                    }
                    NetworkTelemetry.INSTANCE.recordDecode(registered, 0, 0L)
                    instance
                } catch (e: RuntimeException) {
                    NetworkTelemetry.INSTANCE.recordReject(registered, PacketRejectReason.MALFORMED)
                    throw e
                }
            },
            { msg, context -> msg.handleInternal(msg, context) },
        )
    } else {
        reg(
            schema.id,
            { value, buf -> encodeTo(registered, buf, value) },
            { buf -> decodeFrom(registered, buf) },
            { msg, context -> msg.handleInternal(msg, context) },
        )
    }
}

private inline fun <reified T : ServerPacketPayload> playToServer(schema: PacketSchema) {
    playTo<T>(schema, PacketDirection.PLAY_TO_SERVER) { id, enc, dec, handler ->
        NetworkRegistry.playToServer(id, T::class.java, enc, dec, handler)
    }
}

private inline fun <reified T : ClientPacketPayload> playToClient(schema: PacketSchema) {
    playTo<T>(schema, PacketDirection.PLAY_TO_CLIENT) { id, enc, dec, handler ->
        NetworkRegistry.playToClient(id, T::class.java, enc, dec, handler)
    }
}

private fun clientSchema(
    id: Int,
    limits: PacketCodecLimits = PacketLimitProfiles.TINY,
    delivery: PacketDelivery = PacketDelivery.LATEST_SNAPSHOT,
    priority: PacketPriority = PacketPriority.P2,
    owner: String = "network.client",
    feature: String = "legacy",
    since: Int = 1,
): PacketSchema = PacketSchema(
    id = id,
    direction = PacketDirection.PLAY_TO_CLIENT,
    sinceSchemaVersion = since,
    limits = limits,
    delivery = delivery,
    priority = priority,
    handlerOwner = owner,
    feature = feature,
)

private fun serverSchema(
    id: Int,
    limits: PacketCodecLimits = PacketLimitProfiles.TINY,
    delivery: PacketDelivery = PacketDelivery.RELIABLE_EDGE,
    priority: PacketPriority = PacketPriority.P0,
    owner: String = "network.server",
    feature: String = "legacy",
    since: Int = 1,
    rate: Int = 20,
    burst: Int = rate * 2,
): PacketSchema = PacketSchema(
    id = id,
    direction = PacketDirection.PLAY_TO_SERVER,
    sinceSchemaVersion = since,
    limits = limits,
    delivery = delivery,
    priority = priority,
    handlerOwner = owner,
    feature = feature,
    ratePerSecond = rate,
    burst = burst,
)

fun initializeNetwork() {
    registerPayloads()
    NetworkPacketManifest.seal()
}

private fun registerPayloads() {
    playToClient<ClientIndicatorMessage>(clientSchema(id = 0, delivery = PacketDelivery.REPLACEABLE_PRESENTATION, owner = "combat.feedback"))
    playToClient<ClientSetMotionMessage>(clientSchema(id = 1, delivery = PacketDelivery.EXACT_EVENT, priority = PacketPriority.P0, owner = "player.motion"))
    playToClient<DataSyncMessage>(clientSchema(id = 2, limits = PacketLimitProfiles.DATASET, delivery = PacketDelivery.BULK_STATE, priority = PacketPriority.P0, owner = "data.reload", feature = "dataset_sync"))
    playToClient<ClientMotionSyncMessage>(clientSchema(id = 3, delivery = PacketDelivery.LATEST_SNAPSHOT, priority = PacketPriority.P1, owner = "projectile.motion"))
    playToClient<ClientPhosphorusFireMessage>(clientSchema(id = 4, delivery = PacketDelivery.RELIABLE_EDGE, priority = PacketPriority.P1, owner = "combat.effect"))
    playToClient<ContainerDataMessage>(clientSchema(id = 5, limits = PacketLimitProfiles.CONTROL, delivery = PacketDelivery.LATEST_SNAPSHOT, priority = PacketPriority.P2, owner = "menu.energy"))
    playToClient<DrawClientMessage>(clientSchema(id = 6, delivery = PacketDelivery.RELIABLE_EDGE, owner = "gun.presentation"))
    playToClient<FinishAssemblingVehicleMessage>(clientSchema(id = 7, delivery = PacketDelivery.EXACT_EVENT, priority = PacketPriority.P1, owner = "vehicle.assembly"))
    playToClient<FiredVisualMessage>(
        clientSchema(
            id = 8,
            limits = PacketLimitProfiles.FIRED_VISUAL,
            delivery = PacketDelivery.EXACT_EVENT,
            priority = PacketPriority.P1,
            owner = "weapon.fired_visual",
            feature = "fired_visual",
            since = 49,
        )
    )
    playToClient<LivingGunKillMessage>(clientSchema(id = 9, delivery = PacketDelivery.REPLACEABLE_PRESENTATION, owner = "combat.kill_feed"))
    playToClient<PlayerVariablesSyncMessage>(clientSchema(id = 10, limits = PacketLimitProfiles.CONTROL, delivery = PacketDelivery.LATEST_SNAPSHOT, priority = PacketPriority.P1, owner = "player.capability"))
    playToClient<RadarMenuCloseMessage>(clientSchema(id = 11, delivery = PacketDelivery.RELIABLE_EDGE, owner = "radar.menu"))
    playToClient<RadarMenuOpenMessage>(clientSchema(id = 12, delivery = PacketDelivery.RELIABLE_EDGE, owner = "radar.menu"))
    playToClient<ResetCameraTypeMessage>(clientSchema(id = 13, delivery = PacketDelivery.RELIABLE_EDGE, priority = PacketPriority.P1, owner = "camera"))
    playToClient<ShakeClientMessage>(clientSchema(id = 14, delivery = PacketDelivery.REPLACEABLE_PRESENTATION, owner = "fx.shake"))
    playToClient<ShootClientMessage>(clientSchema(id = 15, delivery = PacketDelivery.EXACT_EVENT, owner = "gun.presentation"))
    playToClient<SoundClientMessage>(clientSchema(id = 16, limits = PacketLimitProfiles.PRESENTATION, delivery = PacketDelivery.REPLACEABLE_PRESENTATION, priority = PacketPriority.P2, owner = "fx.sound"))
    playToClient<TDMSyncMessage>(clientSchema(id = 17, limits = PacketLimitProfiles.PRESENTATION, delivery = PacketDelivery.LATEST_SNAPSHOT, priority = PacketPriority.P2, owner = "team.sync"))
    playToClient<EntitySyncMessage>(clientSchema(id = 18, limits = PacketLimitProfiles.CONTACT_STATE, delivery = PacketDelivery.LATEST_SNAPSHOT, priority = PacketPriority.P3, owner = "contact.legacy", feature = "legacy_contact"))
    playToClient<PlayerInfoSyncMessage>(clientSchema(id = 19, limits = PacketLimitProfiles.PRESENTATION, delivery = PacketDelivery.LATEST_SNAPSHOT, priority = PacketPriority.P3, owner = "contact.player", feature = "legacy_contact"))
    playToClient<ClientVehicleItemMessage>(clientSchema(id = 20, limits = PacketLimitProfiles.NBT_STATE, delivery = PacketDelivery.LATEST_SNAPSHOT, priority = PacketPriority.P1, owner = "vehicle.inventory"))
    playToServer<AdjustMortarAngleMessage>(serverSchema(id = 21, rate = 20))
    playToServer<AdjustZoomFovMessage>(serverSchema(id = 22, rate = 20))
    playToServer<AimVillagerMessage>(serverSchema(id = 23, owner = "npc.aim", rate = 10))
    playToServer<AssembleVehicleMessage>(serverSchema(id = 24, owner = "vehicle.assembly", rate = 4))
    playToServer<ChangeVehicleSeatMessage>(serverSchema(id = 25, owner = "vehicle.seat", rate = 10))
    playToServer<ActiveThermalImagingMessage>(serverSchema(id = 26, owner = "player.thermal", rate = 10))
    playToServer<ArtilleryIndicatorFireMessage>(serverSchema(id = 27, owner = "weapon.artillery", rate = 4))
    playToServer<DogTagFinishEditMessage>(serverSchema(id = 28, limits = PacketLimitProfiles.CONTROL, owner = "item.dog_tag", rate = 4))
    playToServer<DoubleJumpMessage>(serverSchema(id = 29, owner = "player.movement", rate = 4))
    playToServer<DroneFireMessage>(serverSchema(id = 30, owner = "vehicle.drone", rate = 10))
    playToServer<EditMessage>(serverSchema(id = 31, owner = "gun.edit", rate = 10))
    playToServer<FireKeyMessage>(serverSchema(id = 32, owner = "gun.input", rate = 80, burst = 160))
    playToServer<FireModeMessage>(serverSchema(id = 33, owner = "gun.mode", rate = 10))
    playToServer<FiringParametersEditMessage>(serverSchema(id = 34, owner = "weapon.artillery", rate = 10))
    playToServer<GunReforgeMessage>(serverSchema(id = 35, owner = "gun.reforge", rate = 4))
    playToServer<InteractMessage>(serverSchema(id = 36, owner = "player.interact", rate = 20))
    playToServer<LungeMineAttackMessage>(serverSchema(id = 37, owner = "combat.lunge", rate = 4))
    playToServer<MeleeAttackMessage>(serverSchema(id = 38, limits = PacketLimitProfiles.CONTROL, owner = "combat.melee", rate = 10))
    playToServer<MouseMoveMessage>(serverSchema(id = 39, delivery = PacketDelivery.LATEST_SNAPSHOT, priority = PacketPriority.P1, owner = "vehicle.input", rate = 40, burst = 80))
    playToServer<ParachuteMessage>(serverSchema(id = 40, owner = "player.parachute", rate = 4))
    playToServer<PlayerStopRidingMessage>(serverSchema(id = 41, owner = "vehicle.seat", feature = "dismount_double_tap", since = 25, rate = 12, burst = 24))
    playToServer<RadarChangeModeMessage>(serverSchema(id = 42, owner = "radar.control", rate = 10))
    playToServer<RadarSetPosMessage>(serverSchema(id = 43, owner = "radar.control", rate = 10))
    playToServer<RadarSetTargetMessage>(serverSchema(id = 44, owner = "radar.control", rate = 10))
    playToServer<RadarSetParametersMessage>(serverSchema(id = 45, owner = "radar.control", rate = 10))
    playToServer<ReloadMessage>(serverSchema(id = 46, owner = "gun.reload", rate = 10))
    playToServer<SeekingWeaponWarningMessage>(serverSchema(id = 47, delivery = PacketDelivery.REPLACEABLE_PRESENTATION, priority = PacketPriority.P2, owner = "weapon.seeker", rate = 20))
    playToServer<SensitivityMessage>(serverSchema(id = 48, owner = "gun.settings", rate = 10))
    playToServer<SetFiringParametersMessage>(serverSchema(id = 49, owner = "weapon.artillery", rate = 4))
    playToServer<SetPerkLevelMessage>(serverSchema(id = 50, owner = "gun.reforge", rate = 10))
    playToServer<ShootMessage>(serverSchema(id = 51, delivery = PacketDelivery.EXACT_EVENT, owner = "gun.fire", rate = 512, burst = 1024))
    playToServer<ShowChargingRangeMessage>(serverSchema(id = 52, owner = "menu.charging", rate = 10))
    playToServer<SwitchScopeMessage>(serverSchema(id = 53, owner = "gun.scope", rate = 20))
    playToServer<SwitchVehicleWeaponMessage>(serverSchema(id = 54, owner = "vehicle.weapon", rate = 20))
    playToServer<UnloadMessage>(serverSchema(id = 55, owner = "gun.reload", rate = 4))
    playToServer<VehicleActionInputMessage>(serverSchema(id = 56, limits = PacketLimitProfiles.CONTROL, owner = "vehicle.action", feature = "vehicle_action", since = 3, rate = 40, burst = 80))
    playToServer<VehicleFireMessage>(serverSchema(id = 57, delivery = PacketDelivery.RELIABLE_EDGE, owner = "vehicle.weapon", rate = 40, burst = 80))
    playToServer<VehicleMovementMessage>(serverSchema(id = 58, delivery = PacketDelivery.LATEST_SNAPSHOT, priority = PacketPriority.P1, owner = "vehicle.input", rate = 40, burst = 80))
    playToServer<WeaponZoomingMessage>(serverSchema(id = 59, delivery = PacketDelivery.LATEST_SNAPSHOT, priority = PacketPriority.P1, owner = "gun.input", rate = 40, burst = 80))
    playToServer<ZoomMessage>(serverSchema(id = 60, owner = "vehicle.zoom", rate = 20))
    playToServer<BlueprintCraftMessage>(serverSchema(id = 61, owner = "blueprint.craft", rate = 4))
    playToServer<BlueprintSetIndexMessage>(serverSchema(id = 62, owner = "blueprint.menu", rate = 10))
    playToClient<ExplosionBurstMessage>(
        clientSchema(
            id = 63,
            limits = PacketLimitProfiles.PRESENTATION,
            delivery = PacketDelivery.REPLACEABLE_PRESENTATION,
            priority = PacketPriority.P2,
            owner = "fx.explosion",
            feature = "explosion_burst",
            since = 3,
        )
    )
    playToServer<VehicleHelicopterAtgmCameraRayMessage>(
        serverSchema(
            id = 64,
            limits = PacketLimitProfiles.TINY,
            delivery = PacketDelivery.LATEST_SNAPSHOT,
            priority = PacketPriority.P1,
            owner = "vehicle.atgm_camera_ray",
            feature = "vehicle_atgm_camera_ray",
            since = 9,
            rate = 20,
            burst = 40,
        )
    )
    playToServer<CycleVehicleWeaponSlotMessage>(serverSchema(id = 65, owner = "vehicle.weapon", feature = "weapon_slot_cycle", since = 12, rate = 10, burst = 20))
    playToServer<SetVehicleGeometricZeroDistanceMessage>(serverSchema(id = 66, owner = "vehicle.aim", feature = "geometric_zero_fcs", since = 14, rate = 10, burst = 20))
    playToClient<VehicleGeometricZeroDistanceAckMessage>(clientSchema(id = 67, delivery = PacketDelivery.RELIABLE_EDGE, priority = PacketPriority.P1, owner = "vehicle.aim", feature = "geometric_zero_fcs", since = 14))
    playToClient<VehicleReloadSoundMessage>(clientSchema(id = 68, delivery = PacketDelivery.EXACT_EVENT, priority = PacketPriority.P1, owner = "vehicle.audio", feature = "reload_cycle_audio", since = 15))
    playToClient<EliteDiagnosticsStateMessage>(clientSchema(id = 69, delivery = PacketDelivery.RELIABLE_EDGE, priority = PacketPriority.P1, owner = "diagnostics.elite", feature = "elite_diagnostics", since = 15))
    playToClient<FarVehicleFrameMessage>(
        clientSchema(
            id = 70,
            limits = PacketLimitProfiles.FAR_RENDER,
            delivery = PacketDelivery.LATEST_SNAPSHOT,
            priority = PacketPriority.P3,
            owner = "vehicle.far_render",
            feature = "far_vehicle_frame",
            since = 26,
        )
    )
    playToServer<FixedWingPilotIntentMessage>(serverSchema(id = 71, delivery = PacketDelivery.LATEST_SNAPSHOT, priority = PacketPriority.P1, owner = "vehicle.flight", feature = "fixed_wing_pilot_intent", since = 24, rate = 20, burst = 40))
    playToClient<FixedWingPilotIntentStateMessage>(clientSchema(id = 72, delivery = PacketDelivery.LATEST_SNAPSHOT, priority = PacketPriority.P1, owner = "vehicle.flight", feature = "fixed_wing_pilot_intent", since = 24))
    playToServer<AircraftArmamentRequestMessage>(
        serverSchema(
            id = 73,
            limits = PacketLimitProfiles.AIRCRAFT_REQUEST,
            delivery = PacketDelivery.RELIABLE_EDGE,
            priority = PacketPriority.P1,
            owner = "vehicle.aircraft",
            feature = "aircraft_armament",
            since = 23,
            rate = 20,
            burst = 40,
        )
    )
    playToClient<AircraftArmamentStateMessage>(
        clientSchema(
            id = 74,
            limits = PacketLimitProfiles.AIRCRAFT_STATE,
            delivery = PacketDelivery.RELIABLE_EDGE,
            priority = PacketPriority.P1,
            owner = "vehicle.aircraft",
            feature = "aircraft_armament",
            since = 23,
        )
    )
    playToServer<FarTerrainRequest>(serverSchema(id = 75, limits = PacketLimitProfiles.CONTROL, owner = "vehicle.far_terrain", feature = "far_terrain", since = 31, rate = 20, burst = 40))
    playToClient<FarTerrainPlan>(
        clientSchema(
            id = 76,
            limits = PacketLimitProfiles.FAR_TERRAIN,
            delivery = PacketDelivery.RELIABLE_EDGE,
            priority = PacketPriority.P3,
            owner = "vehicle.far_terrain",
            feature = "far_terrain",
            since = 26,
        )
    )
    playToClient<FarTerrainChunk>(
        clientSchema(
            id = 77,
            limits = PacketLimitProfiles.FAR_TERRAIN,
            delivery = PacketDelivery.BULK_STATE,
            priority = PacketPriority.P3,
            owner = "vehicle.far_terrain",
            feature = "far_terrain",
            since = 26,
        )
    )
    playToServer<FarTerrainAck>(serverSchema(id = 78, limits = PacketLimitProfiles.FAR_TERRAIN_CONTROL, owner = "vehicle.far_terrain", feature = "far_terrain", since = 26, rate = 20, burst = 40))
    playToClient<FarProjectileStateMessage>(clientSchema(id = 79, delivery = PacketDelivery.RELIABLE_EDGE, priority = PacketPriority.P1, owner = "projectile.far_simulation", feature = "far_projectile_pause", since = 28))
    playToServer<ManpadsSoundMessage>(serverSchema(id = 87, delivery = PacketDelivery.REPLACEABLE_PRESENTATION, priority = PacketPriority.P2, owner = "weapon.seeker", rate = 20, burst = 40))
    playToClient<FriendlyVehicleStateMessage>(
        clientSchema(
            id = 80,
            limits = PacketLimitProfiles.CONTROL,
            delivery = PacketDelivery.LATEST_SNAPSHOT,
            priority = PacketPriority.P2,
            owner = "vehicle.friend_foe",
            feature = "project_rose_occupied_vehicle",
            since = 36,
        )
    )
    playToClient<SonicBoomMessage>(
        clientSchema(
            id = 81,
            limits = PacketLimitProfiles.PRESENTATION,
            delivery = PacketDelivery.REPLACEABLE_PRESENTATION,
            priority = PacketPriority.P2,
            owner = "fx.sonic_boom",
            feature = "sonic_boom",
            since = 41,
        )
    )
    playToClient<ShockwaveMessage>(
        clientSchema(
            id = 82,
            limits = PacketLimitProfiles.PRESENTATION,
            delivery = PacketDelivery.REPLACEABLE_PRESENTATION,
            priority = PacketPriority.P2,
            owner = "fx.shockwave",
            feature = "tnt_shockwave",
            since = 43,
        )
    )
    playToClient<FireballMessage>(
        clientSchema(
            id = 83,
            limits = PacketLimitProfiles.PRESENTATION,
            delivery = PacketDelivery.REPLACEABLE_PRESENTATION,
            priority = PacketPriority.P2,
            owner = "fx.fireball",
            feature = "tnt_fireball",
            since = 44,
        )
    )
    playToClient<VehicleBlastImpulseMessage>(
        clientSchema(
            id = 84,
            limits = PacketLimitProfiles.TINY,
            delivery = PacketDelivery.EXACT_EVENT,
            priority = PacketPriority.P0,
            owner = "vehicle.blast_push",
            feature = "tnt_blast_push",
            since = 45,
        )
    )
    playToClient<SpatialAudioMessage>(
        clientSchema(
            id = 85,
            limits = PacketLimitProfiles.PRESENTATION,
            delivery = PacketDelivery.REPLACEABLE_PRESENTATION,
            priority = PacketPriority.P2,
            owner = "fx.spatial_audio",
            feature = "spatial_audio",
            since = 46,
        )
    )
    playToClient<FarActorFrameMessage>(
        clientSchema(
            id = 86,
            limits = PacketLimitProfiles.FAR_RENDER,
            delivery = PacketDelivery.LATEST_SNAPSHOT,
            priority = PacketPriority.P3,
            owner = "actor.far_render",
            feature = "far_actor_frame",
            since = 47,
        )
    )
    playToClient<RicochetTracerMessage>(
        clientSchema(
            id = 86,
            limits = PacketLimitProfiles.PRESENTATION,
            delivery = PacketDelivery.REPLACEABLE_PRESENTATION,
            priority = PacketPriority.P2,
            owner = "fx.ricochet_tracer",
            feature = "cosmetic_ricochet",
            since = 47,
        )
    )
    playToClient<MunitionFlightMessage>(
        clientSchema(
            id = 87,
            limits = PacketLimitProfiles.TINY,
            delivery = PacketDelivery.LATEST_SNAPSHOT,
            priority = PacketPriority.P1,
            owner = "projectile.flight_state",
            feature = "munition_flight_stream",
            since = 48,
        )
    )
    playToClient<FlightRoundStateMessage>(
        clientSchema(
            id = 88,
            limits = PacketLimitProfiles.PRESENTATION,
            delivery = PacketDelivery.EXACT_EVENT,
            priority = PacketPriority.P1,
            owner = "projectile.flight_round",
            feature = "stamped_helicopter_gun",
            since = 49,
        )
    )
    playToClient<ProjectileProfileTableMessage>(
        clientSchema(
            id = 89,
            limits = PacketLimitProfiles.FIRED_VISUAL,
            delivery = PacketDelivery.EXACT_EVENT,
            priority = PacketPriority.P1,
            owner = "projectile.profile_table",
            feature = "projectile_profile_table",
            since = 53,
        )
    )
    playToClient<DetachedRoundBurstMessage>(
        clientSchema(
            id = 90,
            limits = PacketLimitProfiles.DETACHED_ROUNDS,
            delivery = PacketDelivery.EXACT_EVENT,
            priority = PacketPriority.P1,
            owner = "projectile.detached_rounds",
            feature = "detached_gun_rounds",
            since = 54,
        )
    )
    playToServer<VehicleBeltSelectMessage>(serverSchema(id = 91, owner = "vehicle.belt_menu", feature = "vehicle_belt_menu", since = 55, rate = 10, burst = 20))
    playToClient<ProjectileImpactPointMessage>(clientSchema(id = 92, delivery = PacketDelivery.EXACT_EVENT, priority = PacketPriority.P1, owner = "projectile.impact_point", feature = "client_impact_point", since = 59))
    playToClient<ServerTickClockMessage>(clientSchema(id = 93, delivery = PacketDelivery.EXACT_EVENT, priority = PacketPriority.P1, owner = "projectile.server_clock", feature = "server_tick_clock", since = 63))
    playToClient<ProjectileContactWithdrawnMessage>(clientSchema(id = 94, delivery = PacketDelivery.EXACT_EVENT, priority = PacketPriority.P1, owner = "projectile.contact_withdrawn", feature = "client_impact_point", since = 63))
    playToClient<NativeProjectileEventBatchMessage>(
        clientSchema(
            id = 95,
            limits = PacketLimitProfiles.NATIVE_PROJECTILE_EVENTS,
            delivery = PacketDelivery.EXACT_EVENT,
            priority = PacketPriority.P1,
            owner = "projectile.events",
            feature = "native_projectile_events",
            since = 65,
        )
    )
    playToClient<ProjectileVisualContinuationMessage>(clientSchema(id = 96, delivery = PacketDelivery.EXACT_EVENT, priority = PacketPriority.P1, owner = "projectile.reduction", feature = "visual_handoff", since = 66))
    playToClient<ProjectileVisualLaunchMessage>(clientSchema(id = 97, delivery = PacketDelivery.EXACT_EVENT, priority = PacketPriority.P1, owner = "projectile.launch", feature = "visual_launch", since = 66))
}
